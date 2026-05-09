package com.beaconfire.applicationservice.entity;

import lombok.Data;

import javax.persistence.*;

@Entity
@Data
public class DigitalDocument {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String type;

    @Column(nullable = false)
    private Boolean isRequired;

    @Column(nullable = false, unique = true)
    private String path;

    private String description;

    @Column(nullable = false)
    private String title;
}
