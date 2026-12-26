package com.tracking.tracking.alert.repository;

import com.tracking.tracking.alert.entity.Alert;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AlertRepository extends JpaRepository<Alert, Long> {
    Optional<Alert> findByTrolleyIdAndReturnedAtIsNull(Long trolleyId);
}