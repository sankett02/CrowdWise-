package com.pune.crowdprediction.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class HolidayForm {

    private Long placeId;

    @NotNull(message = "Event date is required")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate eventDate;

    @NotBlank(message = "Event name is required")
    @Size(max = 150)
    private String eventName;

    @NotNull(message = "Surge factor is required")
    @DecimalMin(value = "0.10", message = "Surge factor must be at least 0.10")
    @DecimalMax(value = "1.00", message = "Surge factor cannot exceed 1.00")
    private Double surgeFactor = 0.90;
}
