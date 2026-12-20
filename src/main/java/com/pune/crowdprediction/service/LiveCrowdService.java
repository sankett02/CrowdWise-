package com.pune.crowdprediction.service;

import com.pune.crowdprediction.dto.LiveCrowdSummary;
import com.pune.crowdprediction.dto.LiveReportForm;
import com.pune.crowdprediction.model.CrowdLevel;
import com.pune.crowdprediction.model.LiveCrowdReport;
import com.pune.crowdprediction.model.TouristPlace;
import com.pune.crowdprediction.model.User;
import com.pune.crowdprediction.repository.LiveCrowdReportRepository;
import com.pune.crowdprediction.util.GeoUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class LiveCrowdService {

    private static final int LIVE_WINDOW_HOURS = 3;

    private final LiveCrowdReportRepository reportRepository;
    private final TouristPlaceService placeService;
    private final FileStorageService fileStorageService;

    public LiveCrowdService(LiveCrowdReportRepository reportRepository,
                            TouristPlaceService placeService,
                            FileStorageService fileStorageService) {
        this.reportRepository = reportRepository;
        this.placeService = placeService;
        this.fileStorageService = fileStorageService;
    }

    @Transactional
    public LiveCrowdReport submitReport(User user, Long placeId, LiveReportForm form, MultipartFile photo) {
        TouristPlace place = placeService.findByIdOrThrow(placeId);

        if (!GeoUtils.isValidCoordinate(form.getUserLat(), form.getUserLng())) {
            throw new IllegalArgumentException(
                    "Valid GPS coordinates are required to submit a live crowd report.");
        }
        if (!GeoUtils.isValidCoordinate(place.getLatitude(), place.getLongitude())) {
            throw new IllegalStateException(
                    "Destination GPS coordinates are not configured for on-site verification.");
        }

        double distanceKm = GeoUtils.distanceInKm(
                place.getLatitude(), place.getLongitude(),
                form.getUserLat(), form.getUserLng()
        );
        if (distanceKm > GeoUtils.ON_SITE_RADIUS_KM) {
            throw new IllegalArgumentException(String.format(
                    "You are %.1f km away from %s. Live crowd reports can only be submitted within %.1f km of the destination.",
                    distanceKm, place.getName(), GeoUtils.ON_SITE_RADIUS_KM));
        }

        String photoUrl = fileStorageService.storeReportPhoto(photo);

        LiveCrowdReport report = new LiveCrowdReport();
        report.setUser(user);
        report.setPlace(place);
        report.setCrowdLevel(form.getCrowdLevel());
        report.setParkingStatus(form.getParkingStatus());
        report.setWaitTimeMinutes(form.getWaitTimeMinutes());
        report.setComment(form.getComment() != null && !form.getComment().isBlank()
                ? form.getComment().trim() : null);
        report.setPhotoUrl(photoUrl);
        report.setIsVerifiedOnSite(true);
        report.setReportedAt(LocalDateTime.now());

        return reportRepository.save(report);
    }

    public LiveCrowdSummary getLiveSummary(Long placeId) {
        LocalDateTime cutoff = LocalDateTime.now().minusHours(LIVE_WINDOW_HOURS);
        List<LiveCrowdReport> reports = reportRepository.findRecentReportsByPlaceId(placeId, cutoff);

        LiveCrowdSummary summary = new LiveCrowdSummary();
        summary.setRecentReports(reports);

        if (reports.isEmpty()) {
            summary.setLiveScore(0);
            summary.setLiveCrowdLevel(CrowdLevel.LOW);
            summary.setVerifiedCount(0);
            return summary;
        }

        double weightedSum = 0.0;
        double totalWeight = 0.0;
        int waitSum = 0;
        int waitCount = 0;
        long verifiedCount = 0;

        for (LiveCrowdReport report : reports) {
            boolean verified = Boolean.TRUE.equals(report.getIsVerifiedOnSite());
            double weight = verified ? 1.5 : 1.0;
            weightedSum += report.getCrowdLevel().getRepresentativeScore() * weight;
            totalWeight += weight;

            if (verified) {
                verifiedCount++;
            }
            if (report.getWaitTimeMinutes() != null) {
                waitSum += report.getWaitTimeMinutes();
                waitCount++;
            }
        }

        int liveScore = (int) Math.min(100, Math.max(0, Math.round(weightedSum / totalWeight)));
        summary.setLiveScore(liveScore);
        summary.setLiveCrowdLevel(CrowdLevel.fromScore(liveScore));
        summary.setLatestParkingStatus(reports.get(0).getParkingStatus());
        summary.setAverageWaitMinutes(waitCount > 0 ? Math.round((float) waitSum / waitCount) : null);
        summary.setVerifiedCount(verifiedCount);

        return summary;
    }

    public List<LiveCrowdReport> findAllReportsForModeration() {
        return reportRepository.findAllWithUserAndPlaceOrderByReportedAtDesc();
    }

    @Transactional
    public void deleteReport(Long reportId) {
        reportRepository.findById(reportId).ifPresent(report -> {
            fileStorageService.deletePhotoByUrl(report.getPhotoUrl());
            reportRepository.delete(report);
        });
    }

    @Transactional
    public void deleteReportPhotoOnly(Long reportId) {
        reportRepository.findById(reportId).ifPresent(report -> {
            fileStorageService.deletePhotoByUrl(report.getPhotoUrl());
            report.setPhotoUrl(null);
            reportRepository.save(report);
        });
    }
}
