package com.pune.crowdprediction.service;

import com.pune.crowdprediction.dto.AlternativePlaceDto;
import com.pune.crowdprediction.dto.LiveCrowdSummary;
import com.pune.crowdprediction.dto.PredictionResult;
import com.pune.crowdprediction.model.CrowdLevel;
import com.pune.crowdprediction.model.HolidayCalendar;
import com.pune.crowdprediction.model.TimeSlot;
import com.pune.crowdprediction.model.TouristPlace;
import com.pune.crowdprediction.repository.HolidayCalendarRepository;
import com.pune.crowdprediction.repository.PlannedVisitRepository;
import com.pune.crowdprediction.repository.TouristPlaceRepository;
import org.springframework.stereotype.Service;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.Month;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
public class PredictionService {

    private static final double WEIGHT_APP_DEMAND = 0.60;
    private static final double WEIGHT_CALENDAR_SURGE = 0.40;

    private final PlannedVisitRepository plannedVisitRepository;
    private final HolidayCalendarRepository holidayRepository;
    private final TouristPlaceRepository placeRepository;
    private final LiveCrowdService liveCrowdService;

    public PredictionService(PlannedVisitRepository plannedVisitRepository,
                             HolidayCalendarRepository holidayRepository,
                             TouristPlaceRepository placeRepository,
                             LiveCrowdService liveCrowdService) {
        this.plannedVisitRepository = plannedVisitRepository;
        this.holidayRepository = holidayRepository;
        this.placeRepository = placeRepository;
        this.liveCrowdService = liveCrowdService;
    }

    /**
     * Computes future crowd score:
     * S_future = (0.60 * D_ratio + 0.40 * F_calendar) * 100
     */
    public PredictionResult predict(TouristPlace place, LocalDate visitDate) {
        int plannedVisitors = safeInt(plannedVisitRepository.sumGroupSizeByPlaceIdAndVisitDate(
                place.getPlaceId(), visitDate));
        long activePlans = safeLong(plannedVisitRepository.countPlansByPlaceIdAndVisitDate(
                place.getPlaceId(), visitDate));

        int morningVisitors = safeInt(plannedVisitRepository.sumGroupSizeByPlaceIdAndVisitDateAndTimeSlot(
                place.getPlaceId(), visitDate, TimeSlot.MORNING));
        int afternoonVisitors = safeInt(plannedVisitRepository.sumGroupSizeByPlaceIdAndVisitDateAndTimeSlot(
                place.getPlaceId(), visitDate, TimeSlot.AFTERNOON));
        int eveningVisitors = safeInt(plannedVisitRepository.sumGroupSizeByPlaceIdAndVisitDateAndTimeSlot(
                place.getPlaceId(), visitDate, TimeSlot.EVENING));

        int capacity = (place.getAppThresholdCapacity() != null && place.getAppThresholdCapacity() > 0)
                ? place.getAppThresholdCapacity()
                : 100;
        double demandRatio = Math.min(1.0, (double) plannedVisitors / capacity);

        List<HolidayCalendar> holidays = holidayRepository.findMatchingHolidays(visitDate, place.getPlaceId());
        boolean isHoliday = !holidays.isEmpty();
        boolean isPeakSeason = isPeakSeasonMatch(place.getSeasonGroup(), visitDate);
        boolean isWeekend = isWeekend(visitDate);

        double calendarSurgeFactor;
        String reason;
        String holidayName = null;

        if (isHoliday) {
            HolidayCalendar topHoliday = holidays.stream()
                    .max(Comparator.comparingDouble(HolidayCalendar::getSurgeFactor))
                    .orElse(holidays.get(0));
            holidayName = topHoliday.getEventName();
            double configuredFactor = topHoliday.getSurgeFactor() != null ? topHoliday.getSurgeFactor() : 0.90;
            calendarSurgeFactor = isPeakSeason ? Math.max(0.90, configuredFactor) : configuredFactor;
            reason = "Public Holiday (" + holidayName + ")";
        } else if (isPeakSeason) {
            calendarSurgeFactor = 0.90;
            reason = "Peak Season (" + place.getSeasonGroup() + ")";
        } else if (isWeekend) {
            boolean weekendPeak = Boolean.TRUE.equals(place.getWeekendPeak());
            calendarSurgeFactor = weekendPeak ? 0.70 : 0.60;
            reason = weekendPeak ? "Weekend Surge (Peak Weekend Spot)" : "Weekend Traffic";
        } else {
            calendarSurgeFactor = 0.25;
            reason = "Regular Weekday";
        }

        double rawScore = (WEIGHT_APP_DEMAND * demandRatio + WEIGHT_CALENDAR_SURGE * calendarSurgeFactor) * 100.0;
        int futureScore = (int) Math.min(100, Math.max(0, Math.round(rawScore)));

        PredictionResult result = new PredictionResult();
        result.setPlace(place);
        result.setVisitDate(visitDate);
        result.setPlannedVisitors(plannedVisitors);
        result.setActiveTripPlansCount(activePlans);
        result.setMorningVisitors(morningVisitors);
        result.setAfternoonVisitors(afternoonVisitors);
        result.setEveningVisitors(eveningVisitors);
        result.setDemandRatio(demandRatio);
        result.setCalendarSurgeFactor(calendarSurgeFactor);
        result.setCalendarFactorReason(reason);
        result.setFutureCrowdScore(futureScore);
        result.setCrowdLevel(CrowdLevel.fromScore(futureScore));
        result.setHolidayMatch(isHoliday);
        result.setHolidayName(holidayName);
        result.setPeakSeasonMatch(isPeakSeason);
        return result;
    }

    /**
     * Suggests 2-3 less-crowded alternatives in the same broadCategory and datasetRegion
     * when either the predicted or live crowd level is HIGH or OVERCROWDED.
     */
    public List<AlternativePlaceDto> findLessCrowdedAlternatives(TouristPlace currentPlace,
                                                                 LocalDate visitDate,
                                                                 PredictionResult currentPrediction,
                                                                 LiveCrowdSummary currentLiveSummary) {
        boolean predictedHigh = currentPrediction.getCrowdLevel().isCrowded();
        boolean liveHigh = currentLiveSummary.hasReports() && currentLiveSummary.getLiveCrowdLevel().isCrowded();

        if (!predictedHigh && !liveHigh) {
            return List.of();
        }

        List<TouristPlace> candidates = placeRepository
                .findByBroadCategoryIgnoreCaseAndDatasetRegionIgnoreCaseAndPlaceIdNotOrderByNameAsc(
                        currentPlace.getBroadCategory(),
                        currentPlace.getDatasetRegion(),
                        currentPlace.getPlaceId());

        List<AlternativePlaceDto> alternatives = new ArrayList<>();
        for (TouristPlace candidate : candidates) {
            PredictionResult candidatePrediction = predict(candidate, visitDate);
            LiveCrowdSummary candidateLive = liveCrowdService.getLiveSummary(candidate.getPlaceId());

            int effectiveScore = candidateLive.hasReports()
                    ? Math.max(candidatePrediction.getFutureCrowdScore(), candidateLive.getLiveScore())
                    : candidatePrediction.getFutureCrowdScore();
            CrowdLevel effectiveLevel = CrowdLevel.fromScore(effectiveScore);

            if (effectiveLevel == CrowdLevel.LOW || effectiveLevel == CrowdLevel.MODERATE) {
                AlternativePlaceDto dto = new AlternativePlaceDto();
                dto.setPlace(candidate);
                dto.setEffectiveScore(effectiveScore);
                dto.setEffectiveLevel(effectiveLevel);
                dto.setPredictedScore(candidatePrediction.getFutureCrowdScore());
                dto.setPredictedLevel(candidatePrediction.getCrowdLevel());
                dto.setLiveLevel(candidateLive.hasReports() ? candidateLive.getLiveCrowdLevel() : null);
                alternatives.add(dto);
            }
        }

        alternatives.sort(Comparator.comparingInt(AlternativePlaceDto::getEffectiveScore));
        return alternatives.size() > 3 ? alternatives.subList(0, 3) : alternatives;
    }

    public boolean isPeakSeasonMatch(String seasonGroup, LocalDate date) {
        if (seasonGroup == null || seasonGroup.isBlank() || date == null) {
            return false;
        }
        String normalized = seasonGroup.toLowerCase();
        Month month = date.getMonth();

        if (normalized.contains("monsoon")) {
            return month == Month.JUNE || month == Month.JULY
                    || month == Month.AUGUST || month == Month.SEPTEMBER;
        }
        if (normalized.contains("winter")) {
            return month == Month.OCTOBER || month == Month.NOVEMBER
                    || month == Month.DECEMBER || month == Month.JANUARY
                    || month == Month.FEBRUARY;
        }
        if (normalized.contains("summer")) {
            return month == Month.MARCH || month == Month.APRIL || month == Month.MAY;
        }
        return false;
    }

    private boolean isWeekend(LocalDate date) {
        DayOfWeek day = date.getDayOfWeek();
        return day == DayOfWeek.SATURDAY || day == DayOfWeek.SUNDAY;
    }

    private int safeInt(Integer value) {
        return value != null ? value : 0;
    }

    private long safeLong(Long value) {
        return value != null ? value : 0L;
    }
}
