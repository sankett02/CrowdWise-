package com.pune.crowdprediction.repository;

import com.pune.crowdprediction.model.TouristPlace;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TouristPlaceRepository extends JpaRepository<TouristPlace, Long> {
    List<TouristPlace> findAllByOrderByNameAsc();

    Optional<TouristPlace> findByNameIgnoreCase(String name);

    List<TouristPlace> findByBroadCategoryIgnoreCaseAndDatasetRegionIgnoreCaseAndPlaceIdNotOrderByNameAsc(
            String broadCategory, String datasetRegion, Long placeId);
}
