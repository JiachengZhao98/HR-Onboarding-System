package com.beaconfire.emailservice.model.employeeService;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.mongodb.core.mapping.Field;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Address {
    @Field("id")
    private String id;            // Unique identifier for the address entry
    private String addressLine1;
    private String addressLine2;
    private String city;
    private String state;
    private String zipCode;
}