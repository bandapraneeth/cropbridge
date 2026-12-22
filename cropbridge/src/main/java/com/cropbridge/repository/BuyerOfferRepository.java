package com.cropbridge.repository;

import com.cropbridge.entity.BuyerOffer;
import com.cropbridge.entity.Crop;
import com.cropbridge.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface BuyerOfferRepository extends JpaRepository<BuyerOffer, Long> {

    Optional<BuyerOffer> findByBuyerAndCrop(User buyer, Crop crop);

    @Query("select o from BuyerOffer o join fetch o.crop c where o.buyer = :buyer order by c.name")
    List<BuyerOffer> findForBuyer(@Param("buyer") User buyer);

    long countByBuyerAndActiveTrue(User buyer);

    @Query("select o from BuyerOffer o join fetch o.buyer b join fetch o.crop c "
            + "where b.market.id = :marketId and c.id = :cropId and o.active = true and b.enabled = true "
            + "order by o.pricePerQuintal desc")
    List<BuyerOffer> findActiveForMarketAndCrop(@Param("marketId") Long marketId, @Param("cropId") Long cropId);

    @Query("select o from BuyerOffer o join fetch o.buyer b join fetch o.crop c "
            + "where b.market.id = :marketId and o.active = true and b.enabled = true "
            + "order by c.name, o.pricePerQuintal desc")
    List<BuyerOffer> findActiveForMarket(@Param("marketId") Long marketId);
}
