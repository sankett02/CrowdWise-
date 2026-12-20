package com.pune.crowdprediction.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PlaceForm {

    private Long placeId;

    @NotBlank(message = "Place name is required")
    @Size(max = 150)
    private String name;

    @NotBlank(message = "Category is required")
    @Size(max = 100)
    private String category;

    @NotBlank(message = "Broad category is required")
    @Size(max = 100)
    private String broadCategory = "Heritage / Historical";

    @NotBlank(message = "Dataset region is required")
    @Size(max = 100)
    private String datasetRegion = "Pune City";

    @NotBlank(message = "Location is required")
    @Size(max = 200)
    private String location;

    @NotNull(message = "Latitude is required")
    private Double latitude;

    @NotNull(message = "Longitude is required")
    private Double longitude;

    @NotNull(message = "Threshold capacity is required")
    @Min(value = 1, message = "Capacity must be at least 1")
    private Integer appThresholdCapacity = 100;

    @Size(max = 350)
    private String transportDistance;

    @Size(max = 150)
    private String openingTimings;

    @Size(max = 150)
    private String entryFeeCost;

    private Double minimumFeeInr = 0.0;

    @Size(max = 1000)
    private String highlights;

    @Size(max = 150)
    private String bestSeason;

    @Size(max = 200)
    private String peakCrowdInfo;

    @Size(max = 120)
    private String idealDuration;

    private Double durationMinHours = 1.0;

    private Double durationMaxHours = 2.0;

    @Size(max = 250)
    private String suitableFor;

    private Boolean weekendPeak = Boolean.TRUE;

    @Size(max = 120)
    private String seasonGroup = "Winter / Pleasant Season";
}
