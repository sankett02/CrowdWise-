package com.pune.crowdprediction.util;

public final class GeoUtils {

    private static final double EARTH_RADIUS_KM = 6371.0;
    public static final double ON_SITE_RADIUS_KM = 2.0;

    private GeoUtils() {
    }

    /**
     * Computes great-circle distance in kilometers using the Haversine formula.
     */
    public static double distanceInKm(double lat1, double lon1, double lat2, double lon2) {
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLon / 2) * Math.sin(dLon / 2);
        // Clamp to [0.0, 1.0] to prevent NaN from floating-point rounding near antipodal points
        double clampedA = Math.min(1.0, Math.max(0.0, a));
        double c = 2 * Math.atan2(Math.sqrt(clampedA), Math.sqrt(1.0 - clampedA));
        return EARTH_RADIUS_KM * c;
    }

    public static boolean isValidCoordinate(Double lat, Double lng) {
        return lat != null && lng != null
                && Double.isFinite(lat) && Double.isFinite(lng)
                && lat >= -90.0 && lat <= 90.0
                && lng >= -180.0 && lng <= 180.0;
    }

    public static boolean isWithinRadiusKm(Double placeLat, Double placeLng,
                                           Double userLat, Double userLng,
                                           double maxKm) {
        if (!isValidCoordinate(placeLat, placeLng) || !isValidCoordinate(userLat, userLng)) {
            return false;
        }
        return distanceInKm(placeLat, placeLng, userLat, userLng) <= maxKm;
    }
}
