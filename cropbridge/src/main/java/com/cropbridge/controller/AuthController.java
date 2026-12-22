package com.cropbridge.controller;

import com.cropbridge.dto.RegistrationForm;
import com.cropbridge.service.LocationService;
import com.cropbridge.service.MarketService;
import com.cropbridge.service.UserService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class AuthController {

    private final UserService userService;
    private final LocationService locationService;
    private final MarketService marketService;

    public AuthController(UserService userService, LocationService locationService,
                          MarketService marketService) {
        this.userService = userService;
        this.locationService = locationService;
        this.marketService = marketService;
    }

    private void addRegisterLists(Model model) {
        model.addAttribute("districts", locationService.getDistricts());
        model.addAttribute("markets", marketService.findActive());
    }

    @GetMapping("/")
    public String home() {
        return "index";
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/offline")
    public String offline() {
        return "offline";
    }

    @GetMapping("/register")
    public String registerForm(Model model) {
        model.addAttribute("form", new RegistrationForm());
        addRegisterLists(model);
        return "register";
    }

    @PostMapping("/register")
    public String register(@Valid @ModelAttribute("form") RegistrationForm form,
                           BindingResult result, Model model) {
        if (form.getPassword() != null && form.getConfirmPassword() != null
                && !form.getPassword().equals(form.getConfirmPassword())) {
            result.rejectValue("confirmPassword", "mismatch", "Passwords do not match");
        }
        if (form.getEmail() != null && !result.hasFieldErrors("email")
                && userService.emailExists(form.getEmail())) {
            result.rejectValue("email", "exists", "This email is already registered. Try logging in.");
        }
        boolean buyer = "BUYER".equals(form.getAccountType());
        if (buyer) {
            if (form.getBusinessName() == null || form.getBusinessName().isBlank()) {
                result.rejectValue("businessName", "required", "Please enter your business name");
            }
            if (form.getMarketId() == null) {
                result.rejectValue("marketId", "required", "Please choose the market where you buy");
            }
        } else if (form.getDistrict() == null || form.getDistrict().isBlank()) {
            result.rejectValue("district", "required", "Please choose your district");
        }
        if (result.hasErrors()) {
            addRegisterLists(model);
            return "register";
        }
        userService.register(form);
        return "redirect:/login?registered";
    }
}
