package com.tracking.tracking.trolley.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Entity
@Table(name = "trolley_position")
@Getter
@Setter
@NoArgsConstructor
public class TrolleyPosition {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY,optional = false)
    @JoinColumn(name = "trolley_id")
    private Trolley trolley;

    @Column(nullable = false)
    private double latitude;

    @Column(nullable = false)
    private double longitude;

    @Column(nullable = false)
    private Instant recordedAt;



    @Column(nullable = false)
    private Instant receivedAt;


}
