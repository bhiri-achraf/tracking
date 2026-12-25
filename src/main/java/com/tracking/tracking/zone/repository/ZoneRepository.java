package com.tracking.tracking.zone.repository;

import com.tracking.tracking.zone.dto.ZoneResponse;
import com.tracking.tracking.zone.entity.Zone;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ZoneRepository extends JpaRepository<Zone, Long> {
    boolean existsByName(String name);
    boolean existsByNameAndIdNot(String name,long id);
    Page<Zone> findAll(Pageable pageable);

}
