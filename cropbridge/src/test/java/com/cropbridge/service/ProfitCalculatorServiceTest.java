package com.cropbridge.service;

import com.cropbridge.entity.VehicleType;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ProfitCalculatorServiceTest {

    private final ProfitCalculatorService calculator = new ProfitCalculatorService(8, 300);

    @Test
    void netProfitSubtractsTransportFeeAndLoading() {
        // 10 q @ Rs 2000 = 20000; pickup 50 km => 50*2*16 = 1600 (1 trip); fee 1% = 200; loading 8*10 = 80
        ProfitCalculatorService.Breakdown b =
                calculator.calculate(new BigDecimal("2000"), 10, 50, VehicleType.PICKUP, 1.0);

        assertEquals(0, new BigDecimal("20000.00").compareTo(b.getGross()));
        assertEquals(0, new BigDecimal("1600.00").compareTo(b.getTransport()));
        assertEquals(0, new BigDecimal("200.00").compareTo(b.getMarketFee()));
        assertEquals(0, new BigDecimal("80.00").compareTo(b.getLoading()));
        assertEquals(0, new BigDecimal("18120.00").compareTo(b.getNet()));
        assertEquals(1, b.getTrips());
    }

    @Test
    void largeLoadsNeedMultipleTrips() {
        // 60 q in a 25 q pickup => 3 trips
        ProfitCalculatorService.Breakdown b =
                calculator.calculate(new BigDecimal("2000"), 60, 20, VehicleType.PICKUP, 1.0);
        assertEquals(3, b.getTrips());
        // 20 km round trip = 640 per trip, 3 trips = 1920
        assertEquals(0, new BigDecimal("1920.00").compareTo(b.getTransport()));
    }

    @Test
    void shortDistancesPayTheMinimumTripCharge() {
        ProfitCalculatorService.Breakdown b =
                calculator.calculate(new BigDecimal("2000"), 5, 2, VehicleType.PICKUP, 0.0);
        assertEquals(0, new BigDecimal("300.00").compareTo(b.getTransport()));
        assertTrue(b.getNet().compareTo(b.getGross()) < 0);
    }
}
