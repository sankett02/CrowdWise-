package com.pune.crowdprediction.model;

public enum TimeSlot {
    MORNING("Morning (6:00 AM – 12:00 PM)"),
    AFTERNOON("Afternoon (12:00 PM – 4:00 PM)"),
    EVENING("Evening (4:00 PM – 8:00 PM)");

    private final String displayName;

    TimeSlot(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
