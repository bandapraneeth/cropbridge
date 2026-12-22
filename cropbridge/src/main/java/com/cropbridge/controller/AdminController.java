package com.cropbridge.controller;

import com.cropbridge.dto.PriceForm;
import com.cropbridge.entity.Crop;
import com.cropbridge.entity.DemandLevel;
import com.cropbridge.entity.Market;
import com.cropbridge.service.*;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final ReportService reportService;
    private final MarketService marketService;
    private final CropService cropService;
    private final PriceService priceService;
    private final UserService userService;
    private final FeedbackService feedbackService;
    private final NotificationService notificationService;
    private final LocationService locationService;

    public AdminController(ReportService reportService, MarketService marketService, CropService cropService,
                           PriceService priceService, UserService userService, FeedbackService feedbackService,
                           NotificationService notificationService, LocationService locationService) {
        this.reportService = reportService;
        this.marketService = marketService;
        this.cropService = cropService;
        this.priceService = priceService;
        this.userService = userService;
        this.feedbackService = feedbackService;
        this.notificationService = notificationService;
        this.locationService = locationService;
    }

    // ---------------------------------------------------------------- dashboard
    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        model.addAllAttributes(reportService.adminSummary());
        return "admin/dashboard";
    }

    // ------------------------------------------------------------------ markets
    @GetMapping("/markets")
    public String markets(Model model) {
        model.addAttribute("markets", marketService.findAll());
        return "admin/markets";
    }

    @GetMapping("/markets/new")
    public String newMarket(Model model) {
        model.addAttribute("market", new Market());
        model.addAttribute("districts", locationService.getDistricts());
        return "admin/market-form";
    }

    @GetMapping("/markets/{id}/edit")
    public String editMarket(@PathVariable Long id, Model model) {
        model.addAttribute("market", marketService.get(id));
        model.addAttribute("districts", locationService.getDistricts());
        return "admin/market-form";
    }

    @PostMapping("/markets")
    public String saveMarket(@Valid @ModelAttribute("market") Market market, BindingResult result,
                             Model model, RedirectAttributes redirect) {
        if (result.hasErrors()) {
            model.addAttribute("districts", locationService.getDistricts());
            return "admin/market-form";
        }
        marketService.save(market);
        redirect.addFlashAttribute("flashText", "Market saved.");
        return "redirect:/admin/markets";
    }

    @PostMapping("/markets/{id}/toggle")
    public String toggleMarket(@PathVariable Long id, RedirectAttributes redirect) {
        marketService.toggle(id);
        redirect.addFlashAttribute("flashText", "Market status changed.");
        return "redirect:/admin/markets";
    }

    // ------------------------------------------------------------------- crops
    @GetMapping("/crops")
    public String crops(Model model) {
        model.addAttribute("crops", cropService.findAll());
        model.addAttribute("crop", new Crop());
        return "admin/crops";
    }

    @PostMapping("/crops")
    public String saveCrop(@Valid @ModelAttribute("crop") Crop crop, BindingResult result,
                           Model model, RedirectAttributes redirect) {
        if (crop.getName() != null && !result.hasFieldErrors("name") && cropService.nameExists(crop.getName())) {
            result.rejectValue("name", "exists", "A crop with this name already exists");
        }
        if (result.hasErrors()) {
            model.addAttribute("crops", cropService.findAll());
            return "admin/crops";
        }
        cropService.save(crop);
        redirect.addFlashAttribute("flashText", "Crop added.");
        return "redirect:/admin/crops";
    }

    @PostMapping("/crops/{id}/toggle")
    public String toggleCrop(@PathVariable Long id, RedirectAttributes redirect) {
        cropService.toggle(id);
        redirect.addFlashAttribute("flashText", "Crop status changed.");
        return "redirect:/admin/crops";
    }

    // ------------------------------------------------------------------ prices
    @GetMapping("/prices")
    public String prices(Model model) {
        model.addAttribute("form", new PriceForm());
        fillPriceModel(model);
        return "admin/prices";
    }

    @PostMapping("/prices")
    public String savePrice(@Valid @ModelAttribute("form") PriceForm form, BindingResult result,
                            Model model, RedirectAttributes redirect) {
        if (result.hasErrors()) {
            fillPriceModel(model);
            return "admin/prices";
        }
        priceService.savePrice(form);
        redirect.addFlashAttribute("flashText", "Price saved.");
        return "redirect:/admin/prices";
    }

    private void fillPriceModel(Model model) {
        model.addAttribute("markets", marketService.findActive());
        model.addAttribute("crops", cropService.findActive());
        model.addAttribute("demandLevels", DemandLevel.values());
        model.addAttribute("recent", priceService.recentEntries());
    }

    // ------------------------------------------------------------------ demand
    @GetMapping("/demand")
    public String demand(Model model) {
        model.addAttribute("prices", priceService.latestAll());
        model.addAttribute("demandLevels", DemandLevel.values());
        return "admin/demand";
    }

    @PostMapping("/demand/{priceId}")
    public String updateDemand(@PathVariable Long priceId, @RequestParam DemandLevel level,
                               RedirectAttributes redirect) {
        priceService.updateDemand(priceId, level);
        redirect.addFlashAttribute("flashText", "Demand updated.");
        return "redirect:/admin/demand";
    }

    // ------------------------------------------------------------------- users
    @GetMapping("/users")
    public String users(Model model) {
        model.addAttribute("users", userService.nonAdminUsers());
        return "admin/users";
    }

    @PostMapping("/users/{id}/toggle")
    public String toggleUser(@PathVariable Long id, RedirectAttributes redirect) {
        userService.toggleEnabled(id);
        redirect.addFlashAttribute("flashText", "Account status changed.");
        return "redirect:/admin/users";
    }

    // ---------------------------------------------------------------- feedback
    @GetMapping("/feedback")
    public String feedback(Model model) {
        model.addAttribute("items", feedbackService.all());
        return "admin/feedback";
    }

    @PostMapping("/feedback/{id}/toggle")
    public String toggleFeedback(@PathVariable Long id) {
        feedbackService.toggleResolved(id);
        return "redirect:/admin/feedback";
    }

    // ----------------------------------------------------------- notifications
    @GetMapping("/notifications")
    public String notifications(Model model) {
        model.addAttribute("items", notificationService.recentBroadcasts());
        return "admin/notifications";
    }

    @PostMapping("/notifications")
    public String sendNotification(@RequestParam String title, @RequestParam String message,
                                   @RequestParam(defaultValue = "INFO") String type,
                                   RedirectAttributes redirect) {
        if (title.isBlank() || message.isBlank()) {
            redirect.addFlashAttribute("flashErrorText", "Title and message are both required.");
            return "redirect:/admin/notifications";
        }
        String safeType = type.equals("ALERT") || type.equals("PRICE") ? type : "INFO";
        notificationService.broadcast(title.trim(), message.trim(), safeType);
        redirect.addFlashAttribute("flashText", "Notification sent to everyone.");
        return "redirect:/admin/notifications";
    }
}
