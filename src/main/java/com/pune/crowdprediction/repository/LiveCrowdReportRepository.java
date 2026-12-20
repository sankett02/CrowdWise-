package com.pune.crowdprediction.repository;

import com.pune.crowdprediction.model.LiveCrowdReport;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface LiveCrowdReportRepository extends JpaRepository<LiveCrowdReport, Long> {

    @Query("SELECT r FROM LiveCrowdReport r JOIN FETCH r.user JOIN FETCH r.place " +
           "WHERE r.place.placeId = :placeId AND r.reportedAt >= :cutoff " +
           "ORDER BY r.reportedAt DESC")
    List<LiveCrowdReport> findRecentReportsByPlaceId(@Param("placeId") Long placeId,
                                                     @Param("cutoff") LocalDateTime cutoff);

    @Query("SELECT r FROM LiveCrowdReport r JOIN FETCH r.user JOIN FETCH r.place " +
           "ORDER BY r.reportedAt DESC")
    List<LiveCrowdReport> findAllWithUserAndPlaceOrderByReportedAtDesc();

    void deleteByPlace_PlaceId(Long placeId);
}
