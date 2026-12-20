package com.pune.crowdprediction.service;

import com.pune.crowdprediction.dto.PlaceForm;
import com.pune.crowdprediction.model.TouristPlace;
import com.pune.crowdprediction.repository.HolidayCalendarRepository;
import com.pune.crowdprediction.repository.LiveCrowdReportRepository;
import com.pune.crowdprediction.repository.PlannedVisitRepository;
import com.pune.crowdprediction.repository.TouristPlaceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TouristPlaceService {

    private final TouristPlaceRepository placeRepository;
    private final PlannedVisitRepository plannedVisitRepository;
    private final LiveCrowdReportRepository liveCrowdReportRepository;
    private final HolidayCalendarRepository holidayRepository;

    public List<TouristPlace> findAllOrdered() {
        return placeRepository.findAllByOrderByNameAsc();
    }

    public TouristPlace findByIdOrThrow(Long placeId) {
        return placeRepository.findById(placeId)
                .orElseThrow(() -> new IllegalArgumentException("Tourist place not found with ID: " + placeId));
    }

    @Transactional
    public TouristPlace saveOrUpdate(PlaceForm form) {
        TouristPlace place = form.getPlaceId() != null
                ? findByIdOrThrow(form.getPlaceId())
                : new TouristPlace();

        place.setName(form.getName().trim());
        place.setCategory(form.getCategory().trim());
        place.setBroadCategory(form.getBroadCategory().trim());
        place.setDatasetRegion(form.getDatasetRegion().trim());
        place.setLocation(form.getLocation().trim());
        place.setLatitude(form.getLatitude());
        place.setLongitude(form.getLongitude());
        place.setAppThresholdCapacity(form.getAppThresholdCapacity());
        place.setTransportDistance(trimToNull(form.getTransportDistance()));
        place.setOpeningTimings(trimToNull(form.getOpeningTimings()));
        place.setEntryFeeCost(trimToNull(form.getEntryFeeCost()));
        place.setMinimumFeeInr(form.getMinimumFeeInr() != null ? form.getMinimumFeeInr() : 0.0);
        place.setHighlights(trimToNull(form.getHighlights()));
        place.setBestSeason(trimToNull(form.getBestSeason()));
        place.setPeakCrowdInfo(trimToNull(form.getPeakCrowdInfo()));
        place.setIdealDuration(trimToNull(form.getIdealDuration()));
        place.setDurationMinHours(form.getDurationMinHours());
        place.setDurationMaxHours(form.getDurationMaxHours());
        place.setSuitableFor(trimToNull(form.getSuitableFor()));
        place.setWeekendPeak(Boolean.TRUE.equals(form.getWeekendPeak()));
        place.setSeasonGroup(trimToNull(form.getSeasonGroup()));

        return placeRepository.save(place);
    }

    public PlaceForm toForm(TouristPlace place) {
        PlaceForm form = new PlaceForm();
        form.setPlaceId(place.getPlaceId());
        form.setName(place.getName());
        form.setCategory(place.getCategory());
        form.setBroadCategory(place.getBroadCategory());
        form.setDatasetRegion(place.getDatasetRegion());
        form.setLocation(place.getLocation());
        form.setLatitude(place.getLatitude());
        form.setLongitude(place.getLongitude());
        form.setAppThresholdCapacity(place.getAppThresholdCapacity());
        form.setTransportDistance(place.getTransportDistance());
        form.setOpeningTimings(place.getOpeningTimings());
        form.setEntryFeeCost(place.getEntryFeeCost());
        form.setMinimumFeeInr(place.getMinimumFeeInr());
        form.setHighlights(place.getHighlights());
        form.setBestSeason(place.getBestSeason());
        form.setPeakCrowdInfo(place.getPeakCrowdInfo());
        form.setIdealDuration(place.getIdealDuration());
        form.setDurationMinHours(place.getDurationMinHours());
        form.setDurationMaxHours(place.getDurationMaxHours());
        form.setSuitableFor(place.getSuitableFor());
        form.setWeekendPeak(place.getWeekendPeak());
        form.setSeasonGroup(place.getSeasonGroup());
        return form;
    }

    @Transactional
    public void deletePlace(Long placeId) {
        plannedVisitRepository.deleteByPlace_PlaceId(placeId);
        liveCrowdReportRepository.deleteByPlace_PlaceId(placeId);
        holidayRepository.deleteByPlace_PlaceId(placeId);
        placeRepository.deleteById(placeId);
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
