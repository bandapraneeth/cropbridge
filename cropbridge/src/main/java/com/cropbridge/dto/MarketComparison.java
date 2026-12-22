package com.cropbridge.dto;

import com.cropbridge.entity.DemandLevel;
import com.cropbridge.entity.Market;

import java.math.BigDecimal;
import java.time.LocalDate;

/** One row of the net-profit comparison: a single market priced for a given crop, quantity and origin. */
public class MarketComparison {

    private Market market;
    private BigDecimal pricePerQuintal;
    private LocalDate priceDate;
    private DemandLevel demand;
    private String trend = "STABLE";
    private double trendPercent;
    private double distanceKm;
    private int trips;
    private BigDecimal grossRevenue;
    private BigDecimal transportCost;
    private BigDecimal marketFee;
    private BigDecimal loadingCost;
    private BigDecimal netProfit;
    private BigDecimal netPerQuintal;
    private BigDecimal behindBest = BigDecimal.ZERO;
    private double score;
    private int rank;
    private boolean recommended;
    private boolean highestPrice;
    private double barTransportPct;
    private double barFeesPct;

    public BigDecimal getTotalDeductions() {
        return transportCost.add(marketFee).add(loadingCost);
    }

    public BigDecimal getOtherCharges() {
        return marketFee.add(loadingCost);
    }

    public Market getMarket() { return market; }
    public void setMarket(Market market) { this.market = market; }
    public BigDecimal getPricePerQuintal() { return pricePerQuintal; }
    public void setPricePerQuintal(BigDecimal pricePerQuintal) { this.pricePerQuintal = pricePerQuintal; }
    public LocalDate getPriceDate() { return priceDate; }
    public void setPriceDate(LocalDate priceDate) { this.priceDate = priceDate; }
    public DemandLevel getDemand() { return demand; }
    public void setDemand(DemandLevel demand) { this.demand = demand; }
    public String getTrend() { return trend; }
    public void setTrend(String trend) { this.trend = trend; }
    public double getTrendPercent() { return trendPercent; }
    public void setTrendPercent(double trendPercent) { this.trendPercent = trendPercent; }
    public double getDistanceKm() { return distanceKm; }
    public void setDistanceKm(double distanceKm) { this.distanceKm = distanceKm; }
    public int getTrips() { return trips; }
    public void setTrips(int trips) { this.trips = trips; }
    public BigDecimal getGrossRevenue() { return grossRevenue; }
    public void setGrossRevenue(BigDecimal grossRevenue) { this.grossRevenue = grossRevenue; }
    public BigDecimal getTransportCost() { return transportCost; }
    public void setTransportCost(BigDecimal transportCost) { this.transportCost = transportCost; }
    public BigDecimal getMarketFee() { return marketFee; }
    public void setMarketFee(BigDecimal marketFee) { this.marketFee = marketFee; }
    public BigDecimal getLoadingCost() { return loadingCost; }
    public void setLoadingCost(BigDecimal loadingCost) { this.loadingCost = loadingCost; }
    public BigDecimal getNetProfit() { return netProfit; }
    public void setNetProfit(BigDecimal netProfit) { this.netProfit = netProfit; }
    public BigDecimal getNetPerQuintal() { return netPerQuintal; }
    public void setNetPerQuintal(BigDecimal netPerQuintal) { this.netPerQuintal = netPerQuintal; }
    public BigDecimal getBehindBest() { return behindBest; }
    public void setBehindBest(BigDecimal behindBest) { this.behindBest = behindBest; }
    public double getScore() { return score; }
    public void setScore(double score) { this.score = score; }
    public int getRank() { return rank; }
    public void setRank(int rank) { this.rank = rank; }
    public boolean isRecommended() { return recommended; }
    public void setRecommended(boolean recommended) { this.recommended = recommended; }
    public boolean isHighestPrice() { return highestPrice; }
    public void setHighestPrice(boolean highestPrice) { this.highestPrice = highestPrice; }
    public double getBarTransportPct() { return barTransportPct; }
    public void setBarTransportPct(double barTransportPct) { this.barTransportPct = barTransportPct; }
    public double getBarFeesPct() { return barFeesPct; }
    public void setBarFeesPct(double barFeesPct) { this.barFeesPct = barFeesPct; }
}
