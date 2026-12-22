package com.cropbridge.service;

import com.cropbridge.entity.VehicleType;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Net profit = sale value - transport - market fee - loading/unloading.
 * Transport is charged for the round trip, per vehicle load, with a minimum charge per trip.
 */
@Service
public class ProfitCalculatorService {

    private final double loadingChargePerQuintal;
    private final double minTripCharge;

    public ProfitCalculatorService(
            @Value("${cropbridge.loading-charge-per-quintal:8}") double loadingChargePerQuintal,
            @Value("${cropbridge.min-trip-charge:300}") double minTripCharge) {
        this.loadingChargePerQuintal = loadingChargePerQuintal;
        this.minTripCharge = minTripCharge;
    }

    public Breakdown calculate(BigDecimal pricePerQuintal, double quantityQuintals, double distanceKm,
                               VehicleType vehicle, double marketFeePercent) {
        BigDecimal qty = BigDecimal.valueOf(quantityQuintals);
        BigDecimal gross = pricePerQuintal.multiply(qty).setScale(2, RoundingMode.HALF_UP);

        int trips = (int) Math.ceil(quantityQuintals / vehicle.getCapacityQuintals());
        double perTrip = Math.max(minTripCharge, distanceKm * 2 * vehicle.getRatePerKm());
        BigDecimal transport = BigDecimal.valueOf(perTrip * trips).setScale(2, RoundingMode.HALF_UP);

        BigDecimal fee = gross.multiply(BigDecimal.valueOf(marketFeePercent))
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
        BigDecimal loading = BigDecimal.valueOf(loadingChargePerQuintal).multiply(qty)
                .setScale(2, RoundingMode.HALF_UP);

        BigDecimal net = gross.subtract(transport).subtract(fee).subtract(loading);
        return new Breakdown(gross, transport, fee, loading, net, trips);
    }

    public static class Breakdown {
        private final BigDecimal gross;
        private final BigDecimal transport;
        private final BigDecimal marketFee;
        private final BigDecimal loading;
        private final BigDecimal net;
        private final int trips;

        public Breakdown(BigDecimal gross, BigDecimal transport, BigDecimal marketFee,
                         BigDecimal loading, BigDecimal net, int trips) {
            this.gross = gross;
            this.transport = transport;
            this.marketFee = marketFee;
            this.loading = loading;
            this.net = net;
            this.trips = trips;
        }

        public BigDecimal getGross() { return gross; }
        public BigDecimal getTransport() { return transport; }
        public BigDecimal getMarketFee() { return marketFee; }
        public BigDecimal getLoading() { return loading; }
        public BigDecimal getNet() { return net; }
        public int getTrips() { return trips; }
    }
}
