package com.cropbridge.entity;

public enum SaleStatus {
    PENDING("Waiting for buyer"),
    ACCEPTED("Sale completed"),
    REJECTED("Rejected by buyer"),
    CANCELLED("Cancelled by seller");

    private final String label;

    SaleStatus(String label) { this.label = label; }

    public String getLabel() { return label; }
}
