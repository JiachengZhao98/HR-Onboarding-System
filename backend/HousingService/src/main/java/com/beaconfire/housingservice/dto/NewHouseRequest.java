package com.beaconfire.housingservice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NewHouseRequest {

    private String address;
    private Integer maxOccupant;

    // Landlord
    private String firstName;
    private String lastName;
    private String email;
    private String cell;

    // Facility
    private Integer bedQty;
    private Integer mattressQty;
    private Integer tableQty;
    private Integer chairQty;

}
