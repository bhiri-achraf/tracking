package com.tracking.tracking.zone.repository;

import com.tracking.tracking.zone.dto.ZoneResponse;
import com.tracking.tracking.zone.entity.Zone;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface ZoneRepository extends JpaRepository<Zone, Long> {
    boolean existsByName(String name);
    boolean existsByNameAndIdNot(String name,long id);
    Page<Zone> findAll(Pageable pageable);
    // true when the trolley has active zones and the point is in none of them
    @Query(value = """
        SELECT COALESCE(NOT bool_or(
            ST_DWithin(z.center, ST_Point(:longitude, :latitude, 4326)::geography, z.radius_meters)
        ), false)
        FROM zone z
        JOIN trolley_zone tz ON tz.zone_id = z.id
        WHERE tz.trolley_id = :trolleyId AND z.active
        """, nativeQuery = true)
    boolean isOutsideZones(long trolleyId, double latitude, double longitude);

}
