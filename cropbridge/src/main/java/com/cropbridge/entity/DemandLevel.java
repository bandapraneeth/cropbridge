package com.cropbridge.entity;

public enum DemandLevel {
    LOW("Low", -0.02),
    MEDIUM("Medium", 0.0),
    HIGH("High", 0.02);

    private final String label;
    private final double scoreFactor;

    DemandLevel(String label, double scoreFactor) {
        this.label = label;
        this.scoreFactor = scoreFactor;
    }

    public String getLabel() { return label; }

    /** Small adjustment used by the recommendation engine so a busy market can win a near-tie. */
    public double getScoreFactor() { return scoreFactor; }
}
