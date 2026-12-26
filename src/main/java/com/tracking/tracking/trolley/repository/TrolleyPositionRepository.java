package com.tracking.tracking.trolley.repository;

import com.tracking.tracking.trolley.entity.TrolleyPosition;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TrolleyPositionRepository extends JpaRepository<TrolleyPosition,Long> {
}
