package com.pune.crowdprediction.controller;

import com.pune.crowdprediction.dto.HolidayForm;
import com.pune.crowdprediction.dto.PlaceForm;
import com.pune.crowdprediction.model.TouristPlace;
import com.pune.crowdprediction.service.HolidayService;
import com.pune.crowdprediction.service.LiveCrowdService;
import com.pune.crowdprediction.service.TouristPlaceService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final TouristPlaceService placeService;
    private final HolidayService holidayService;
    private final LiveCrowdService liveCrowdService;

    public AdminController(TouristPlaceService placeService,
                           HolidayService holidayService,
                           LiveCrowdService liveCrowdService) {
        this.placeService = placeService;
        this.holidayService = holidayService;
        this.liveCrowdService = liveCrowdService;
    }

    @GetMapping({"", "/dashboard"})
    public String adminDashboard(@RequestParam(value = "editPlaceId", required = false) Long editPlaceId,
                                 @RequestParam(value = "tab", required = false) String tab,
                                 Model model) {
        if (!model.containsAttribute("placeForm")) {
            if (editPlaceId != null) {
                TouristPlace existing = placeService.findByIdOrThrow(editPlaceId);
                model.addAttribute("placeForm", placeService.toForm(existing));
                model.addAttribute("editingPlace", true);
            } else {
                model.addAttribute("placeForm", new PlaceForm());
                model.addAttribute("editingPlace", false);
            }
        }
        if (!model.containsAttribute("holidayForm")) {
            model.addAttribute("holidayForm", new HolidayForm());
        }

        model.addAttribute("places", placeService.findAllOrdered());
        model.addAttribute("holidays", holidayService.findAll());
        model.addAttribute("reports", liveCrowdService.findAllReportsForModeration());
        model.addAttribute("activeTab", tab != null ? tab : "places");
        return "admin-dashboard";
    }

    @PostMapping("/places")
    public String savePlace(@Valid @ModelAttribute("placeForm") PlaceForm placeForm,
                            BindingResult bindingResult,
                            RedirectAttributes redirectAttributes,
                            Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("holidayForm", new HolidayForm());
            model.addAttribute("places", placeService.findAllOrdered());
            model.addAttribute("holidays", holidayService.findAll());
            model.addAttribute("reports", liveCrowdService.findAllReportsForModeration());
            model.addAttribute("editingPlace", placeForm.getPlaceId() != null);
            model.addAttribute("activeTab", "places");
            return "admin-dashboard";
        }
        try {
            TouristPlace saved = placeService.saveOrUpdate(placeForm);
            redirectAttributes.addFlashAttribute("adminSuccess",
                    "Saved destination: " + saved.getName());
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("adminError",
                    "Could not save destination: " + ex.getMessage());
        }
        return "redirect:/admin?tab=places";
    }

    @PostMapping("/places/{placeId}/delete")
    public String deletePlace(@PathVariable Long placeId, RedirectAttributes redirectAttributes) {
        placeService.deletePlace(placeId);
        redirectAttributes.addFlashAttribute("adminSuccess", "Tourist place deleted.");
        return "redirect:/admin?tab=places";
    }

    @PostMapping("/places/import")
    public String importPlacesCsv(@RequestParam("csvFile") MultipartFile csvFile,
                                  @RequestParam(value = "regionFilter", required = false) String regionFilter,
                                  RedirectAttributes redirectAttributes) {
        try {
            int count = placeService.importFromCsv(csvFile, regionFilter);
            redirectAttributes.addFlashAttribute("adminSuccess",
                    "Imported/updated " + count + " destinations from CSV.");
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("adminError",
                    "CSV import failed: " + ex.getMessage());
        }
        return "redirect:/admin?tab=places";
    }

    @PostMapping("/holidays")
    public String saveHoliday(@Valid @ModelAttribute("holidayForm") HolidayForm holidayForm,
                              BindingResult bindingResult,
                              RedirectAttributes redirectAttributes,
                              Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("placeForm", new PlaceForm());
            model.addAttribute("places", placeService.findAllOrdered());
            model.addAttribute("holidays", holidayService.findAll());
            model.addAttribute("reports", liveCrowdService.findAllReportsForModeration());
            model.addAttribute("editingPlace", false);
            model.addAttribute("activeTab", "holidays");
            return "admin-dashboard";
        }
        holidayService.saveHoliday(holidayForm);
        redirectAttributes.addFlashAttribute("adminSuccess",
                "Added holiday surge date: " + holidayForm.getEventName() + " (" + holidayForm.getEventDate() + ").");
        return "redirect:/admin?tab=holidays";
    }

    @PostMapping("/holidays/{holidayId}/delete")
    public String deleteHoliday(@PathVariable Long holidayId, RedirectAttributes redirectAttributes) {
        holidayService.deleteHoliday(holidayId);
        redirectAttributes.addFlashAttribute("adminSuccess", "Holiday entry removed.");
        return "redirect:/admin?tab=holidays";
    }

    @PostMapping("/reports/{reportId}/delete")
    public String deleteReport(@PathVariable Long reportId, RedirectAttributes redirectAttributes) {
        liveCrowdService.deleteReport(reportId);
        redirectAttributes.addFlashAttribute("adminSuccess", "Live crowd report and attached photo deleted.");
        return "redirect:/admin?tab=moderation";
    }

    @PostMapping("/reports/{reportId}/delete-photo")
    public String deleteReportPhoto(@PathVariable Long reportId, RedirectAttributes redirectAttributes) {
        liveCrowdService.deleteReportPhotoOnly(reportId);
        redirectAttributes.addFlashAttribute("adminSuccess", "Uploaded photo removed from report.");
        return "redirect:/admin?tab=moderation";
    }
}
