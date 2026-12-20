package com.pune.crowdprediction.controller;

import com.pune.crowdprediction.config.CustomAuthSuccessHandler;
import com.pune.crowdprediction.dto.PlanVisitForm;
import com.pune.crowdprediction.model.PlannedVisit;
import com.pune.crowdprediction.model.TimeSlot;
import com.pune.crowdprediction.model.User;
import com.pune.crowdprediction.repository.PlannedVisitRepository;
import com.pune.crowdprediction.service.TouristPlaceService;
import com.pune.crowdprediction.service.TripPlannerService;
import com.pune.crowdprediction.service.UserService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.time.LocalDate;

@Controller
public class TripPlannerController {

    private final TouristPlaceService placeService;
    private final TripPlannerService tripPlannerService;
    private final UserService userService;
    private final PlannedVisitRepository plannedVisitRepository;

    public TripPlannerController(TouristPlaceService placeService,
                                 TripPlannerService tripPlannerService,
                                 UserService userService,
                                 PlannedVisitRepository plannedVisitRepository) {
        this.placeService = placeService;
        this.tripPlannerService = tripPlannerService;
        this.userService = userService;
        this.plannedVisitRepository = plannedVisitRepository;
    }

    @GetMapping("/plan-visit")
    public String showPlanVisitGate(@RequestParam(value = "gateRequired", required = false) Boolean gateRequired,
                                    Principal principal,
                                    HttpSession session,
                                    Model model) {
        User user = userService.findByEmailOrThrow(principal.getName());
        if (!model.containsAttribute("planVisitForm")) {
            PlanVisitForm form = new PlanVisitForm();
            form.setVisitDate(LocalDate.now().plusDays(1));
            form.setTimeSlot(TimeSlot.MORNING);
            form.setGroupSize(1);
            model.addAttribute("planVisitForm", form);
        }
        model.addAttribute("places", placeService.findAllOrdered());
        model.addAttribute("timeSlots", TimeSlot.values());
        model.addAttribute("minDate", LocalDate.now());
        model.addAttribute("tomorrowDate", LocalDate.now().plusDays(1));
        model.addAttribute("dayAfterDate", LocalDate.now().plusDays(2));
        model.addAttribute("upcomingPlans", tripPlannerService.findUpcomingPlansForUser(user.getUserId()));
        model.addAttribute("gateUnlocked",
                Boolean.TRUE.equals(session.getAttribute(CustomAuthSuccessHandler.SESSION_TRIP_GATE_UNLOCKED)));
        model.addAttribute("gateRequired", Boolean.TRUE.equals(gateRequired));
        model.addAttribute("currentUser", user);
        return "plan-visit";
    }

    @PostMapping("/plan-visit")
    public String submitPlanVisit(@Valid @ModelAttribute("planVisitForm") PlanVisitForm form,
                                  BindingResult bindingResult,
                                  Principal principal,
                                  HttpSession session,
                                  RedirectAttributes redirectAttributes,
                                  Model model) {
        User user = userService.findByEmailOrThrow(principal.getName());
        if (bindingResult.hasErrors()) {
            model.addAttribute("places", placeService.findAllOrdered());
            model.addAttribute("timeSlots", TimeSlot.values());
            model.addAttribute("minDate", LocalDate.now());
            model.addAttribute("tomorrowDate", LocalDate.now().plusDays(1));
            model.addAttribute("dayAfterDate", LocalDate.now().plusDays(2));
            model.addAttribute("upcomingPlans", tripPlannerService.findUpcomingPlansForUser(user.getUserId()));
            model.addAttribute("currentUser", user);
            return "plan-visit";
        }

        PlannedVisit saved = tripPlannerService.saveOrUpdatePlan(user, form);
        session.setAttribute(CustomAuthSuccessHandler.SESSION_TRIP_GATE_UNLOCKED, Boolean.TRUE);
        session.setAttribute("activePlanId", saved.getPlanId());

        redirectAttributes.addFlashAttribute("planSuccess",
                "Trip plan saved for " + saved.getPlace().getName() + " on " + saved.getVisitDate()
                        + " (" + saved.getGroupSize() + " traveler" + (saved.getGroupSize() > 1 ? "s" : "") + ").");

        return "redirect:/predictions/" + saved.getPlace().getPlaceId() + "?date=" + saved.getVisitDate();
    }

    @GetMapping("/plan-visit/resume/{planId}")
    public String resumeSavedPlan(@PathVariable Long planId,
                                  Principal principal,
                                  HttpSession session,
                                  RedirectAttributes redirectAttributes) {
        User user = userService.findByEmailOrThrow(principal.getName());
        PlannedVisit plan = plannedVisitRepository.findById(planId)
                .orElseThrow(() -> new IllegalArgumentException("Saved trip plan not found."));

        if (!plan.getUser().getUserId().equals(user.getUserId())) {
            redirectAttributes.addFlashAttribute("errorMessage", "You can only open your own saved trip plans.");
            return "redirect:/plan-visit";
        }

        session.setAttribute(CustomAuthSuccessHandler.SESSION_TRIP_GATE_UNLOCKED, Boolean.TRUE);
        session.setAttribute("activePlanId", plan.getPlanId());
        return "redirect:/predictions/" + plan.getPlace().getPlaceId() + "?date=" + plan.getVisitDate();
    }
}
