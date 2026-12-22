package com.cropbridge.dto;

import com.cropbridge.entity.Market;

public class VenueSummary {

    private final Market market;
    private final Double distanceKm;
    private final long buyerCount;

    public VenueSummary(Market market, Double distanceKm, long buyerCount) {
        this.market = market;
        this.distanceKm = distanceKm;
        this.buyerCount = buyerCount;
    }

    public Market getMarket() { return market; }
    public Double getDistanceKm() { return distanceKm; }
    public long getBuyerCount() { return buyerCount; }
}
