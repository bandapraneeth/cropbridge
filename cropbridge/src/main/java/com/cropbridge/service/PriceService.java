package com.cropbridge.service;

import com.cropbridge.dto.PriceForm;
import com.cropbridge.entity.Crop;
import com.cropbridge.entity.CropPrice;
import com.cropbridge.entity.DemandLevel;
import com.cropbridge.entity.Market;
import com.cropbridge.repository.CropPriceRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class PriceService {

    private final CropPriceRepository priceRepository;
    private final MarketService marketService;
    private final CropService cropService;
    private final NotificationService notificationService;

    public PriceService(CropPriceRepository priceRepository, MarketService marketService,
                        CropService cropService, NotificationService notificationService) {
        this.priceRepository = priceRepository;
        this.marketService = marketService;
        this.cropService = cropService;
        this.notificationService = notificationService;
    }

    @Transactional(readOnly = true)
    public List<CropPrice> latestAll() { return priceRepository.findAllLatest(); }

    @Transactional(readOnly = true)
    public List<CropPrice> latestForCrop(Long cropId) {
        List<CropPrice> list = new ArrayList<>(priceRepository.findLatestByCrop(cropId));
        list.sort((a, b) -> b.getPricePerQuintal().compareTo(a.getPricePerQuintal()));
        return list;
    }

    @Transactional(readOnly = true)
    public List<CropPrice> latestForMarket(Long marketId) { return priceRepository.findLatestByMarket(marketId); }

    @Transactional(readOnly = true)
    public List<CropPrice> recentEntries() { return priceRepository.findTop30ByOrderByPriceDateDescIdDesc(); }

    /** Adds today's price or updates an existing entry for the same market, crop and date. */
    @Transactional
    public CropPrice savePrice(PriceForm form) {
        Market market = marketService.get(form.getMarketId());
        Crop crop = cropService.get(form.getCropId());
        LocalDate date = form.getPriceDate();

        CropPrice price = priceRepository.findByMarketAndCropAndPriceDate(market, crop, date)
                .orElseGet(CropPrice::new);
        price.setMarket(market);
        price.setCrop(crop);
        price.setPriceDate(date);
        price.setPricePerQuintal(form.getPricePerQuintal());
        price.setDemandLevel(form.getDemandLevel());

        BigDecimal previous = priceRepository.findHistory(crop.getId(), market.getId(), date.minusDays(30))
                .stream()
                .filter(h -> h.getPriceDate().isBefore(date))
                .reduce((first, second) -> second)
                .map(CropPrice::getPricePerQuintal)
                .orElse(null);

        CropPrice saved = priceRepository.save(price);

        if (previous != null && previous.signum() > 0) {
            double change = form.getPricePerQuintal().subtract(previous).doubleValue()
                    / previous.doubleValue() * 100.0;
            if (Math.abs(change) >= 5.0) {
                String direction = change > 0 ? "rose" : "fell";
                notificationService.broadcast(
                        crop.getName() + " price " + direction + " at " + market.getName(),
                        String.format("%s moved from Rs %s to Rs %s per quintal (%+.1f%%).",
                                crop.getName(), previous.stripTrailingZeros().toPlainString(),
                                form.getPricePerQuintal().stripTrailingZeros().toPlainString(), change),
                        "PRICE");
            }
        }
        return saved;
    }

    @Transactional
    public void updateDemand(Long priceId, DemandLevel level) {
        CropPrice price = priceRepository.findById(priceId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Price entry not found"));
        price.setDemandLevel(level);
        priceRepository.save(price);
    }

    /** Chart.js-ready price history for the markets that currently pay the most for a crop. */
    @Transactional(readOnly = true)
    public Map<String, Object> trendData(Long cropId, int days) {
        LocalDate to = LocalDate.now();
        LocalDate from = to.minusDays(Math.max(days, 2) - 1L);

        List<String> labels = new ArrayList<>();
        for (LocalDate d = from; !d.isAfter(to); d = d.plusDays(1)) {
            labels.add(d.toString());
        }

        Map<String, Map<LocalDate, BigDecimal>> byMarket = new LinkedHashMap<>();
        Map<String, BigDecimal> lastPrice = new LinkedHashMap<>();
        for (CropPrice p : priceRepository.findByCropSince(cropId, from)) {
            String name = p.getMarket().getName();
            byMarket.computeIfAbsent(name, k -> new LinkedHashMap<>()).put(p.getPriceDate(), p.getPricePerQuintal());
            lastPrice.put(name, p.getPricePerQuintal());
        }

        List<String> topMarkets = new ArrayList<>(lastPrice.keySet());
        topMarkets.sort((a, b) -> lastPrice.get(b).compareTo(lastPrice.get(a)));
        if (topMarkets.size() > 6) {
            topMarkets = topMarkets.subList(0, 6);
        }

        List<Map<String, Object>> datasets = new ArrayList<>();
        for (String marketName : topMarkets) {
            Map<LocalDate, BigDecimal> series = byMarket.get(marketName);
            List<BigDecimal> data = new ArrayList<>();
            for (String label : labels) {
                data.add(series.get(LocalDate.parse(label)));
            }
            Map<String, Object> dataset = new LinkedHashMap<>();
            dataset.put("label", marketName);
            dataset.put("data", data);
            datasets.add(dataset);
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("labels", labels);
        result.put("datasets", datasets);
        return result;
    }
}
