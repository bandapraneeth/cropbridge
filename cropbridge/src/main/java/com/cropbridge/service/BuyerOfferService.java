package com.cropbridge.service;

import com.cropbridge.entity.BuyerOffer;
import com.cropbridge.entity.Crop;
import com.cropbridge.entity.User;
import com.cropbridge.exception.BusinessException;
import com.cropbridge.repository.BuyerOfferRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class BuyerOfferService {

    private final BuyerOfferRepository offerRepository;
    private final CropService cropService;

    public BuyerOfferService(BuyerOfferRepository offerRepository, CropService cropService) {
        this.offerRepository = offerRepository;
        this.cropService = cropService;
    }

    public List<BuyerOffer> forBuyer(User buyer) { return offerRepository.findForBuyer(buyer); }

    public long activeCount(User buyer) { return offerRepository.countByBuyerAndActiveTrue(buyer); }

    public List<BuyerOffer> activeForMarket(Long marketId) { return offerRepository.findActiveForMarket(marketId); }

    /** Adds an offer, or updates the buyer's existing offer for the same crop. */
    @Transactional
    public BuyerOffer save(User buyer, Long cropId, BigDecimal price, Double maxQuantity) {
        if (price == null || price.signum() <= 0 || price.compareTo(new BigDecimal("1000000")) > 0) {
            throw new BusinessException("offer.error.price");
        }
        if (maxQuantity != null && (maxQuantity < 0.5 || maxQuantity > 100000)) {
            throw new BusinessException("offer.error.max");
        }
        Crop crop = cropService.get(cropId);
        BuyerOffer offer = offerRepository.findByBuyerAndCrop(buyer, crop).orElseGet(BuyerOffer::new);
        offer.setBuyer(buyer);
        offer.setCrop(crop);
        offer.setPricePerQuintal(price);
        offer.setMaxQuantityQuintals(maxQuantity);
        offer.setActive(true);
        offer.setUpdatedAt(LocalDateTime.now());
        return offerRepository.save(offer);
    }

    @Transactional
    public void toggle(User buyer, Long offerId) {
        BuyerOffer offer = owned(buyer, offerId);
        offer.setActive(!offer.isActive());
        offer.setUpdatedAt(LocalDateTime.now());
        offerRepository.save(offer);
    }

    @Transactional
    public void delete(User buyer, Long offerId) {
        offerRepository.delete(owned(buyer, offerId));
    }

    private BuyerOffer owned(User buyer, Long offerId) {
        return offerRepository.findById(offerId)
                .filter(o -> o.getBuyer().getId().equals(buyer.getId()))
                .orElseThrow(() -> new BusinessException("offer.error.notfound"));
    }
}
