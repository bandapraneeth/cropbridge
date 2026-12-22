package com.cropbridge.service;

import com.cropbridge.dto.ComparisonResult;
import com.cropbridge.dto.MarketComparison;
import com.cropbridge.entity.Crop;
import com.cropbridge.entity.CropPrice;
import com.cropbridge.entity.Market;
import com.cropbridge.entity.VehicleType;
import com.cropbridge.repository.CropPriceRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Recommendation engine: prices every nearby market after costs and picks the best one. */
@Service
public class ComparisonService {

    private final CropPriceRepository priceRepository;
    private final ProfitCalculatorService calculator;
    private final LocationService locationService;

    public ComparisonService(CropPriceRepository priceRepository,
                             ProfitCalculatorService calculator,
                             LocationService locationService) {
        this.priceRepository = priceRepository;
        this.calculator = calculator;
        this.locationService = locationService;
    }

    @Transactional(readOnly = true)
    public ComparisonResult compare(Crop crop, double quantity, VehicleType vehicle,
                                    double originLat, double originLon, double maxDistanceKm) {
        ComparisonResult result = new ComparisonResult();
        result.setCrop(crop);
        result.setQuantity(quantity);
        result.setVehicle(vehicle);
        result.setOriginLatitude(originLat);
        result.setOriginLongitude(originLon);

        List<MarketComparison> rows = new ArrayList<>();
        for (CropPrice price : priceRepository.findLatestByCrop(crop.getId())) {
            Market market = price.getMarket();
            double distance = locationService.roadDistanceKm(originLat, originLon,
                    market.getLatitude(), market.getLongitude());
            if (distance > maxDistanceKm) {
                continue;
            }
            ProfitCalculatorService.Breakdown b = calculator.calculate(
                    price.getPricePerQuintal(), quantity, distance, vehicle, market.getMarketFeePercent());

            MarketComparison row = new MarketComparison();
            row.setMarket(market);
            row.setPricePerQuintal(price.getPricePerQuintal());
            row.setPriceDate(price.getPriceDate());
            row.setDemand(price.getDemandLevel());
            row.setDistanceKm(distance);
            row.setTrips(b.getTrips());
            row.setGrossRevenue(b.getGross());
            row.setTransportCost(b.getTransport());
            row.setMarketFee(b.getMarketFee());
            row.setLoadingCost(b.getLoading());
            row.setNetProfit(b.getNet());
            row.setNetPerQuintal(b.getNet().divide(BigDecimal.valueOf(quantity), 2, RoundingMode.HALF_UP));
            row.setScore(b.getNet().doubleValue() * (1 + price.getDemandLevel().getScoreFactor()));
            applyTrend(row, crop, market, price);
            rows.add(row);
        }

        if (rows.isEmpty()) {
            return result;
        }

        rows.sort((a, b) -> b.getNetProfit().compareTo(a.getNetProfit()));
        for (int i = 0; i < rows.size(); i++) {
            rows.get(i).setRank(i + 1);
        }

        MarketComparison best = rows.stream()
                .max(Comparator.comparingDouble(MarketComparison::getScore)).orElse(rows.get(0));
        MarketComparison highest = rows.stream()
                .max(Comparator.comparing(MarketComparison::getPricePerQuintal)).orElse(rows.get(0));
        best.setRecommended(true);
        highest.setHighestPrice(true);

        BigDecimal maxDeduction = rows.stream().map(MarketComparison::getTotalDeductions)
                .max(Comparator.naturalOrder()).orElse(BigDecimal.ZERO);
        for (MarketComparison row : rows) {
            BigDecimal behind = best.getNetProfit().subtract(row.getNetProfit());
            row.setBehindBest(behind.signum() > 0 ? behind : BigDecimal.ZERO);
            if (maxDeduction.signum() > 0) {
                row.setBarTransportPct(pct(row.getTransportCost(), maxDeduction));
                row.setBarFeesPct(pct(row.getOtherCharges(), maxDeduction));
            }
        }

        result.setComparisons(rows);
        result.setBest(best);
        result.setHighestPriceMarket(highest);
        if (!best.getMarket().getId().equals(highest.getMarket().getId())) {
            result.setAdvantageOverHighestPrice(best.getNetProfit().subtract(highest.getNetProfit()));
        }
        return result;
    }

    private void applyTrend(MarketComparison row, Crop crop, Market market, CropPrice current) {
        List<CropPrice> history = priceRepository.findHistory(
                crop.getId(), market.getId(), current.getPriceDate().minusDays(7));
        double sum = 0;
        int count = 0;
        for (CropPrice h : history) {
            if (h.getPriceDate().isBefore(current.getPriceDate())) {
                sum += h.getPricePerQuintal().doubleValue();
                count++;
            }
        }
        if (count == 0) {
            return;
        }
        double average = sum / count;
        double change = (current.getPricePerQuintal().doubleValue() - average) / average * 100.0;
        row.setTrendPercent(Math.round(change * 10.0) / 10.0);
        row.setTrend(change >= 2 ? "RISING" : change <= -2 ? "FALLING" : "STABLE");
    }

    private double pct(BigDecimal part, BigDecimal whole) {
        return Math.round(part.doubleValue() / whole.doubleValue() * 1000.0) / 10.0;
    }
}
