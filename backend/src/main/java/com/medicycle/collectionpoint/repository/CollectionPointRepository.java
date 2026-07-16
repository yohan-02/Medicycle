package com.medicycle.collectionpoint.repository;

import com.medicycle.collectionpoint.entity.CollectionPoint;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CollectionPointRepository extends JpaRepository<CollectionPoint, Long> {
    List<CollectionPoint> findByType(String type);

    Optional<CollectionPoint> findByNameAndAddressAndLatAndLng(
            String name,
            String address,
            Double lat,
            Double lng
    );
}

