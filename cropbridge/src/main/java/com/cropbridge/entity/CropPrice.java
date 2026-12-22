package com.cropbridge.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "crop_prices",
        uniqueConstraints = @UniqueConstraint(columnNames = {"market_id", "crop_id", "price_date"}),
        indexes = @Index(name = "idx_price_crop_date", columnList = "crop_id, price_date"))
public class CropPrice {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "market_id")
    private Market market;

    @ManyToOne(optional = false)
    @JoinColumn(name = "crop_id")
    private Crop crop;

    @Column(name = "price_per_quintal", nullable = false, precision = 12, scale = 2)
    private BigDecimal pricePerQuintal;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "demand_level", nullable = false, length = 10)
    private DemandLevel demandLevel = DemandLevel.MEDIUM;

    @Column(name = "price_date", nullable = false)
    private LocalDate priceDate;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Market getMarket() { return market; }
    public void setMarket(Market market) { this.market = market; }
    public Crop getCrop() { return crop; }
    public void setCrop(Crop crop) { this.crop = crop; }
    public BigDecimal getPricePerQuintal() { return pricePerQuintal; }
    public void setPricePerQuintal(BigDecimal pricePerQuintal) { this.pricePerQuintal = pricePerQuintal; }
    public DemandLevel getDemandLevel() { return demandLevel; }
    public void setDemandLevel(DemandLevel demandLevel) { this.demandLevel = demandLevel; }
    public LocalDate getPriceDate() { return priceDate; }
    public void setPriceDate(LocalDate priceDate) { this.priceDate = priceDate; }
}
