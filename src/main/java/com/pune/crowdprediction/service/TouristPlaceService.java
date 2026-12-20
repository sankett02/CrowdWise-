package com.pune.crowdprediction.service;

import com.pune.crowdprediction.dto.PlaceForm;
import com.pune.crowdprediction.model.TouristPlace;
import com.pune.crowdprediction.repository.HolidayCalendarRepository;
import com.pune.crowdprediction.repository.LiveCrowdReportRepository;
import com.pune.crowdprediction.repository.PlannedVisitRepository;
import com.pune.crowdprediction.repository.TouristPlaceRepository;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;

@Service
public class TouristPlaceService {

    private final TouristPlaceRepository placeRepository;
    private final PlannedVisitRepository plannedVisitRepository;
    private final LiveCrowdReportRepository liveCrowdReportRepository;
    private final HolidayCalendarRepository holidayRepository;

    public TouristPlaceService(TouristPlaceRepository placeRepository,
                               PlannedVisitRepository plannedVisitRepository,
                               LiveCrowdReportRepository liveCrowdReportRepository,
                               HolidayCalendarRepository holidayRepository) {
        this.placeRepository = placeRepository;
        this.plannedVisitRepository = plannedVisitRepository;
        this.liveCrowdReportRepository = liveCrowdReportRepository;
        this.holidayRepository = holidayRepository;
    }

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

    /**
     * Imports places from a CSV matching the Maharashtra_Tourist_Places.csv schema.
     * Existing places (matched by name) have metadata updated while retaining GPS coordinates.
     */
    @Transactional
    public int importFromCsv(MultipartFile file, String regionFilter) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Please select a CSV file to import.");
        }
        int importedCount = 0;
        CSVFormat format = CSVFormat.DEFAULT.builder()
                .setHeader()
                .setSkipHeaderRecord(true)
                .setTrim(true)
                .build();

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8));
             CSVParser parser = new CSVParser(reader, format)) {

            for (CSVRecord record : parser) {
                String name = getField(record, "Place Name");
                if (name == null || name.isBlank()) {
                    continue;
                }
                String datasetRegion = defaultIfBlank(getField(record, "Dataset Region"), "Pune City");
                if (regionFilter != null && !regionFilter.isBlank()
                        && !datasetRegion.equalsIgnoreCase(regionFilter.trim())) {
                    continue;
                }

                TouristPlace place = placeRepository.findByNameIgnoreCase(name)
                        .orElseGet(() -> {
                            TouristPlace created = new TouristPlace();
                            created.setName(name);
                            created.setLatitude(18.5204);
                            created.setLongitude(73.8567);
                            created.setAppThresholdCapacity(100);
                            return created;
                        });

                place.setCategory(defaultIfBlank(getField(record, "Category"), "Heritage"));
                place.setLocation(defaultIfBlank(getField(record, "Location"), "Pune"));
                place.setTransportDistance(truncate(getField(record, "Transport / Distance"), 350));
                place.setOpeningTimings(truncate(getField(record, "Opening Timings"), 150));
                place.setEntryFeeCost(truncate(getField(record, "Entry Fee / Cost"), 150));
                place.setHighlights(truncate(getField(record, "Highlights"), 1000));
                place.setBestSeason(truncate(getField(record, "Best Season"), 150));
                place.setPeakCrowdInfo(truncate(getField(record, "Peak Crowded Days"), 200));
                String idealDuration = truncate(getField(record, "Ideal Duration"), 120);
                place.setIdealDuration(idealDuration);
                place.setSuitableFor(truncate(getField(record, "Suitable For"), 250));
                place.setDatasetRegion(truncate(datasetRegion, 100));
                place.setBroadCategory(truncate(defaultIfBlank(getField(record, "Broad Category"), "Heritage / Historical"), 100));
                place.setMinimumFeeInr(parseDoubleOrDefault(getField(record, "Minimum Fee (INR)"), 0.0));

                double minH = parseDoubleOrDefault(getField(record, "Duration Min (Hours)"), 1.0);
                double maxH = parseDoubleOrDefault(getField(record, "Duration Max (Hours)"), 2.0);
                // Handle dataset rows where minutes (e.g. 45.0) were stored in hours column
                if (minH > 24.0) {
                    minH = Math.round((minH / 60.0) * 100.0) / 100.0;
                }
                if (maxH > 24.0) {
                    maxH = Math.round((maxH / 60.0) * 100.0) / 100.0;
                }
                place.setDurationMinHours(minH);
                place.setDurationMaxHours(maxH);

                String weekendPeakRaw = getField(record, "Weekend Peak");
                place.setWeekendPeak("1".equals(weekendPeakRaw) || "true".equalsIgnoreCase(weekendPeakRaw));
                place.setSeasonGroup(truncate(getField(record, "Season Group"), 120));

                placeRepository.save(place);
                importedCount++;
            }
        } catch (IOException ex) {
            throw new IllegalStateException("Unable to read CSV file: " + ex.getMessage(), ex);
        }
        return importedCount;
    }

    private String getField(CSVRecord record, String column) {
        if (!record.isMapped(column)) {
            return null;
        }
        String val = record.get(column);
        return val != null ? val.trim() : null;
    }

    private String defaultIfBlank(String value, String fallback) {
        return (value == null || value.isBlank()) ? fallback : value;
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    private String truncate(String value, int maxLen) {
        if (value == null) {
            return null;
        }
        return value.length() > maxLen ? value.substring(0, maxLen) : value;
    }

    private double parseDoubleOrDefault(String value, double fallback) {
        if (value == null || value.isBlank()) {
            return fallback;
        }
        try {
            return Double.parseDouble(value.trim());
        } catch (NumberFormatException ex) {
            return fallback;
        }
    }
}
