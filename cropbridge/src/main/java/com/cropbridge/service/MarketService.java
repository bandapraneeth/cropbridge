package com.cropbridge.service;

import com.cropbridge.dto.VenueSummary;
import com.cropbridge.entity.Market;
import com.cropbridge.repository.MarketRepository;
import com.cropbridge.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class MarketService {

    private final MarketRepository marketRepository;
    private final UserRepository userRepository;
    private final LocationService locationService;

    public MarketService(MarketRepository marketRepository, UserRepository userRepository,
                         LocationService locationService) {
        this.marketRepository = marketRepository;
        this.userRepository = userRepository;
        this.locationService = locationService;
    }

    /** Every active market with its distance from the given point (if known) and its number of buyers. */
    public List<VenueSummary> venues(Double fromLat, Double fromLon) {
        Map<Long, Long> buyers = new HashMap<>();
        for (Object[] row : userRepository.countBuyersPerMarket()) {
            buyers.put((Long) row[0], ((Number) row[1]).longValue());
        }
        List<VenueSummary> result = new ArrayList<>();
        for (Market m : findActive()) {
            Double distance = (fromLat == null || fromLon == null) ? null
                    : locationService.roadDistanceKm(fromLat, fromLon, m.getLatitude(), m.getLongitude());
            result.add(new VenueSummary(m, distance, buyers.getOrDefault(m.getId(), 0L)));
        }
        result.sort((a, b) -> {
            if (a.getDistanceKm() == null || b.getDistanceKm() == null) {
                return a.getMarket().getName().compareTo(b.getMarket().getName());
            }
            return Double.compare(a.getDistanceKm(), b.getDistanceKm());
        });
        return result;
    }

    public List<Market> findActive() { return marketRepository.findByActiveTrueOrderByNameAsc(); }

    public List<Market> findAll() { return marketRepository.findAllByOrderByNameAsc(); }

    public long countActive() { return marketRepository.countByActiveTrue(); }

    public Market get(Long id) {
        return marketRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Market not found"));
    }

    @Transactional
    public Market save(Market market) {
        return marketRepository.save(market);
    }

    @Transactional
    public void toggle(Long id) {
        Market market = get(id);
        market.setActive(!market.isActive());
        marketRepository.save(market);
    }
}
