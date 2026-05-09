package com.beaconfire.employeeservice.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.mongodb.core.mapping.Field;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Contact {
    @Field("id")
    private String id;             // Unique identifier for the contact entry
    private String firstName;
    private String lastName;
    private String middleName;
    private String phone;
    private String alternatePhone;
    private String email;
    private String relationship;   // e.g. "Friend", "Parent", etc.
    private String type;           // e.g. "Emergency", "Reference", etc.
    private String address;        // e.g. "123 Main St, City, State, Zip"
}