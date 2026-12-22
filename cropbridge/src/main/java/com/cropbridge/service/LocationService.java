package com.cropbridge.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/**
 * District centre points and distance maths. Distances are straight-line (haversine) multiplied by a
 * road factor. To use real road distances, replace {@link #roadDistanceKm} with a Google Maps
 * Distance Matrix API call.
 */
@Service
public class LocationService {

    private static final Map<String, double[]> DISTRICTS = new LinkedHashMap<>();

    static {
        DISTRICTS.put("Adilabad", new double[]{19.6641, 78.5320});
        DISTRICTS.put("Hyderabad", new double[]{17.3850, 78.4867});
        DISTRICTS.put("Jagtial", new double[]{18.7947, 78.9120});
        DISTRICTS.put("Kamareddy", new double[]{18.3200, 78.3400});
        DISTRICTS.put("Karimnagar", new double[]{18.4386, 79.1288});
        DISTRICTS.put("Khammam", new double[]{17.2473, 80.1514});
        DISTRICTS.put("Mahabubnagar", new double[]{16.7488, 77.9855});
        DISTRICTS.put("Mancherial", new double[]{18.8710, 79.4590});
        DISTRICTS.put("Medak", new double[]{18.0453, 78.2608});
        DISTRICTS.put("Nalgonda", new double[]{17.0575, 79.2684});
        DISTRICTS.put("Nirmal", new double[]{19.0960, 78.3440});
        DISTRICTS.put("Nizamabad", new double[]{18.6725, 78.0941});
        DISTRICTS.put("Peddapalli", new double[]{18.6140, 79.3740});
        DISTRICTS.put("Rajanna Sircilla", new double[]{18.3860, 78.8310});
        DISTRICTS.put("Sangareddy", new double[]{17.6247, 78.0867});
        DISTRICTS.put("Siddipet", new double[]{18.1018, 78.8520});
        DISTRICTS.put("Suryapet", new double[]{17.1405, 79.6200});
        DISTRICTS.put("Vikarabad", new double[]{17.3380, 77.9040});
        DISTRICTS.put("Wanaparthy", new double[]{16.3620, 78.0600});
        DISTRICTS.put("Warangal", new double[]{17.9689, 79.5941});
    }

    @Value("${cropbridge.road-distance-factor:1.3}")
    private double roadFactor;

    public Set<String> getDistricts() {
        return DISTRICTS.keySet();
    }

    public Optional<double[]> coordinates(String district) {
        return Optional.ofNullable(district).map(DISTRICTS::get);
    }

    public double roadDistanceKm(double lat1, double lon1, double lat2, double lon2) {
        final double earthRadiusKm = 6371.0;
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLon / 2) * Math.sin(dLon / 2);
        double straight = 2 * earthRadiusKm * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return Math.round(straight * roadFactor * 10.0) / 10.0;
    }
}
