package com.pune.crowdprediction.model;

public enum CrowdLevel {
    LOW("Low", "tone-low", 20),
    MODERATE("Moderate", "tone-moderate", 50),
    HIGH("High", "tone-high", 75),
    OVERCROWDED("Overcrowded", "tone-overcrowded", 95);

    private final String label;
    private final String badgeClass;
    private final int representativeScore;

    CrowdLevel(String label, String badgeClass, int representativeScore) {
        this.label = label;
        this.badgeClass = badgeClass;
        this.representativeScore = representativeScore;
    }

    public String getLabel() {
        return label;
    }

    public String getBadgeClass() {
        return badgeClass;
    }

    public int getRepresentativeScore() {
        return representativeScore;
    }

    public boolean isCrowded() {
        return this == HIGH || this == OVERCROWDED;
    }

    /**
     * Maps a 0-100 crowd score into the specification's four crowd levels:
     * 0-35 LOW, 36-65 MODERATE, 66-85 HIGH, 86-100 OVERCROWDED.
     */
    public static CrowdLevel fromScore(int score) {
        if (score <= 35) {
            return LOW;
        } else if (score <= 65) {
            return MODERATE;
        } else if (score <= 85) {
            return HIGH;
        } else {
            return OVERCROWDED;
        }
    }
}
