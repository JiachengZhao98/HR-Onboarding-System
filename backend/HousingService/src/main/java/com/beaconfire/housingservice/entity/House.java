package com.beaconfire.housingservice.entity;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import lombok.*;
import javax.persistence.*;
import java.util.List;

@Entity
@Table(name = "House")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class House {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "LandlordID", referencedColumnName = "ID", nullable = false)
    private Landlord landlord;

    @Column(name = "Address", nullable = false, length = 255)
    private String address;

    @Column(name = "MaxOccupant", nullable = false)
    private Integer maxOccupant;

    @OneToMany(mappedBy = "house", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Facility> facilities;
}
