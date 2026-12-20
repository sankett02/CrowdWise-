package com.pune.crowdprediction.dto;

import com.pune.crowdprediction.model.CrowdLevel;
import com.pune.crowdprediction.model.LiveCrowdReport;
import com.pune.crowdprediction.model.ParkingStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class LiveCrowdSummary {
    private List<LiveCrowdReport> recentReports;
    private int liveScore;
    private CrowdLevel liveCrowdLevel;
    private ParkingStatus latestParkingStatus;
    private Integer averageWaitMinutes;
    private long verifiedCount;

    public boolean hasReports() {
        return recentReports != null && !recentReports.isEmpty();
    }
}
