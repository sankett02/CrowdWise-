package com.pune.crowdprediction.dto;

import com.pune.crowdprediction.model.CrowdLevel;
import com.pune.crowdprediction.model.TouristPlace;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AlternativePlaceDto {
    private TouristPlace place;
    private int effectiveScore;
    private CrowdLevel effectiveLevel;
    private int predictedScore;
    private CrowdLevel predictedLevel;
    private CrowdLevel liveLevel;
}
