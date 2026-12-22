package com.cropbridge.service;

import com.cropbridge.dto.WeatherInfo;
import com.fasterxml.jackson.databind.JsonNode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.Duration;
import java.util.Optional;

/** Current weather from the free Open-Meteo API (no key needed). Failures never break a page. */
@Service
public class WeatherService {

    private static final Logger log = LoggerFactory.getLogger(WeatherService.class);

    private final RestTemplate restTemplate;

    public WeatherService(RestTemplateBuilder builder) {
        this.restTemplate = builder
                .setConnectTimeout(Duration.ofSeconds(3))
                .setReadTimeout(Duration.ofSeconds(3))
                .build();
    }

    public Optional<WeatherInfo> forecast(Double latitude, Double longitude) {
        if (latitude == null || longitude == null) {
            return Optional.empty();
        }
        String url = "https://api.open-meteo.com/v1/forecast?latitude=" + latitude + "&longitude=" + longitude
                + "&current=temperature_2m,weather_code&daily=precipitation_probability_max"
                + "&timezone=auto&forecast_days=1";
        try {
            JsonNode root = restTemplate.getForObject(url, JsonNode.class);
            if (root == null) {
                return Optional.empty();
            }
            JsonNode current = root.path("current");
            JsonNode rain = root.path("daily").path("precipitation_probability_max");
            int rainChance = rain.isArray() && rain.size() > 0 ? rain.get(0).asInt() : 0;
            return Optional.of(new WeatherInfo(
                    current.path("temperature_2m").asDouble(),
                    rainChance,
                    descriptionKey(current.path("weather_code").asInt())));
        } catch (Exception ex) {
            log.warn("Weather lookup failed: {}", ex.getMessage());
            return Optional.empty();
        }
    }

    private String descriptionKey(int code) {
        if (code == 0) return "weather.clear";
        if (code <= 3) return "weather.cloudy";
        if (code == 45 || code == 48) return "weather.fog";
        if (code >= 51 && code <= 57) return "weather.drizzle";
        if ((code >= 61 && code <= 67) || (code >= 80 && code <= 82)) return "weather.rain";
        if (code >= 95) return "weather.thunder";
        return "weather.other";
    }
}
