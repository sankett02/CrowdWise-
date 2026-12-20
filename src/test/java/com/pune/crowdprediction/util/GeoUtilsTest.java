package com.pune.crowdprediction.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class GeoUtilsTest {

    @Test
    void haversineDistanceMatchesKnownPuneToSinhagadApproxDistance() {
        // Shaniwar Wada (18.5195, 73.8553) to Sinhagad Fort (18.3663, 73.7559) ~ 20 km
        double dist = GeoUtils.distanceInKm(18.5195, 73.8553, 18.3663, 73.7559);
        assertTrue(dist > 18.0 && dist < 22.0, "Expected ~20km, got " + dist);
    }

    @Test
    void withinTwoKmReturnsTrueForNearbyCoordinatesAndFalseForFarCoordinates() {
        assertTrue(GeoUtils.isWithinRadiusKm(18.3663, 73.7559, 18.3700, 73.7600, 2.0));
        assertFalse(GeoUtils.isWithinRadiusKm(18.3663, 73.7559, 18.5195, 73.8553, 2.0));
        assertFalse(GeoUtils.isWithinRadiusKm(18.3663, 73.7559, null, 73.7559, 2.0));
    }

    @Test
    void validatesCoordinateBoundsAndFiniteValues() {
        assertTrue(GeoUtils.isValidCoordinate(18.3663, 73.7559));
        assertTrue(GeoUtils.isValidCoordinate(-90.0, 180.0));
        assertFalse(GeoUtils.isValidCoordinate(null, 73.7559));
        assertFalse(GeoUtils.isValidCoordinate(91.0, 73.7559));
        assertFalse(GeoUtils.isValidCoordinate(-91.0, 73.7559));
        assertFalse(GeoUtils.isValidCoordinate(18.3663, 181.0));
        assertFalse(GeoUtils.isValidCoordinate(18.3663, -181.0));
        assertFalse(GeoUtils.isValidCoordinate(Double.NaN, 73.7559));
        assertFalse(GeoUtils.isValidCoordinate(18.3663, Double.POSITIVE_INFINITY));
        assertFalse(GeoUtils.isWithinRadiusKm(18.3663, 73.7559, 95.0, 73.7559, 2.0));
    }

    @Test
    void antipodalCoordinatesProduceFiniteDistanceWithoutNaN() {
        double dist = GeoUtils.distanceInKm(0.0, 0.0, 0.0, 180.0);
        assertTrue(Double.isFinite(dist));
        assertTrue(dist > 20000.0 && dist < 20050.0);
    }
}
