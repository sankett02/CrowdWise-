package com.pune.crowdprediction.controller.api;

import com.pune.crowdprediction.dto.AlternativePlaceDto;
import com.pune.crowdprediction.dto.LiveCrowdSummary;
import com.pune.crowdprediction.dto.LiveReportForm;
import com.pune.crowdprediction.dto.PlanVisitForm;
import com.pune.crowdprediction.dto.PredictionResult;
import com.pune.crowdprediction.model.CrowdLevel;
import com.pune.crowdprediction.model.LiveCrowdReport;
import com.pune.crowdprediction.model.ParkingStatus;
import com.pune.crowdprediction.model.PlannedVisit;
import com.pune.crowdprediction.model.TimeSlot;
import com.pune.crowdprediction.model.TouristPlace;
import com.pune.crowdprediction.model.User;
import com.pune.crowdprediction.service.LiveCrowdService;
import com.pune.crowdprediction.service.PredictionService;
import com.pune.crowdprediction.service.TouristPlaceService;
import com.pune.crowdprediction.service.TripPlannerService;
import com.pune.crowdprediction.service.UserService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api")
public class CrowdApiController {

    private final TouristPlaceService placeService;
    private final TripPlannerService tripPlannerService;
    private final PredictionService predictionService;
    private final LiveCrowdService liveCrowdService;
    private final UserService userService;

    public CrowdApiController(TouristPlaceService placeService,
                              TripPlannerService tripPlannerService,
                              PredictionService predictionService,
                              LiveCrowdService liveCrowdService,
                              UserService userService) {
        this.placeService = placeService;
        this.tripPlannerService = tripPlannerService;
        this.predictionService = predictionService;
        this.liveCrowdService = liveCrowdService;
        this.userService = userService;
    }

    @GetMapping("/places")
    public List<TouristPlace> listPlaces() {
        return placeService.findAllOrdered();
    }

    @PostMapping("/plans")
    public ResponseEntity<PlannedVisitResponse> savePlan(@Valid @RequestBody PlanVisitForm form,
                                                         Principal principal) {
        User user = userService.findByEmailOrThrow(principal.getName());
        PlannedVisit saved = tripPlannerService.saveOrUpdatePlan(user, form);
        return ResponseEntity.status(HttpStatus.CREATED).body(toPlanResponse(saved));
    }

    @GetMapping("/plans/my")
    public List<PlannedVisitResponse> myUpcomingPlans(Principal principal) {
        User user = userService.findByEmailOrThrow(principal.getName());
        return tripPlannerService.findUpcomingPlansForUser(user.getUserId()).stream()
                .map(this::toPlanResponse)
                .toList();
    }

    @GetMapping("/predictions/{placeId}")
    public PredictionApiResponse getPrediction(
            @PathVariable Long placeId,
            @RequestParam(value = "date", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        LocalDate targetDate = (date != null) ? date : LocalDate.now().plusDays(1);
        TouristPlace place = placeService.findByIdOrThrow(placeId);

        PredictionResult prediction = predictionService.predict(place, targetDate);
        LiveCrowdSummary live = liveCrowdService.getLiveSummary(placeId);
        List<AlternativeResponse> alternatives = predictionService
                .findLessCrowdedAlternatives(place, targetDate, prediction, live)
                .stream()
                .map(this::toAlternativeResponse)
                .toList();

        List<LiveReportResponse> recentReports = live.getRecentReports().stream()
                .map(this::toReportResponse)
                .toList();

        return new PredictionApiResponse(
                place.getPlaceId(),
                place.getName(),
                place.getCategory(),
                place.getLocation(),
                targetDate,
                prediction.getFutureCrowdScore(),
                prediction.getCrowdLevel(),
                prediction.getPlannedVisitors(),
                place.getAppThresholdCapacity(),
                prediction.getDemandRatio(),
                prediction.getCalendarSurgeFactor(),
                prediction.getCalendarFactorReason(),
                live.getLiveScore(),
                live.getLiveCrowdLevel(),
                live.getLatestParkingStatus(),
                live.getAverageWaitMinutes(),
                live.getVerifiedCount(),
                recentReports,
                alternatives
        );
    }

    @PostMapping("/places/{placeId}/reports")
    public ResponseEntity<LiveReportResponse> submitLiveReport(
            @PathVariable Long placeId,
            @Valid @RequestBody LiveReportForm form,
            Principal principal) {
        User user = userService.findByEmailOrThrow(principal.getName());
        LiveCrowdReport saved = liveCrowdService.submitReport(user, placeId, form, null);
        return ResponseEntity.status(HttpStatus.CREATED).body(toReportResponse(saved));
    }

    @GetMapping("/admin/reports")
    public List<LiveReportResponse> listAllReportsForAdmin() {
        return liveCrowdService.findAllReportsForModeration().stream()
                .map(this::toReportResponse)
                .toList();
    }

    private PlannedVisitResponse toPlanResponse(PlannedVisit plan) {
        return new PlannedVisitResponse(
                plan.getPlanId(),
                plan.getPlace().getPlaceId(),
                plan.getPlace().getName(),
                plan.getVisitDate(),
                plan.getTimeSlot(),
                plan.getGroupSize()
        );
    }

    private LiveReportResponse toReportResponse(LiveCrowdReport report) {
        return new LiveReportResponse(
                report.getReportId(),
                report.getPlace().getPlaceId(),
                report.getPlace().getName(),
                report.getUser().getFullName(),
                report.getCrowdLevel(),
                report.getParkingStatus(),
                report.getWaitTimeMinutes(),
                report.getComment(),
                report.getPhotoUrl(),
                Boolean.TRUE.equals(report.getIsVerifiedOnSite()),
                report.getReportedAt()
        );
    }

    private AlternativeResponse toAlternativeResponse(AlternativePlaceDto alt) {
        return new AlternativeResponse(
                alt.getPlace().getPlaceId(),
                alt.getPlace().getName(),
                alt.getPlace().getLocation(),
                alt.getEffectiveScore(),
                alt.getEffectiveLevel(),
                alt.getPredictedScore(),
                alt.getLiveLevel()
        );
    }

    public record PlannedVisitResponse(
            Long planId,
            Long placeId,
            String placeName,
            LocalDate visitDate,
            TimeSlot timeSlot,
            Integer groupSize
    ) {}

    public record LiveReportResponse(
            Long reportId,
            Long placeId,
            String placeName,
            String reporterName,
            CrowdLevel crowdLevel,
            ParkingStatus parkingStatus,
            Integer waitTimeMinutes,
            String comment,
            String photoUrl,
            boolean verifiedOnSite,
            LocalDateTime reportedAt
    ) {}

    public record AlternativeResponse(
            Long placeId,
            String name,
            String location,
            int effectiveScore,
            CrowdLevel effectiveLevel,
            int predictedScore,
            CrowdLevel liveLevel
    ) {}

    public record PredictionApiResponse(
            Long placeId,
            String placeName,
            String category,
            String location,
            LocalDate visitDate,
            int futureCrowdScore,
            CrowdLevel crowdLevel,
            int plannedVisitors,
            Integer thresholdCapacity,
            double demandRatio,
            double calendarSurgeFactor,
            String calendarFactorReason,
            int liveScore,
            CrowdLevel liveCrowdLevel,
            ParkingStatus latestParkingStatus,
            Integer averageWaitMinutes,
            long verifiedReportsCount,
            List<LiveReportResponse> recentReports,
            List<AlternativeResponse> alternatives
    ) {}
}
