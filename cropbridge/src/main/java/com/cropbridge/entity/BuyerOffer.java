package com.cropbridge.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** The price a buyer is currently offering for one crop at their market. */
@Entity
@Table(name = "buyer_offers",
        uniqueConstraints = @UniqueConstraint(columnNames = {"buyer_id", "crop_id"}))
public class BuyerOffer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "buyer_id")
    private User buyer;

    @ManyToOne(optional = false)
    @JoinColumn(name = "crop_id")
    private Crop crop;

    @Column(name = "price_per_quintal", nullable = false, precision = 12, scale = 2)
    private BigDecimal pricePerQuintal;

    /** Quintals the buyer can still take. Null means no limit. */
    private Double maxQuantityQuintals;

    private boolean active = true;

    private LocalDateTime updatedAt = LocalDateTime.now();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public User getBuyer() { return buyer; }
    public void setBuyer(User buyer) { this.buyer = buyer; }
    public Crop getCrop() { return crop; }
    public void setCrop(Crop crop) { this.crop = crop; }
    public BigDecimal getPricePerQuintal() { return pricePerQuintal; }
    public void setPricePerQuintal(BigDecimal pricePerQuintal) { this.pricePerQuintal = pricePerQuintal; }
    public Double getMaxQuantityQuintals() { return maxQuantityQuintals; }
    public void setMaxQuantityQuintals(Double maxQuantityQuintals) { this.maxQuantityQuintals = maxQuantityQuintals; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
