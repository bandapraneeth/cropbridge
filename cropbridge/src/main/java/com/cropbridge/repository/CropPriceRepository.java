package com.cropbridge.repository;

import com.cropbridge.entity.Crop;
import com.cropbridge.entity.CropPrice;
import com.cropbridge.entity.Market;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface CropPriceRepository extends JpaRepository<CropPrice, Long> {

    Optional<CropPrice> findByMarketAndCropAndPriceDate(Market market, Crop crop, LocalDate priceDate);

    /** Most recent price of one crop in every active market. */
    @Query("select p from CropPrice p join fetch p.market m join fetch p.crop c "
            + "where c.id = :cropId and m.active = true "
            + "and p.priceDate = (select max(p2.priceDate) from CropPrice p2 "
            + "where p2.crop = p.crop and p2.market = p.market)")
    List<CropPrice> findLatestByCrop(@Param("cropId") Long cropId);

    /** Most recent price of every active crop in every active market. */
    @Query("select p from CropPrice p join fetch p.market m join fetch p.crop c "
            + "where c.active = true and m.active = true "
            + "and p.priceDate = (select max(p2.priceDate) from CropPrice p2 "
            + "where p2.crop = p.crop and p2.market = p.market) "
            + "order by c.name asc, p.pricePerQuintal desc")
    List<CropPrice> findAllLatest();

    /** Most recent price of every active crop in one market. */
    @Query("select p from CropPrice p join fetch p.market m join fetch p.crop c "
            + "where m.id = :marketId and c.active = true "
            + "and p.priceDate = (select max(p2.priceDate) from CropPrice p2 "
            + "where p2.crop = p.crop and p2.market = p.market) "
            + "order by c.name asc")
    List<CropPrice> findLatestByMarket(@Param("marketId") Long marketId);

    @Query("select p from CropPrice p where p.crop.id = :cropId and p.market.id = :marketId "
            + "and p.priceDate >= :from order by p.priceDate asc")
    List<CropPrice> findHistory(@Param("cropId") Long cropId,
                                @Param("marketId") Long marketId,
                                @Param("from") LocalDate from);

    @Query("select p from CropPrice p join fetch p.market m join fetch p.crop c "
            + "where c.id = :cropId and m.active = true and p.priceDate >= :from "
            + "order by p.priceDate asc")
    List<CropPrice> findByCropSince(@Param("cropId") Long cropId, @Param("from") LocalDate from);

    List<CropPrice> findTop30ByOrderByPriceDateDescIdDesc();
}
