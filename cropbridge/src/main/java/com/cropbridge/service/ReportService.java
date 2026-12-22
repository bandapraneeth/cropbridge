package com.cropbridge.service;

import com.cropbridge.entity.Role;
import com.cropbridge.entity.SaleStatus;
import com.cropbridge.repository.SaleRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Numbers for the admin "Reports & Analytics" dashboard. */
@Service
public class ReportService {

    private final SaleRepository saleRepository;
    private final UserService userService;
    private final MarketService marketService;
    private final CropService cropService;
    private final FeedbackService feedbackService;

    public ReportService(SaleRepository saleRepository, UserService userService,
                         MarketService marketService, CropService cropService,
                         FeedbackService feedbackService) {
        this.saleRepository = saleRepository;
        this.userService = userService;
        this.marketService = marketService;
        this.cropService = cropService;
        this.feedbackService = feedbackService;
    }

    @Transactional(readOnly = true)
    public Map<String, Object> adminSummary() {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("sellerCount", userService.countByRole(Role.SELLER));
        m.put("buyerCount", userService.countByRole(Role.BUYER));
        m.put("marketCount", marketService.countActive());
        m.put("cropCount", cropService.count());
        m.put("recordCount", saleRepository.countByStatus(SaleStatus.ACCEPTED));
        m.put("pendingCount", saleRepository.countByStatus(SaleStatus.PENDING));
        BigDecimal total = saleRepository.sumNetProfitCompleted();
        m.put("totalNetProfit", total == null ? BigDecimal.ZERO : total);
        m.put("pendingFeedback", feedbackService.pendingCount());
        m.put("recentRecords", saleRepository.findTop10ByOrderByCreatedAtDesc());

        addSeries(m, "crop", saleRepository.statsByCrop());
        addSeries(m, "market", saleRepository.statsByMarket());
        return m;
    }

    private void addSeries(Map<String, Object> target, String prefix, List<Object[]> rows) {
        List<String> labels = new ArrayList<>();
        List<Long> counts = new ArrayList<>();
        List<Double> profits = new ArrayList<>();
        for (Object[] row : rows) {
            labels.add(String.valueOf(row[0]));
            counts.add(((Number) row[1]).longValue());
            profits.add(row[2] == null ? 0.0 : ((Number) row[2]).doubleValue());
        }
        target.put(prefix + "Labels", labels);
        target.put(prefix + "Counts", counts);
        target.put(prefix + "Profits", profits);
    }
}
