package com.cropbridge.controller;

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

import java.math.BigDecimal;
import java.security.Principal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/buyer")
public class BuyerController {

    private final UserService userService;
    private final CropService cropService;
    private final MarketService marketService;
    private final PriceService priceService;
    private final SaleService saleService;
    private final BuyerOfferService offerService;
    private final NotificationService notificationService;

    public BuyerController(UserService userService, CropService cropService, MarketService marketService,
                           PriceService priceService, SaleService saleService,
                           BuyerOfferService offerService, NotificationService notificationService) {
        this.userService = userService;
        this.cropService = cropService;
        this.marketService = marketService;
        this.priceService = priceService;
        this.saleService = saleService;
        this.offerService = offerService;
        this.notificationService = notificationService;
    }

    private User current(Principal principal) {
        return userService.getByEmail(principal.getName());
    }

    // ---------------------------------------------------------------- dashboard
    @GetMapping("/dashboard")
    public String dashboard(Principal principal, Model model) {
        User user = current(principal);
        model.addAttribute("pending", saleService.forBuyer(user).stream()
                .filter(s -> s.getStatus() == SaleStatus.PENDING).toList());
        model.addAttribute("completedCount", saleService.countForBuyer(user, SaleStatus.ACCEPTED));
        model.addAttribute("totalPurchases", saleService.totalPurchasesForBuyer(user));
        model.addAttribute("totalQuantity", saleService.totalQuantityForBuyer(user));
        model.addAttribute("offerCount", offerService.activeCount(user));
        model.addAttribute("recentDeals", saleService.recentCompletedForBuyer(user));
        model.addAttribute("notifications", notificationService.forUser(user, 4));
        return "buyer/dashboard";
    }

    // ------------------------------------------------------ my buying rates
    @GetMapping("/offers")
    public String offers(Principal principal, Model model) {
        User user = current(principal);
        List<BuyerOffer> offers = offerService.forBuyer(user);
        Map<Long, BigDecimal> mandi = new HashMap<>();
        if (user.getMarket() != null) {
            for (CropPrice p : priceService.latestForMarket(user.getMarket().getId())) {
                mandi.put(p.getCrop().getId(), p.getPricePerQuintal());
            }
        }
        model.addAttribute("offers", offers);
        model.addAttribute("mandi", mandi);
        model.addAttribute("crops", cropService.findActive());
        return "buyer/offers";
    }

    @PostMapping("/offers")
    public String saveOffer(@RequestParam Long cropId, @RequestParam BigDecimal pricePerQuintal,
                            @RequestParam(required = false) Double maxQuantity,
                            Principal principal, RedirectAttributes redirect) {
        try {
            offerService.save(current(principal), cropId, pricePerQuintal, maxQuantity);
            redirect.addFlashAttribute("flash", "offer.saved");
        } catch (BusinessException ex) {
            redirect.addFlashAttribute("flashError", ex.getMessage());
        }
        return "redirect:/buyer/offers";
    }

    @PostMapping("/offers/{id}/toggle")
    public String toggleOffer(@PathVariable Long id, Principal principal, RedirectAttributes redirect) {
        try {
            offerService.toggle(current(principal), id);
        } catch (BusinessException ex) {
            redirect.addFlashAttribute("flashError", ex.getMessage());
        }
        return "redirect:/buyer/offers";
    }

    @PostMapping("/offers/{id}/delete")
    public String deleteOffer(@PathVariable Long id, Principal principal, RedirectAttributes redirect) {
        try {
            offerService.delete(current(principal), id);
            redirect.addFlashAttribute("flash", "offer.deleted");
        } catch (BusinessException ex) {
            redirect.addFlashAttribute("flashError", ex.getMessage());
        }
        return "redirect:/buyer/offers";
    }

    // ---------------------------------------------------- sale requests
    @GetMapping("/requests")
    public String requests(Principal principal, Model model) {
        model.addAttribute("sales", saleService.forBuyer(current(principal)));
        return "buyer/requests";
    }

    @PostMapping("/requests/{id}/accept")
    public String accept(@PathVariable Long id, Principal principal, RedirectAttributes redirect) {
        try {
            saleService.accept(current(principal), id);
            redirect.addFlashAttribute("flash", "sale.accepted");
        } catch (BusinessException ex) {
            redirect.addFlashAttribute("flashError", ex.getMessage());
        }
        return "redirect:/buyer/requests";
    }

    @PostMapping("/requests/{id}/reject")
    public String reject(@PathVariable Long id, Principal principal, RedirectAttributes redirect) {
        try {
            saleService.reject(current(principal), id);
            redirect.addFlashAttribute("flash", "sale.rejectedMsg");
        } catch (BusinessException ex) {
            redirect.addFlashAttribute("flashError", ex.getMessage());
        }
        return "redirect:/buyer/requests";
    }

    // ----------------------------------------------- market rates, alerts
    @GetMapping("/prices")
    public String prices(@RequestParam(required = false) Long cropId, Model model) {
        List<CropPrice> prices = priceService.latestAll();
        if (cropId != null) {
            prices = prices.stream().filter(p -> p.getCrop().getId().equals(cropId)).toList();
        }
        model.addAttribute("prices", prices);
        model.addAttribute("crops", cropService.findActive());
        model.addAttribute("selectedCropId", cropId);
        model.addAttribute("pricesAction", "/buyer/prices");
        return "seller/prices";
    }

    @GetMapping("/notifications")
    public String notifications(Principal principal, Model model) {
        model.addAttribute("notifications", notificationService.forUser(current(principal), 30));
        return "seller/notifications";
    }

    // ------------------------------------------------------------------ profile
    @GetMapping("/profile")
    public String profile(Principal principal, Model model) {
        User user = current(principal);
        ProfileForm form = new ProfileForm();
        form.setFullName(user.getFullName());
        form.setPhone(user.getPhone());
        form.setBusinessName(user.getBusinessName());
        form.setMarketId(user.getMarket() == null ? null : user.getMarket().getId());
        form.setPreferredLanguage(user.getPreferredLanguage());
        model.addAttribute("form", form);
        model.addAttribute("markets", marketService.findActive());
        return "buyer/profile";
    }

    @PostMapping("/profile")
    public String updateProfile(@Valid @ModelAttribute("form") ProfileForm form, BindingResult result,
                                Principal principal, Model model, RedirectAttributes redirect) {
        if (form.getBusinessName() == null || form.getBusinessName().isBlank()) {
            result.rejectValue("businessName", "required", "Please enter your business name");
        }
        if (form.getMarketId() == null) {
            result.rejectValue("marketId", "required", "Please choose your market");
        }
        if (result.hasErrors()) {
            model.addAttribute("markets", marketService.findActive());
            return "buyer/profile";
        }
        userService.updateProfile(current(principal), form);
        redirect.addFlashAttribute("flash", "profile.saved");
        return "redirect:/buyer/profile?lang=" + ("te".equals(form.getPreferredLanguage()) ? "te" : "en");
    }
}
