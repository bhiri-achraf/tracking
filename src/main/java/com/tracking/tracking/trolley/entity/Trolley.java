package com.tracking.tracking.trolley.entity;

import com.tracking.tracking.common.entity.BaseEntity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.Instant;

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

}
