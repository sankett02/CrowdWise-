package com.pune.crowdprediction.service;

import com.pune.crowdprediction.dto.PlanVisitForm;
import com.pune.crowdprediction.model.PlannedVisit;
import com.pune.crowdprediction.model.TouristPlace;
import com.pune.crowdprediction.model.User;
import com.pune.crowdprediction.repository.PlannedVisitRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class TripPlannerService {

    private final PlannedVisitRepository plannedVisitRepository;
    private final TouristPlaceService placeService;

    public TripPlannerService(PlannedVisitRepository plannedVisitRepository,
                              TouristPlaceService placeService) {
        this.plannedVisitRepository = plannedVisitRepository;
        this.placeService = placeService;
    }

    /**
     * Saves or updates a user's planned visit for (user_id, place_id, visit_date),
     * preventing duplicate counts from inflating predicted crowd numbers.
     */
    @Transactional
    public PlannedVisit saveOrUpdatePlan(User user, PlanVisitForm form) {
        TouristPlace place = placeService.findByIdOrThrow(form.getPlaceId());

        PlannedVisit plan = plannedVisitRepository
                .findByUser_UserIdAndPlace_PlaceIdAndVisitDate(
                        user.getUserId(), place.getPlaceId(), form.getVisitDate())
                .orElseGet(PlannedVisit::new);

        plan.setUser(user);
        plan.setPlace(place);
        plan.setVisitDate(form.getVisitDate());
        plan.setTimeSlot(form.getTimeSlot());
        plan.setGroupSize(form.getGroupSize());

        return plannedVisitRepository.save(plan);
    }

    public List<PlannedVisit> findUpcomingPlansForUser(Long userId) {
        return plannedVisitRepository.findUpcomingVisitsByUserId(userId, LocalDate.now());
    }

    public boolean userHasAnyUpcomingPlan(Long userId) {
        return !findUpcomingPlansForUser(userId).isEmpty();
    }
}
