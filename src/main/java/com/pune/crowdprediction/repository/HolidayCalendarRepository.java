package com.pune.crowdprediction.repository;

import com.pune.crowdprediction.model.HolidayCalendar;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface HolidayCalendarRepository extends JpaRepository<HolidayCalendar, Long> {

    @Query("SELECT h FROM HolidayCalendar h LEFT JOIN FETCH h.place " +
           "WHERE h.eventDate = :eventDate AND (h.place IS NULL OR h.place.placeId = :placeId)")
    List<HolidayCalendar> findMatchingHolidays(@Param("eventDate") LocalDate eventDate,
                                               @Param("placeId") Long placeId);

    @Query("SELECT h FROM HolidayCalendar h LEFT JOIN FETCH h.place ORDER BY h.eventDate ASC")
    List<HolidayCalendar> findAllWithPlaceOrderByEventDateAsc();

    void deleteByPlace_PlaceId(Long placeId);
}
