package com.cropbridge.config;

import com.cropbridge.entity.Role;
import com.cropbridge.entity.SaleStatus;
import com.cropbridge.service.SaleService;
import com.cropbridge.service.UserService;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import java.security.Principal;

/** Makes the signed-in user available to every template as ${currentUser}. */
@ControllerAdvice
public class GlobalModelAdvice {

    private final UserService userService;
    private final SaleService saleService;

    public GlobalModelAdvice(UserService userService, SaleService saleService) {
        this.userService = userService;
        this.saleService = saleService;
    }

    @ModelAttribute
    public void addCurrentUser(Model model, Principal principal) {
        if (principal != null) {
            userService.findByEmail(principal.getName()).ifPresent(user -> {
                model.addAttribute("currentUser", user);
                if (user.getRole() == Role.BUYER) {
                    // badge on the Requests menu item
                    model.addAttribute("pendingRequests", saleService.countForBuyer(user, SaleStatus.PENDING));
                }
            });
        }
    }
}
