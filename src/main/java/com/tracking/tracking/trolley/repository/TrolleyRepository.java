package com.tracking.tracking.trolley.repository;

import com.tracking.tracking.trolley.entity.Trolley;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TrolleyRepository extends JpaRepository<Trolley, Long> {
    boolean existsByCode(String code);
    Page<Trolley> findAll(Pageable pageable);
    boolean existsByCodeAndIdNot(String code, Long id);
    Optional<Trolley> findByCode(String code);
    List<Trolley> findByActiveTrue();


}
