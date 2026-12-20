package com.pune.crowdprediction.service;

import com.pune.crowdprediction.dto.HolidayForm;
import com.pune.crowdprediction.model.HolidayCalendar;
import com.pune.crowdprediction.model.TouristPlace;
import com.pune.crowdprediction.repository.HolidayCalendarRepository;
import com.pune.crowdprediction.repository.TouristPlaceRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class HolidayService {

    private final HolidayCalendarRepository holidayRepository;
    private final TouristPlaceRepository placeRepository;

    public HolidayService(HolidayCalendarRepository holidayRepository,
                          TouristPlaceRepository placeRepository) {
        this.holidayRepository = holidayRepository;
        this.placeRepository = placeRepository;
    }

    public List<HolidayCalendar> findAll() {
        return holidayRepository.findAllWithPlaceOrderByEventDateAsc();
    }

    @Transactional
    public HolidayCalendar saveHoliday(HolidayForm form) {
        TouristPlace place = null;
        if (form.getPlaceId() != null) {
            place = placeRepository.findById(form.getPlaceId())
                    .orElseThrow(() -> new IllegalArgumentException("Selected tourist place does not exist."));
        }
        HolidayCalendar holiday = new HolidayCalendar(
                place,
                form.getEventDate(),
                form.getEventName().trim(),
                form.getSurgeFactor()
        );
        return holidayRepository.save(holiday);
    }

    @Transactional
    public void deleteHoliday(Long holidayId) {
        holidayRepository.deleteById(holidayId);
    }
}
