package com.cropbridge.repository;

import com.cropbridge.entity.Sale;
import com.cropbridge.entity.SaleStatus;
import com.cropbridge.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;

public interface SaleRepository extends JpaRepository<Sale, Long> {

    List<Sale> findBySellerOrderByCreatedAtDesc(User seller);
    List<Sale> findTop5BySellerOrderByCreatedAtDesc(User seller);
    List<Sale> findByBuyerOrderByCreatedAtDesc(User buyer);
    List<Sale> findTop5ByBuyerAndStatusOrderByCreatedAtDesc(User buyer, SaleStatus status);
    List<Sale> findTop10ByOrderByCreatedAtDesc();

    long countBySellerAndStatus(User seller, SaleStatus status);
    long countByBuyerAndStatus(User buyer, SaleStatus status);
    long countByStatus(SaleStatus status);

    /** Null when there are no matching sales. */
    @Query("select sum(s.netProfit) from Sale s where s.seller = :seller and s.status = :status")
    BigDecimal sumNetProfitBySeller(@Param("seller") User seller, @Param("status") SaleStatus status);

    /** What the buyer pays the seller: quantity x agreed price. */
    @Query("select sum(s.grossRevenue) from Sale s where s.buyer = :buyer and s.status = :status")
    BigDecimal sumPurchaseValueByBuyer(@Param("buyer") User buyer, @Param("status") SaleStatus status);

    @Query("select sum(s.quantityQuintals) from Sale s where s.buyer = :buyer and s.status = :status")
    Double sumQuantityByBuyer(@Param("buyer") User buyer, @Param("status") SaleStatus status);

    @Query("select sum(s.netProfit) from Sale s where s.status = com.cropbridge.entity.SaleStatus.ACCEPTED")
    BigDecimal sumNetProfitCompleted();

    @Query("select s.crop.name, count(s), sum(s.netProfit) from Sale s "
            + "where s.status = com.cropbridge.entity.SaleStatus.ACCEPTED "
            + "group by s.crop.name order by count(s) desc")
    List<Object[]> statsByCrop();

    @Query("select s.market.name, count(s), sum(s.netProfit) from Sale s "
            + "where s.status = com.cropbridge.entity.SaleStatus.ACCEPTED "
            + "group by s.market.name order by count(s) desc")
    List<Object[]> statsByMarket();
}
