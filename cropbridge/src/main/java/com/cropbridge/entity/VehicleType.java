package com.cropbridge.entity;

public enum VehicleType {
    TRACTOR_TROLLEY("Tractor trolley", 20.0, 50.0),
    PICKUP("Pickup / mini truck", 16.0, 25.0),
    LORRY("Lorry (large truck)", 38.0, 150.0);

    private final String label;
    private final double ratePerKm;
    private final double capacityQuintals;

    VehicleType(String label, double ratePerKm, double capacityQuintals) {
        this.label = label;
        this.ratePerKm = ratePerKm;
        this.capacityQuintals = capacityQuintals;
    }

    public String getLabel() { return label; }
    public double getRatePerKm() { return ratePerKm; }
    public double getCapacityQuintals() { return capacityQuintals; }
}
