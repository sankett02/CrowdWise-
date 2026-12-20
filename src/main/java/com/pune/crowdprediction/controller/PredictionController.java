package com.pune.crowdprediction.controller;

import com.pune.crowdprediction.config.CustomAuthSuccessHandler;
import com.pune.crowdprediction.dto.AlternativePlaceDto;
import com.pune.crowdprediction.dto.LiveCrowdSummary;
import com.pune.crowdprediction.dto.LiveReportForm;
import com.pune.crowdprediction.dto.PredictionResult;
import com.pune.crowdprediction.model.CrowdLevel;
import com.pune.crowdprediction.model.ParkingStatus;
import com.pune.crowdprediction.model.PlannedVisit;
import com.pune.crowdprediction.model.TouristPlace;
import com.pune.crowdprediction.model.User;
import com.pune.crowdprediction.repository.PlannedVisitRepository;
import com.pune.crowdprediction.service.LiveCrowdService;
import com.pune.crowdprediction.service.PredictionService;
import com.pune.crowdprediction.service.TouristPlaceService;
import com.pune.crowdprediction.service.UserService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Controller
public class PredictionController {

    private final TouristPlaceService placeService;
    private final PredictionService predictionService;
    private final LiveCrowdService liveCrowdService;
    private final UserService userService;
    private final PlannedVisitRepository plannedVisitRepository;

    public PredictionController(TouristPlaceService placeService,
                                PredictionService predictionService,
                                LiveCrowdService liveCrowdService,
                                UserService userService,
                                PlannedVisitRepository plannedVisitRepository) {
        this.placeService = placeService;
        this.predictionService = predictionService;
        this.liveCrowdService = liveCrowdService;
        this.userService = userService;
        this.plannedVisitRepository = plannedVisitRepository;
    }

    @GetMapping({"/predictions/{placeId}", "/places/{placeId}"})
    public String viewPredictionDashboard(
            @PathVariable Long placeId,
            @RequestParam(value = "date", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            Authentication authentication,
            Principal principal,
            HttpSession session,
            Model model) {

        if (!isTripGateUnlocked(authentication, session)) {
            return "redirect:/plan-visit?gateRequired=true";
        }

        LocalDate targetDate = (date != null) ? date : LocalDate.now().plusDays(1);
        TouristPlace place = placeService.findByIdOrThrow(placeId);
        User user = userService.findByEmailOrThrow(principal.getName());

        PredictionResult prediction = predictionService.predict(place, targetDate);
        LiveCrowdSummary liveSummary = liveCrowdService.getLiveSummary(placeId);
        List<AlternativePlaceDto> alternatives = predictionService.findLessCrowdedAlternatives(
                place, targetDate, prediction, liveSummary);

        Optional<PlannedVisit> userPlan = plannedVisitRepository
                .findByUser_UserIdAndPlace_PlaceIdAndVisitDate(user.getUserId(), placeId, targetDate);

        if (!model.containsAttribute("liveReportForm")) {
            model.addAttribute("liveReportForm", new LiveReportForm());
        }

        model.addAttribute("place", place);
        model.addAttribute("visitDate", targetDate);
        model.addAttribute("minDate", LocalDate.now());
        model.addAttribute("prediction", prediction);
        model.addAttribute("liveSummary", liveSummary);
        model.addAttribute("alternatives", alternatives);
        model.addAttribute("userPlan", userPlan.orElse(null));
        model.addAttribute("allPlaces", placeService.findAllOrdered());
        model.addAttribute("crowdLevels", CrowdLevel.values());
        model.addAttribute("parkingStatuses", ParkingStatus.values());
        model.addAttribute("currentUser", user);
        return "prediction-dashboard";
    }

    @PostMapping({"/places/{placeId}/reports", "/predictions/{placeId}/reports"})
    public String submitLiveReport(
            @PathVariable Long placeId,
            @RequestParam(value = "redirectDate", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate redirectDate,
            @Valid @ModelAttribute("liveReportForm") LiveReportForm form,
            BindingResult bindingResult,
            @RequestParam(value = "photo", required = false) MultipartFile photo,
            Authentication authentication,
            Principal principal,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        if (!isTripGateUnlocked(authentication, session)) {
            return "redirect:/plan-visit?gateRequired=true";
        }

        LocalDate targetDate = (redirectDate != null) ? redirectDate : LocalDate.now().plusDays(1);
        String redirectTarget = "redirect:/predictions/" + placeId + "?date=" + targetDate + "#live-crowd";

        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("reportError",
                    bindingResult.getAllErrors().get(0).getDefaultMessage());
            return redirectTarget;
        }

        try {
            User user = userService.findByEmailOrThrow(principal.getName());
            var saved = liveCrowdService.submitReport(user, placeId, form, photo);
            String msg = Boolean.TRUE.equals(saved.getIsVerifiedOnSite())
                    ? "Live crowd report submitted with Verified On-Site GPS badge!"
                    : "Live crowd report submitted! Thank you for helping fellow travelers.";
            redirectAttributes.addFlashAttribute("reportSuccess", msg);
        } catch (IllegalArgumentException | IllegalStateException | SecurityException ex) {
            redirectAttributes.addFlashAttribute("reportError", ex.getMessage());
        }

        return redirectTarget;
    }

    private boolean isTripGateUnlocked(Authentication authentication, HttpSession session) {
        if (authentication == null) {
            return false;
        }
        boolean isAdmin = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch("ROLE_ADMIN"::equals);
        if (isAdmin) {
            return true;
        }
        return Boolean.TRUE.equals(session.getAttribute(CustomAuthSuccessHandler.SESSION_TRIP_GATE_UNLOCKED));
    }
}
