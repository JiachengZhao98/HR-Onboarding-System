package com.beaconfire.housingservice.entity;

import lombok.*;
import javax.persistence.*;
import java.util.List;

@Entity
@Table(name = "Landlord")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Landlord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "FirstName", nullable = false, length = 255)
    private String firstName;

    @Column(name = "LastName", nullable = false, length = 255)
    private String lastName;

    @Column(name = "Email", nullable = false, unique = true, length = 255)
    private String email;

    @Column(name = "Cell", nullable = false, length = 20)
    private String cell;
}
