package com.pune.crowdprediction.model;

public enum ParkingStatus {
    AVAILABLE("Available", "tone-low"),
    FILLING_FAST("Filling Fast", "tone-moderate"),
    FULL("Full", "tone-overcrowded");

    private final String label;
    private final String badgeClass;

    ParkingStatus(String label, String badgeClass) {
        this.label = label;
        this.badgeClass = badgeClass;
    }

    public String getLabel() {
        return label;
    }

    public String getBadgeClass() {
        return badgeClass;
    }
}
