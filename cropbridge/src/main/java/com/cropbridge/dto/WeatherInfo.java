package com.cropbridge.dto;

public class WeatherInfo {

    private final double temperature;
    private final int rainChance;
    private final String descriptionKey;

    public WeatherInfo(double temperature, int rainChance, String descriptionKey) {
        this.temperature = temperature;
        this.rainChance = rainChance;
        this.descriptionKey = descriptionKey;
    }

    public double getTemperature() { return temperature; }
    public int getRainChance() { return rainChance; }
    public String getDescriptionKey() { return descriptionKey; }
    public boolean isRainLikely() { return rainChance >= 50; }
}
