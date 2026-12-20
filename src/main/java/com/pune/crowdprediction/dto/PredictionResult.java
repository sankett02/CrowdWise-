package com.pune.crowdprediction.dto;

import com.pune.crowdprediction.model.CrowdLevel;
import com.pune.crowdprediction.model.TouristPlace;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PredictionResult {
    private TouristPlace place;
    private LocalDate visitDate;
    private int plannedVisitors;
    private long activeTripPlansCount;
    private int morningVisitors;
    private int afternoonVisitors;
    private int eveningVisitors;
    private double demandRatio;
    private double calendarSurgeFactor;
    private String calendarFactorReason;
    private int futureCrowdScore;
    private CrowdLevel crowdLevel;
    private boolean holidayMatch;
    private String holidayName;
    private boolean peakSeasonMatch;
}
