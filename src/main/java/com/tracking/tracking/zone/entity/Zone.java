package com.tracking.tracking.zone.entity;

import com.tracking.tracking.common.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "zone")
@Getter
@Setter
@NoArgsConstructor
public class Zone extends BaseEntity {

    @Column(nullable = false,unique = true)
    private String name;

    @Column(nullable = false)
    private double centerLatitude;

    @Column(nullable = false)
    private double centerLongitude;

    @Column(nullable = false)
    private int radiusMeters;

    @Column(nullable = false)
    private boolean active = true;

    private static final double EARTH_RADIUS_METERS = 6_371_000;

    // is this point inside the circle? (haversine formula: a distance on a round Earth)
    public boolean contains(double latitude, double longitude) {
        double sinLat = Math.sin(Math.toRadians(latitude - centerLatitude) / 2);
        double sinLng = Math.sin(Math.toRadians(longitude - centerLongitude) / 2);
        double a = sinLat * sinLat
                + Math.cos(Math.toRadians(centerLatitude)) * Math.cos(Math.toRadians(latitude)) * sinLng * sinLng;
        double distance = 2 * EARTH_RADIUS_METERS * Math.asin(Math.sqrt(a));
        return distance <= radiusMeters;
    }
}
