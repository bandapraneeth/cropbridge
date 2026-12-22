package com.cropbridge.dto;

import com.cropbridge.entity.Crop;
import com.cropbridge.entity.VehicleType;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class ComparisonResult {

    private Crop crop;
    private double quantity;
    private VehicleType vehicle;
    private double originLatitude;
    private double originLongitude;
    private List<MarketComparison> comparisons = new ArrayList<>();
    private MarketComparison best;
    private MarketComparison highestPriceMarket;
    /** How much more the recommended market leaves in hand than the highest-price market. */
    private BigDecimal advantageOverHighestPrice = BigDecimal.ZERO;

    public boolean isEmpty() { return comparisons.isEmpty(); }

    public boolean isHighestPriceNotBest() {
        return best != null && highestPriceMarket != null
                && !best.getMarket().getId().equals(highestPriceMarket.getMarket().getId());
    }

    public Crop getCrop() { return crop; }
    public void setCrop(Crop crop) { this.crop = crop; }
    public double getQuantity() { return quantity; }
    public void setQuantity(double quantity) { this.quantity = quantity; }
    public VehicleType getVehicle() { return vehicle; }
    public void setVehicle(VehicleType vehicle) { this.vehicle = vehicle; }
    public double getOriginLatitude() { return originLatitude; }
    public void setOriginLatitude(double originLatitude) { this.originLatitude = originLatitude; }
    public double getOriginLongitude() { return originLongitude; }
    public void setOriginLongitude(double originLongitude) { this.originLongitude = originLongitude; }
    public List<MarketComparison> getComparisons() { return comparisons; }
    public void setComparisons(List<MarketComparison> comparisons) { this.comparisons = comparisons; }
    public MarketComparison getBest() { return best; }
    public void setBest(MarketComparison best) { this.best = best; }
    public MarketComparison getHighestPriceMarket() { return highestPriceMarket; }
    public void setHighestPriceMarket(MarketComparison highestPriceMarket) { this.highestPriceMarket = highestPriceMarket; }
    public BigDecimal getAdvantageOverHighestPrice() { return advantageOverHighestPrice; }
    public void setAdvantageOverHighestPrice(BigDecimal advantageOverHighestPrice) { this.advantageOverHighestPrice = advantageOverHighestPrice; }
}
