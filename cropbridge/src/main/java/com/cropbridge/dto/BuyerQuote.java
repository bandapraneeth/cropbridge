package com.cropbridge.dto;

import com.cropbridge.entity.BuyerOffer;

import java.math.BigDecimal;

/** What a seller would keep by selling a given crop and quantity to one particular buyer. */
public class BuyerQuote {

    private BuyerOffer offer;
    private double distanceKm;
    private int trips;
    private BigDecimal grossRevenue;
    private BigDecimal transportCost;
    private BigDecimal otherCharges;
    private BigDecimal netProfit;
    private BigDecimal netPerQuintal;
    /** Offer minus the mandi price, per quintal. Null when the market has no mandi price for the crop. */
    private BigDecimal aboveMandi;
    private boolean overLimit;
    private boolean best;

    public BuyerOffer getOffer() { return offer; }
    public void setOffer(BuyerOffer offer) { this.offer = offer; }
    public double getDistanceKm() { return distanceKm; }
    public void setDistanceKm(double distanceKm) { this.distanceKm = distanceKm; }
    public int getTrips() { return trips; }
    public void setTrips(int trips) { this.trips = trips; }
    public BigDecimal getGrossRevenue() { return grossRevenue; }
    public void setGrossRevenue(BigDecimal grossRevenue) { this.grossRevenue = grossRevenue; }
    public BigDecimal getTransportCost() { return transportCost; }
    public void setTransportCost(BigDecimal transportCost) { this.transportCost = transportCost; }
    public BigDecimal getOtherCharges() { return otherCharges; }
    public void setOtherCharges(BigDecimal otherCharges) { this.otherCharges = otherCharges; }
    public BigDecimal getNetProfit() { return netProfit; }
    public void setNetProfit(BigDecimal netProfit) { this.netProfit = netProfit; }
    public BigDecimal getNetPerQuintal() { return netPerQuintal; }
    public void setNetPerQuintal(BigDecimal netPerQuintal) { this.netPerQuintal = netPerQuintal; }
    public BigDecimal getAboveMandi() { return aboveMandi; }
    public void setAboveMandi(BigDecimal aboveMandi) { this.aboveMandi = aboveMandi; }
    public boolean isOverLimit() { return overLimit; }
    public void setOverLimit(boolean overLimit) { this.overLimit = overLimit; }
    public boolean isBest() { return best; }
    public void setBest(boolean best) { this.best = best; }
}
