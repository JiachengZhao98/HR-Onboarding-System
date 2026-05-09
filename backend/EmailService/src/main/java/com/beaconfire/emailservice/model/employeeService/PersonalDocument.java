package com.beaconfire.emailservice.model.employeeService;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.mongodb.core.mapping.Field;

import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PersonalDocument {
    @Field("id")
    private String id;             // Unique identifier for the document
    private String path;           // S3 file path
    private String title;          // Document title
    private String comment;        // Additional notes
    private Date createDate;       // When the doc was uploaded/created
}