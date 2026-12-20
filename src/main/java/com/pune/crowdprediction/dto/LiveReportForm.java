package com.pune.crowdprediction.dto;

import com.pune.crowdprediction.model.CrowdLevel;
import com.pune.crowdprediction.model.ParkingStatus;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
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
public class LiveReportForm {

    @NotNull(message = "Crowd level is required")
    private CrowdLevel crowdLevel;

    @NotNull(message = "Parking status is required")
    private ParkingStatus parkingStatus;

    @Min(value = 0, message = "Wait time cannot be negative")
    @Max(value = 300, message = "Wait time seems unusually high (max 300 mins)")
    private Integer waitTimeMinutes;

    @Size(max = 500, message = "Comment must be under 500 characters")
    private String comment;

    @NotNull(message = "GPS location is required to submit a live crowd report")
    @DecimalMin(value = "-90.0", message = "Latitude must be between -90 and 90")
    @DecimalMax(value = "90.0", message = "Latitude must be between -90 and 90")
    private Double userLat;

    @NotNull(message = "GPS location is required to submit a live crowd report")
    @DecimalMin(value = "-180.0", message = "Longitude must be between -180 and 180")
    @DecimalMax(value = "180.0", message = "Longitude must be between -180 and 180")
    private Double userLng;
}
