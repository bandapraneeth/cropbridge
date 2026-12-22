package com.cropbridge.controller;

import com.cropbridge.dto.BuyerQuote;
import com.cropbridge.dto.CompareRequest;
import com.cropbridge.dto.ComparisonResult;
import com.cropbridge.dto.ProfileForm;
import com.cropbridge.entity.*;
import com.cropbridge.exception.BusinessException;
import com.cropbridge.service.*;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Controller
@RequestMapping("/seller")
public class SellerController {

    private final UserService userService;
    private final CropService cropService;
    private final MarketService marketService;
    private final PriceService priceService;
    private final ComparisonService comparisonService;
    private final SaleService saleService;
    private final BuyerOfferService offerService;
    private final NotificationService notificationService;
    private final FeedbackService feedbackService;
    private final WeatherService weatherService;
    private final LocationService locationService;

    public SellerController(UserService userService, CropService cropService, MarketService marketService,
                            PriceService priceService, ComparisonService comparisonService,
                            SaleService saleService, BuyerOfferService offerService,
                            NotificationService notificationService, FeedbackService feedbackService,
                            WeatherService weatherService, LocationService locationService) {
        this.userService = userService;
        this.cropService = cropService;
        this.marketService = marketService;
        this.priceService = priceService;
        this.comparisonService = comparisonService;
        this.saleService = saleService;
        this.offerService = offerService;
        this.notificationService = notificationService;
        this.feedbackService = feedbackService;
        this.weatherService = weatherService;
        this.locationService = locationService;
    }

    // ---------------------------------------------------------------- dashboard
    @GetMapping("/dashboard")
    public String dashboard(Principal principal, Model model) {
        User user = userService.getByEmail(principal.getName());
        model.addAttribute("crops", cropService.findActive());
        model.addAttribute("recentSales", saleService.recentForSeller(user));
        model.addAttribute("completedCount", saleService.countForSeller(user, SaleStatus.ACCEPTED));
        model.addAttribute("pendingCount", saleService.countForSeller(user, SaleStatus.PENDING));
        model.addAttribute("totalProfit", saleService.totalProfitForSeller(user));
        model.addAttribute("notifications", notificationService.forUser(user, 4));
        weatherService.forecast(user.getLatitude(), user.getLongitude())
                .ifPresent(w -> model.addAttribute("weather", w));
        return "seller/dashboard";
    }

    // ------------------------------------------------------------------- prices
    @GetMapping("/prices")
    public String prices(@RequestParam(required = false) Long cropId, Model model) {
        List<CropPrice> prices = priceService.latestAll();
        if (cropId != null) {
            prices = prices.stream().filter(p -> p.getCrop().getId().equals(cropId)).toList();
        }
        model.addAttribute("prices", prices);
        model.addAttribute("crops", cropService.findActive());
        model.addAttribute("selectedCropId", cropId);
        model.addAttribute("pricesAction", "/seller/prices");
        return "seller/prices";
    }

    // ------------------------------------------------- net-profit comparison
    @GetMapping("/compare")
    public String compare(@ModelAttribute("req") CompareRequest req, Principal principal, Model model) {
        User user = userService.getByEmail(principal.getName());
        model.addAttribute("crops", cropService.findActive());
        model.addAttribute("districts", locationService.getDistricts());
        model.addAttribute("vehicles", VehicleType.values());

        boolean usesGps = req.getLatitude() != null && req.getLongitude() != null;
        if (!usesGps && (req.getDistrict() == null || req.getDistrict().isBlank())) {
            req.setDistrict(user.getDistrict());
        }
        if (req.getCropId() == null) {
            return "seller/compare";
        }
        if (req.getQuantity() == null || req.getQuantity() < 0.5 || req.getQuantity() > 5000) {
            model.addAttribute("formError", "compare.error.quantity");
            return "seller/compare";
        }
        if (req.getVehicle() == null) {
            req.setVehicle(VehicleType.PICKUP);
        }
        double[] origin = resolveOrigin(req, user);
        if (origin == null) {
            model.addAttribute("formError", "compare.error.location");
            return "seller/compare";
        }
        int maxDistance = req.getMaxDistance() == null ? 200 : Math.min(Math.max(req.getMaxDistance(), 10), 1000);
        Crop crop = cropService.get(req.getCropId());
        ComparisonResult result = comparisonService.compare(
                crop, req.getQuantity(), req.getVehicle(), origin[0], origin[1], maxDistance);
        model.addAttribute("result", result);
        model.addAttribute("usesGps", usesGps);
        model.addAttribute("originDistrict", req.getDistrict());
        return "seller/compare";
    }

    private double[] resolveOrigin(CompareRequest req, User user) {
        if (req.getLatitude() != null && req.getLongitude() != null) {
            return new double[]{req.getLatitude(), req.getLongitude()};
        }
        Optional<double[]> fromDistrict = locationService.coordinates(req.getDistrict());
        if (fromDistrict.isPresent()) {
            return fromDistrict.get();
        }
        if (user.getLatitude() != null && user.getLongitude() != null) {
            return new double[]{user.getLatitude(), user.getLongitude()};
        }
        return null;
    }

    // --------------------------------------------------- market venues & buyers
    @GetMapping("/venues")
    public String venues(Principal principal, Model model) {
        User user = userService.getByEmail(principal.getName());
        model.addAttribute("venues", marketService.venues(user.getLatitude(), user.getLongitude()));
        model.addAttribute("homeDistrict", user.getDistrict());
        return "seller/venues";
    }

    @GetMapping("/venues/{id}")
    public String venue(@PathVariable Long id, @ModelAttribute("req") CompareRequest req,
                        Principal principal, Model model) {
        User user = userService.getByEmail(principal.getName());
        Market market = marketService.get(id);
        model.addAttribute("market", market);
        model.addAttribute("crops", cropService.findActive());
        model.addAttribute("districts", locationService.getDistricts());
        model.addAttribute("vehicles", VehicleType.values());
        model.addAttribute("mandiPrices", priceService.latestForMarket(id));
        model.addAttribute("buyerCount", userService.buyersForMarket(id).size());
        model.addAttribute("offers", offerService.activeForMarket(id));

        boolean usesGps = req.getLatitude() != null && req.getLongitude() != null;
        if (!usesGps && (req.getDistrict() == null || req.getDistrict().isBlank())) {
            req.setDistrict(user.getDistrict());
        }
        if (req.getVehicle() == null) {
            req.setVehicle(VehicleType.PICKUP);
        }
        if (req.getCropId() == null) {
            return "seller/venue";
        }
        if (req.getQuantity() == null || req.getQuantity() < 0.5 || req.getQuantity() > 5000) {
            model.addAttribute("formError", "compare.error.quantity");
            return "seller/venue";
        }
        double[] origin = resolveOrigin(req, user);
        if (origin == null) {
            model.addAttribute("formError", "compare.error.location");
            return "seller/venue";
        }
        Crop crop = cropService.get(req.getCropId());
        List<BuyerQuote> quotes = saleService.quotes(market, crop, req.getQuantity(), req.getVehicle(),
                origin[0], origin[1]);
        model.addAttribute("selectedCrop", crop);
        model.addAttribute("quotes", quotes);
        model.addAttribute("originLat", origin[0]);
        model.addAttribute("originLon", origin[1]);
        model.addAttribute("usesGps", usesGps);
        return "seller/venue";
    }

    // --------------------------------------------------------------------- sales
    @GetMapping("/sales")
    public String sales(Principal principal, Model model) {
        User user = userService.getByEmail(principal.getName());
        model.addAttribute("sales", saleService.forSeller(user));
        model.addAttribute("totalProfit", saleService.totalProfitForSeller(user));
        return "seller/sales";
    }

    @PostMapping("/sales")
    public String placeSale(@RequestParam Long offerId, @RequestParam double quantity,
                            @RequestParam VehicleType vehicle, @RequestParam double originLat,
                            @RequestParam double originLon, Principal principal, RedirectAttributes redirect) {
        User user = userService.getByEmail(principal.getName());
        try {
            saleService.placeSale(user, offerId, quantity, vehicle, originLat, originLon);
            redirect.addFlashAttribute("flash", "sale.placed");
            return "redirect:/seller/sales";
        } catch (BusinessException ex) {
            redirect.addFlashAttribute("flashError", ex.getMessage());
            return "redirect:/seller/venues";
        }
    }

    @PostMapping("/sales/{id}/cancel")
    public String cancelSale(@PathVariable Long id, Principal principal, RedirectAttributes redirect) {
        try {
            saleService.cancel(userService.getByEmail(principal.getName()), id);
            redirect.addFlashAttribute("flash", "sale.cancelled");
        } catch (BusinessException ex) {
            redirect.addFlashAttribute("flashError", ex.getMessage());
        }
        return "redirect:/seller/sales";
    }

    // ------------------------------------------- price history & demand
    @GetMapping("/trends")
    public String trends(@RequestParam(required = false) Long cropId, Model model) {
        List<Crop> crops = cropService.findActive();
        Crop selected = null;
        if (cropId != null) {
            selected = cropService.get(cropId);
        } else if (!crops.isEmpty()) {
            selected = crops.get(0);
        }
        model.addAttribute("crops", crops);
        model.addAttribute("selected", selected);
        if (selected != null) {
            model.addAttribute("latestPrices", priceService.latestForCrop(selected.getId()));
        }
        return "seller/trends";
    }

    @GetMapping("/trends/data")
    @ResponseBody
    public Map<String, Object> trendData(@RequestParam Long cropId,
                                         @RequestParam(defaultValue = "14") int days) {
        return priceService.trendData(cropId, Math.min(Math.max(days, 7), 60));
    }

    // ------------------------------------------- notifications / help / feedback
    @GetMapping("/notifications")
    public String notifications(Principal principal, Model model) {
        User user = userService.getByEmail(principal.getName());
        model.addAttribute("notifications", notificationService.forUser(user, 30));
        return "seller/notifications";
    }

    @GetMapping("/help")
    public String help() {
        return "seller/help";
    }

    @GetMapping("/feedback")
    public String feedback(Principal principal, Model model) {
        User user = userService.getByEmail(principal.getName());
        model.addAttribute("items", feedbackService.forUser(user));
        return "seller/feedback";
    }

    @PostMapping("/feedback")
    public String submitFeedback(@RequestParam String subject, @RequestParam String message,
                                 @RequestParam(required = false) Integer rating,
                                 Principal principal, RedirectAttributes redirect) {
        if (subject.isBlank() || message.isBlank() || subject.length() > 150 || message.length() > 1000
                || (rating != null && (rating < 1 || rating > 5))) {
            redirect.addFlashAttribute("flashError", "feedback.invalid");
            return "redirect:/seller/feedback";
        }
        feedbackService.submit(userService.getByEmail(principal.getName()), subject, message, rating);
        redirect.addFlashAttribute("flash", "feedback.thanks");
        return "redirect:/seller/feedback";
    }

    // ------------------------------------------------------------------ profile
    @GetMapping("/profile")
    public String profile(Principal principal, Model model) {
        User user = userService.getByEmail(principal.getName());
        ProfileForm form = new ProfileForm();
        form.setFullName(user.getFullName());
        form.setPhone(user.getPhone());
        form.setDistrict(user.getDistrict());
        form.setPreferredLanguage(user.getPreferredLanguage());
        model.addAttribute("form", form);
        model.addAttribute("districts", locationService.getDistricts());
        return "seller/profile";
    }

    @PostMapping("/profile")
    public String updateProfile(@Valid @ModelAttribute("form") ProfileForm form, BindingResult result,
                                Principal principal, Model model, RedirectAttributes redirect) {
        if (form.getDistrict() == null || form.getDistrict().isBlank()) {
            result.rejectValue("district", "required", "Please choose your district");
        }
        if (result.hasErrors()) {
            model.addAttribute("districts", locationService.getDistricts());
            return "seller/profile";
        }
        User user = userService.getByEmail(principal.getName());
        userService.updateProfile(user, form);
        redirect.addFlashAttribute("flash", "profile.saved");
        return "redirect:/seller/profile?lang=" + ("te".equals(form.getPreferredLanguage()) ? "te" : "en");
    }
}
