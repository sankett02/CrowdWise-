package com.pune.crowdprediction.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Entity
@Table(name = "holiday_calendar")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class HolidayCalendar {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "holiday_id")
    private Long holidayId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "place_id")
    private TouristPlace place;

    @NotNull(message = "Event date is required")
    @Column(name = "event_date", nullable = false)
    private LocalDate eventDate;

    @NotBlank(message = "Event name is required")
    @Size(max = 150)
    @Column(name = "event_name", nullable = false, length = 150)
    private String eventName;

    @NotNull
    @DecimalMin("0.10")
    @DecimalMax("1.00")
    @Column(name = "surge_factor", nullable = false)
    private Double surgeFactor = 0.90;

    public HolidayCalendar(TouristPlace place, LocalDate eventDate, String eventName, Double surgeFactor) {
        this.place = place;
        this.eventDate = eventDate;
        this.eventName = eventName;
        this.surgeFactor = surgeFactor;
    }
}
