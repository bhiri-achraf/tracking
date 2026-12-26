package com.tracking.tracking.alert.repository;

import com.tracking.tracking.alert.entity.Alert;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AlertRepository extends JpaRepository<Alert, Long> {
    Optional<Alert> findByTrolleyIdAndReturnedAtIsNull(Long trolleyId);
    // EntityGraph: loads the trolleys in the same query
    @EntityGraph(attributePaths = "trolley")
    Page<Alert> findAll(Pageable pageable);

    @EntityGraph(attributePaths = "trolley")
    Page<Alert> findByReturnedAtIsNull(Pageable pageable);
}