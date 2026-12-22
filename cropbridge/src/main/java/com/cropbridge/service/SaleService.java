package com.cropbridge.service;

import com.cropbridge.dto.BuyerQuote;
import com.cropbridge.entity.*;
import com.cropbridge.exception.BusinessException;
import com.cropbridge.repository.BuyerOfferRepository;
import com.cropbridge.repository.CropPriceRepository;
import com.cropbridge.repository.SaleRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** The seller-to-buyer sale workflow: quote, request, accept / reject / cancel. */
@Service
public class SaleService {

    private final SaleRepository saleRepository;
    private final BuyerOfferRepository offerRepository;
    private final CropPriceRepository priceRepository;
    private final ProfitCalculatorService calculator;
    private final LocationService locationService;
    private final NotificationService notificationService;
    private final FormatHelperBridge fmt = new FormatHelperBridge();

    public SaleService(SaleRepository saleRepository, BuyerOfferRepository offerRepository,
                       CropPriceRepository priceRepository, ProfitCalculatorService calculator,
                       LocationService locationService, NotificationService notificationService) {
        this.saleRepository = saleRepository;
        this.offerRepository = offerRepository;
        this.priceRepository = priceRepository;
        this.calculator = calculator;
        this.locationService = locationService;
        this.notificationService = notificationService;
    }

    // ------------------------------------------------------------- quotes
    /** Every active buyer at the market who buys this crop, with what the seller would keep from each. */
    @Transactional(readOnly = true)
    public List<BuyerQuote> quotes(Market market, Crop crop, double quantity, VehicleType vehicle,
                                   double originLat, double originLon) {
        double distance = locationService.roadDistanceKm(originLat, originLon,
                market.getLatitude(), market.getLongitude());
        BigDecimal mandi = priceRepository.findLatestByCrop(crop.getId()).stream()
                .filter(p -> p.getMarket().getId().equals(market.getId()))
                .map(CropPrice::getPricePerQuintal).findFirst().orElse(null);

        List<BuyerQuote> quotes = new ArrayList<>();
        for (BuyerOffer offer : offerRepository.findActiveForMarketAndCrop(market.getId(), crop.getId())) {
            ProfitCalculatorService.Breakdown b = calculator.calculate(
                    offer.getPricePerQuintal(), quantity, distance, vehicle, market.getMarketFeePercent());
            BuyerQuote q = new BuyerQuote();
            q.setOffer(offer);
            q.setDistanceKm(distance);
            q.setTrips(b.getTrips());
            q.setGrossRevenue(b.getGross());
            q.setTransportCost(b.getTransport());
            q.setOtherCharges(b.getMarketFee().add(b.getLoading()));
            q.setNetProfit(b.getNet());
            q.setNetPerQuintal(b.getNet().divide(BigDecimal.valueOf(quantity), 2, RoundingMode.HALF_UP));
            if (mandi != null) {
                q.setAboveMandi(offer.getPricePerQuintal().subtract(mandi));
            }
            q.setOverLimit(offer.getMaxQuantityQuintals() != null && quantity > offer.getMaxQuantityQuintals());
            quotes.add(q);
        }
        quotes.sort((a, b) -> b.getNetProfit().compareTo(a.getNetProfit()));
        quotes.stream().filter(q -> !q.isOverLimit()).findFirst().ifPresent(q -> q.setBest(true));
        return quotes;
    }

    // -------------------------------------------------------- place a sale
    @Transactional
    public Sale placeSale(User seller, Long offerId, double quantity, VehicleType vehicle,
                          double originLat, double originLon) {
        BuyerOffer offer = offerRepository.findById(offerId)
                .filter(BuyerOffer::isActive)
                .orElseThrow(() -> new BusinessException("sale.error.unavailable"));
        User buyer = offer.getBuyer();
        if (!buyer.isEnabled() || buyer.getMarket() == null) {
            throw new BusinessException("sale.error.unavailable");
        }
        if (quantity < 0.5 || quantity > 5000) {
            throw new BusinessException("compare.error.quantity");
        }
        if (offer.getMaxQuantityQuintals() != null && quantity > offer.getMaxQuantityQuintals()) {
            throw new BusinessException("sale.error.max");
        }

        Market market = buyer.getMarket();
        double distance = locationService.roadDistanceKm(originLat, originLon,
                market.getLatitude(), market.getLongitude());
        ProfitCalculatorService.Breakdown b = calculator.calculate(
                offer.getPricePerQuintal(), quantity, distance, vehicle, market.getMarketFeePercent());

        Sale sale = new Sale();
        sale.setSeller(seller);
        sale.setBuyer(buyer);
        sale.setCrop(offer.getCrop());
        sale.setMarket(market);
        sale.setQuantityQuintals(quantity);
        sale.setPricePerQuintal(offer.getPricePerQuintal());
        sale.setGrossRevenue(b.getGross());
        sale.setTransportCost(b.getTransport());
        sale.setOtherCharges(b.getMarketFee().add(b.getLoading()));
        sale.setNetProfit(b.getNet());
        sale.setDistanceKm(distance);
        sale.setVehicle(vehicle.getLabel());
        sale = saleRepository.save(sale);

        notificationService.notifyUser(buyer, "New sale request",
                String.format("%s wants to sell %s quintals of %s at Rs %s per quintal (total Rs %s). Open Requests to accept or reject.",
                        seller.getFullName(), fmt.num(quantity), offer.getCrop().getName(),
                        fmt.num(offer.getPricePerQuintal().doubleValue()), fmt.num(b.getGross().doubleValue())),
                "INFO");
        return sale;
    }

    // ---------------------------------------------------- buyer responses
    @Transactional
    public Sale accept(User buyer, Long saleId) {
        Sale sale = pendingForBuyer(buyer, saleId);
        Optional<BuyerOffer> offer = offerRepository.findByBuyerAndCrop(buyer, sale.getCrop());
        if (offer.isPresent() && offer.get().getMaxQuantityQuintals() != null) {
            double remaining = offer.get().getMaxQuantityQuintals() - sale.getQuantityQuintals();
            if (remaining < 0) {
                throw new BusinessException("sale.error.max");
            }
            offer.get().setMaxQuantityQuintals(remaining);
            offerRepository.save(offer.get());
        }
        sale.setStatus(SaleStatus.ACCEPTED);
        sale.setRespondedAt(LocalDateTime.now());
        saleRepository.save(sale);
        notificationService.notifyUser(sale.getSeller(), "Sale completed",
                String.format("%s accepted your sale of %s quintals of %s. You keep about Rs %s after costs.",
                        buyer.getDisplayName(), fmt.num(sale.getQuantityQuintals()), sale.getCrop().getName(),
                        fmt.num(sale.getNetProfit().doubleValue())),
                "PRICE");
        return sale;
    }

    @Transactional
    public Sale reject(User buyer, Long saleId) {
        Sale sale = pendingForBuyer(buyer, saleId);
        sale.setStatus(SaleStatus.REJECTED);
        sale.setRespondedAt(LocalDateTime.now());
        saleRepository.save(sale);
        notificationService.notifyUser(sale.getSeller(), "Sale rejected",
                String.format("%s could not take your %s quintals of %s. Try another buyer.",
                        buyer.getDisplayName(), fmt.num(sale.getQuantityQuintals()), sale.getCrop().getName()),
                "ALERT");
        return sale;
    }

    // ------------------------------------------------------ seller cancel
    @Transactional
    public Sale cancel(User seller, Long saleId) {
        Sale sale = saleRepository.findById(saleId)
                .filter(s -> s.getSeller().getId().equals(seller.getId()))
                .orElseThrow(() -> new BusinessException("sale.error.notfound"));
        if (sale.getStatus() != SaleStatus.PENDING) {
            throw new BusinessException("sale.error.state");
        }
        sale.setStatus(SaleStatus.CANCELLED);
        sale.setRespondedAt(LocalDateTime.now());
        saleRepository.save(sale);
        notificationService.notifyUser(sale.getBuyer(), "Sale request cancelled",
                String.format("%s cancelled the request for %s quintals of %s.",
                        seller.getFullName(), fmt.num(sale.getQuantityQuintals()), sale.getCrop().getName()),
                "INFO");
        return sale;
    }

    private Sale pendingForBuyer(User buyer, Long saleId) {
        Sale sale = saleRepository.findById(saleId)
                .filter(s -> s.getBuyer().getId().equals(buyer.getId()))
                .orElseThrow(() -> new BusinessException("sale.error.notfound"));
        if (sale.getStatus() != SaleStatus.PENDING) {
            throw new BusinessException("sale.error.state");
        }
        return sale;
    }

    // ------------------------------------------------------------- lists
    public List<Sale> forSeller(User seller) { return saleRepository.findBySellerOrderByCreatedAtDesc(seller); }
    public List<Sale> recentForSeller(User seller) { return saleRepository.findTop5BySellerOrderByCreatedAtDesc(seller); }
    public List<Sale> forBuyer(User buyer) { return saleRepository.findByBuyerOrderByCreatedAtDesc(buyer); }
    public List<Sale> recentCompletedForBuyer(User buyer) {
        return saleRepository.findTop5ByBuyerAndStatusOrderByCreatedAtDesc(buyer, SaleStatus.ACCEPTED);
    }

    public long countForSeller(User seller, SaleStatus status) { return saleRepository.countBySellerAndStatus(seller, status); }
    public long countForBuyer(User buyer, SaleStatus status) { return saleRepository.countByBuyerAndStatus(buyer, status); }

    public BigDecimal totalProfitForSeller(User seller) {
        BigDecimal sum = saleRepository.sumNetProfitBySeller(seller, SaleStatus.ACCEPTED);
        return sum == null ? BigDecimal.ZERO : sum;
    }

    public BigDecimal totalPurchasesForBuyer(User buyer) {
        BigDecimal sum = saleRepository.sumPurchaseValueByBuyer(buyer, SaleStatus.ACCEPTED);
        return sum == null ? BigDecimal.ZERO : sum;
    }

    public double totalQuantityForBuyer(User buyer) {
        Double sum = saleRepository.sumQuantityByBuyer(buyer, SaleStatus.ACCEPTED);
        return sum == null ? 0 : sum;
    }

    /** Small helper for plain-text notification amounts. */
    private static class FormatHelperBridge {
        String num(double value) {
            java.text.NumberFormat nf = java.text.NumberFormat.getNumberInstance(java.util.Locale.forLanguageTag("en-IN"));
            nf.setMaximumFractionDigits(1);
            return nf.format(value);
        }
    }
}
