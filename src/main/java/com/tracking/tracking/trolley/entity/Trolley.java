package com.tracking.tracking.trolley.entity;

import com.tracking.tracking.common.entity.BaseEntity;

import com.tracking.tracking.zone.entity.Zone;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.Instant;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "trolley")
@Getter
@Setter
@NoArgsConstructor
public class Trolley  extends BaseEntity {
    @Column(nullable = false,unique = true)
    private String code;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private boolean active = true;

    private Instant lastSeenAt;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "trolley_zone",
            joinColumns = @JoinColumn(name = "trolley_id"),
            inverseJoinColumns = @JoinColumn(name = "zone_id")
    )
    private Set<Zone> zones = new HashSet<>();

}
