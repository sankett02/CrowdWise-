package com.pune.crowdprediction.service;

import com.pune.crowdprediction.dto.PredictionResult;
import com.pune.crowdprediction.model.CrowdLevel;
import com.pune.crowdprediction.model.HolidayCalendar;
import com.pune.crowdprediction.model.TimeSlot;
import com.pune.crowdprediction.model.TouristPlace;
import com.pune.crowdprediction.repository.HolidayCalendarRepository;
import com.pune.crowdprediction.repository.PlannedVisitRepository;
import com.pune.crowdprediction.repository.TouristPlaceRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PredictionServiceTest {

    @Mock
    private PlannedVisitRepository plannedVisitRepository;

    @Mock
    private HolidayCalendarRepository holidayRepository;

    @Mock
    private TouristPlaceRepository placeRepository;

    @Mock
    private LiveCrowdService liveCrowdService;

    private PredictionService predictionService;

    @BeforeEach
    void setUp() {
        predictionService = new PredictionService(
                plannedVisitRepository, holidayRepository, placeRepository, liveCrowdService);
    }

    @Test
    void regularWeekdayWithZeroPlansScoresLow() {
        TouristPlace fort = makeFort("Sinhagad Fort", true, "Monsoon / Post-Monsoon", 100);
        // April 14, 2027 is Wednesday (not Monsoon, not Holiday, not Weekend)
        LocalDate wednesday = LocalDate.of(2027, 4, 14);

        mockPlans(1L, wednesday, 0);
        when(holidayRepository.findMatchingHolidays(wednesday, 1L)).thenReturn(List.of());

        PredictionResult result = predictionService.predict(fort, wednesday);

        // (0.60 * 0.0 + 0.40 * 0.25) * 100 = 10
        assertEquals(0.25, result.getCalendarSurgeFactor(), 0.001);
        assertEquals(10, result.getFutureCrowdScore());
        assertEquals(CrowdLevel.LOW, result.getCrowdLevel());
    }

    @Test
    void weekendPeakTrueVsFalseUsesDifferentSurgeFactors() {
        // April 17, 2027 is Saturday (not Monsoon)
        LocalDate saturday = LocalDate.of(2027, 4, 17);
        when(holidayRepository.findMatchingHolidays(saturday, 1L)).thenReturn(List.of());
        mockPlans(1L, saturday, 50);

        TouristPlace peakSpot = makeFort("Sinhagad Fort", true, "Monsoon / Post-Monsoon", 100);
        PredictionResult resPeak = predictionService.predict(peakSpot, saturday);
        // (0.60 * 0.50 + 0.40 * 0.70) * 100 = 30 + 28 = 58
        assertEquals(0.70, resPeak.getCalendarSurgeFactor(), 0.001);
        assertEquals(58, resPeak.getFutureCrowdScore());
        assertEquals(CrowdLevel.MODERATE, resPeak.getCrowdLevel());

        TouristPlace nonPeakSpot = makeFort("Quiet Temple", false, "Other / Year-round / Mixed", 100);
        PredictionResult resNonPeak = predictionService.predict(nonPeakSpot, saturday);
        // (0.60 * 0.50 + 0.40 * 0.60) * 100 = 30 + 24 = 54
        assertEquals(0.60, resNonPeak.getCalendarSurgeFactor(), 0.001);
        assertEquals(54, resNonPeak.getFutureCrowdScore());
    }

    @Test
    void monsoonPeakSeasonAndHighDemandProducesOvercrowded() {
        TouristPlace fort = makeFort("Sinhagad Fort", true, "Monsoon / Post-Monsoon", 100);
        LocalDate monsoonDay = LocalDate.of(2027, 7, 15); // July = Monsoon

        mockPlans(1L, monsoonDay, 95);
        when(holidayRepository.findMatchingHolidays(monsoonDay, 1L)).thenReturn(List.of());

        PredictionResult result = predictionService.predict(fort, monsoonDay);

        // (0.60 * 0.95 + 0.40 * 0.90) * 100 = 57 + 36 = 93
        assertTrue(result.isPeakSeasonMatch());
        assertEquals(0.90, result.getCalendarSurgeFactor(), 0.001);
        assertEquals(93, result.getFutureCrowdScore());
        assertEquals(CrowdLevel.OVERCROWDED, result.getCrowdLevel());
    }

    @Test
    void holidayMatchOverridesRegularWeekdayToHighSurge() {
        TouristPlace wada = makeFort("Shaniwar Wada", true, "Winter / Pleasant Season", 100);
        LocalDate holidayDate = LocalDate.of(2027, 5, 1);

        mockPlans(1L, holidayDate, 70);
        when(holidayRepository.findMatchingHolidays(holidayDate, 1L))
                .thenReturn(List.of(new HolidayCalendar(null, holidayDate, "Maharashtra Day", 0.90)));

        PredictionResult result = predictionService.predict(wada, holidayDate);

        // (0.60 * 0.70 + 0.40 * 0.90) * 100 = 42 + 36 = 78
        assertTrue(result.isHolidayMatch());
        assertEquals(78, result.getFutureCrowdScore());
        assertEquals(CrowdLevel.HIGH, result.getCrowdLevel());
    }

    private void mockPlans(Long placeId, LocalDate date, int totalVisitors) {
        when(plannedVisitRepository.sumGroupSizeByPlaceIdAndVisitDate(placeId, date)).thenReturn(totalVisitors);
        when(plannedVisitRepository.countPlansByPlaceIdAndVisitDate(placeId, date)).thenReturn(totalVisitors > 0 ? 1L : 0L);
        when(plannedVisitRepository.sumGroupSizeByPlaceIdAndVisitDateAndTimeSlot(eq(placeId), eq(date), any(TimeSlot.class)))
                .thenReturn(0);
    }

    private TouristPlace makeFort(String name, boolean weekendPeak, String seasonGroup, int capacity) {
        TouristPlace p = new TouristPlace();
        p.setPlaceId(1L);
        p.setName(name);
        p.setWeekendPeak(weekendPeak);
        p.setSeasonGroup(seasonGroup);
        p.setAppThresholdCapacity(capacity);
        p.setBroadCategory("Heritage / Historical");
        p.setDatasetRegion("Pune City");
        return p;
    }
}
