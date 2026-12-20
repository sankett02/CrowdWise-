package com.pune.crowdprediction.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "tourist_places", uniqueConstraints = {
        @UniqueConstraint(name = "uk_tourist_places_name", columnNames = "name")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TouristPlace {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "place_id")
    private Long placeId;

    @NotBlank(message = "Destination name is required")
    @Size(max = 150)
    @Column(name = "name", nullable = false, length = 150)
    private String name;

    @NotBlank
    @Size(max = 100)
    @Column(name = "category", nullable = false, length = 100)
    private String category;

    @NotBlank
    @Size(max = 100)
    @Column(name = "broad_category", nullable = false, length = 100)
    private String broadCategory;

    @NotBlank
    @Size(max = 100)
    @Column(name = "dataset_region", nullable = false, length = 100)
    private String datasetRegion;

    @NotBlank
    @Size(max = 200)
    @Column(name = "location", nullable = false, length = 200)
    private String location;

    @NotNull
    @Column(name = "latitude", nullable = false)
    private Double latitude;

    @NotNull
    @Column(name = "longitude", nullable = false)
    private Double longitude;

    @NotNull
    @Min(1)
    @Column(name = "app_threshold_capacity", nullable = false)
    private Integer appThresholdCapacity = 100;

    @Size(max = 350)
    @Column(name = "transport_distance", length = 350)
    private String transportDistance;

    @Size(max = 150)
    @Column(name = "opening_timings", length = 150)
    private String openingTimings;

    @Size(max = 150)
    @Column(name = "entry_fee_cost", length = 150)
    private String entryFeeCost;

    @Column(name = "minimum_fee_inr")
    private Double minimumFeeInr = 0.0;

    @Size(max = 1000)
    @Column(name = "highlights", length = 1000)
    private String highlights;

    @Size(max = 150)
    @Column(name = "best_season", length = 150)
    private String bestSeason;

    @Size(max = 200)
    @Column(name = "peak_crowd_info", length = 200)
    private String peakCrowdInfo;

    @Size(max = 120)
    @Column(name = "ideal_duration", length = 120)
    private String idealDuration;

    @Column(name = "duration_min_hours")
    private Double durationMinHours = 1.0;

    @Column(name = "duration_max_hours")
    private Double durationMaxHours = 2.0;

    @Size(max = 250)
    @Column(name = "suitable_for", length = 250)
    private String suitableFor;

    @NotNull
    @Column(name = "weekend_peak", nullable = false)
    private Boolean weekendPeak = Boolean.TRUE;

    @Size(max = 120)
    @Column(name = "season_group", length = 120)
    private String seasonGroup;
}
