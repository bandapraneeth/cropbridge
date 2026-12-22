package com.cropbridge.service;

import com.cropbridge.dto.ProfileForm;
import com.cropbridge.dto.RegistrationForm;
import com.cropbridge.entity.Market;
import com.cropbridge.entity.Role;
import com.cropbridge.entity.User;
import com.cropbridge.repository.UserRepository;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final LocationService locationService;
    private final MarketService marketService;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder,
                       LocationService locationService, MarketService marketService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.locationService = locationService;
        this.marketService = marketService;
    }

    public Optional<User> findByEmail(String email) {
        return userRepository.findByEmail(email.trim().toLowerCase());
    }

    public User getByEmail(String email) {
        return findByEmail(email).orElseThrow(() -> new UsernameNotFoundException("Unknown user " + email));
    }

    public boolean emailExists(String email) {
        return userRepository.existsByEmail(email.trim().toLowerCase());
    }

    public long countByRole(Role role) { return userRepository.countByRole(role); }

    public List<User> nonAdminUsers() { return userRepository.findByRoleNotOrderByCreatedAtDesc(Role.ADMIN); }

    public List<User> buyersForMarket(Long marketId) { return userRepository.findBuyersByMarket(marketId); }

    /** Creates a SELLER or a BUYER account from the registration form. */
    @Transactional
    public User register(RegistrationForm form) {
        boolean buyer = "BUYER".equals(form.getAccountType());
        User user = new User();
        user.setFullName(form.getFullName().trim());
        user.setEmail(form.getEmail().trim().toLowerCase());
        user.setPhone(form.getPhone());
        user.setPassword(passwordEncoder.encode(form.getPassword()));
        user.setRole(buyer ? Role.BUYER : Role.SELLER);
        user.setPreferredLanguage("te".equals(form.getPreferredLanguage()) ? "te" : "en");
        if (buyer) {
            user.setBusinessName(form.getBusinessName().trim());
            applyMarket(user, marketService.get(form.getMarketId()));
        } else {
            applyDistrict(user, form.getDistrict());
        }
        return userRepository.save(user);
    }

    @Transactional
    public User createBuyer(String name, String businessName, String email, String rawPassword,
                            String phone, Market market) {
        User user = new User();
        user.setFullName(name);
        user.setBusinessName(businessName);
        user.setEmail(email.toLowerCase());
        user.setPhone(phone);
        user.setPassword(passwordEncoder.encode(rawPassword));
        user.setRole(Role.BUYER);
        applyMarket(user, market);
        return userRepository.save(user);
    }

    @Transactional
    public User createWithRole(String name, String email, String rawPassword, Role role, String district) {
        User user = new User();
        user.setFullName(name);
        user.setEmail(email.toLowerCase());
        user.setPassword(passwordEncoder.encode(rawPassword));
        user.setRole(role);
        applyDistrict(user, district);
        return userRepository.save(user);
    }

    @Transactional
    public User updateProfile(User user, ProfileForm form) {
        user.setFullName(form.getFullName().trim());
        user.setPhone(form.getPhone());
        user.setPreferredLanguage("te".equals(form.getPreferredLanguage()) ? "te" : "en");
        if (user.getRole() == Role.BUYER) {
            user.setBusinessName(form.getBusinessName().trim());
            applyMarket(user, marketService.get(form.getMarketId()));
        } else {
            applyDistrict(user, form.getDistrict());
        }
        return userRepository.save(user);
    }

    @Transactional
    public void toggleEnabled(Long id) {
        userRepository.findById(id).ifPresent(u -> {
            if (u.getRole() != Role.ADMIN) {
                u.setEnabled(!u.isEnabled());
                userRepository.save(u);
            }
        });
    }

    private void applyMarket(User user, Market market) {
        user.setMarket(market);
        user.setDistrict(market.getDistrict());
        user.setLatitude(market.getLatitude());
        user.setLongitude(market.getLongitude());
    }

    private void applyDistrict(User user, String district) {
        user.setDistrict(district);
        locationService.coordinates(district).ifPresent(c -> {
            user.setLatitude(c[0]);
            user.setLongitude(c[1]);
        });
    }
}
