package com.pune.crowdprediction.repository;

import com.pune.crowdprediction.model.PlannedVisit;
import com.pune.crowdprediction.model.TimeSlot;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface PlannedVisitRepository extends JpaRepository<PlannedVisit, Long> {

    Optional<PlannedVisit> findByUser_UserIdAndPlace_PlaceIdAndVisitDate(
            Long userId, Long placeId, LocalDate visitDate);

    @Query("SELECT COALESCE(SUM(pv.groupSize), 0) FROM PlannedVisit pv " +
           "WHERE pv.place.placeId = :placeId AND pv.visitDate = :visitDate")
    Integer sumGroupSizeByPlaceIdAndVisitDate(@Param("placeId") Long placeId,
                                              @Param("visitDate") LocalDate visitDate);

    @Query("SELECT COALESCE(SUM(pv.groupSize), 0) FROM PlannedVisit pv " +
           "WHERE pv.place.placeId = :placeId AND pv.visitDate = :visitDate AND pv.timeSlot = :timeSlot")
    Integer sumGroupSizeByPlaceIdAndVisitDateAndTimeSlot(@Param("placeId") Long placeId,
                                                         @Param("visitDate") LocalDate visitDate,
                                                         @Param("timeSlot") TimeSlot timeSlot);

    @Query("SELECT COUNT(pv) FROM PlannedVisit pv " +
           "WHERE pv.place.placeId = :placeId AND pv.visitDate = :visitDate")
    Long countPlansByPlaceIdAndVisitDate(@Param("placeId") Long placeId,
                                         @Param("visitDate") LocalDate visitDate);

    @Query("SELECT pv FROM PlannedVisit pv JOIN FETCH pv.place " +
           "WHERE pv.user.userId = :userId AND pv.visitDate >= :fromDate " +
           "ORDER BY pv.visitDate ASC")
    List<PlannedVisit> findUpcomingVisitsByUserId(@Param("userId") Long userId,
                                                  @Param("fromDate") LocalDate fromDate);

    void deleteByPlace_PlaceId(Long placeId);
}
