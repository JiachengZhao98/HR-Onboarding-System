package com.beaconfire.employeeservice.model;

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
    private String id;                   // MongoDB _id
    private String userId;               // Reference to Auth Service user ID

    private String firstName;
    private String lastName;
    private String middleName;
    private String preferredName;

    private String avatar;               // e.g. S3 URL or base64
    private Date dob;                    // Date of Birth
    private String workEmail;            // For separate work email vs personal email

    private String email;                // personal email
    private String cellPhone;
    private String workPhone;
    private String gender;               // e.g. "Male", "Female", etc.
    private String ssn;                 // store full, but front end shows last 4
    private Date startDate;
    private Date endDate;
    private String driverLicense;
    private Date driverLicenseExpiration;
    private String houseId;
    private String title;                // e.g. "Software Engineer", "Manager", etc.

    private List<Contact> contacts;
    private List<Address> addresses;
    private List<VisaStatus> visaStatus;
    private List<PersonalDocument> personalDocuments;
}