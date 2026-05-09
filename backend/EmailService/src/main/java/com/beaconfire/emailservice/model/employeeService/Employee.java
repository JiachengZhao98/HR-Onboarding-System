package com.beaconfire.emailservice.model.employeeService;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.Date;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "employees")
public class Employee {

    @Id
    private String id;                     // MongoDB _id
    private String userId;                 // Reference to Auth Service user ID

    private String firstName;
    private String lastName;
    private String middleName;
    private String preferredName;

    private String email;
    private String cellPhone;
    private String workPhone;
    private String gender;                 // e.g. "Male", "Female", "Other", etc.
    private String ssn;
    private Date dob;                      // Date of Birth
    private Date startDate;
    private Date endDate;
    private String driverLicense;
    private Date driverLicenseExpiration;
    private String houseId;                // Reference to a house record in housing service

    // Contacts (array)
    private List<Contact> contacts;

    // Addresses (array)
    private List<Address> addresses;

    // VisaStatus (array)
    private List<VisaStatus> visaStatus;

    // PersonalDocument (array)
    private List<PersonalDocument> personalDocuments;
}