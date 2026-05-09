package com.beaconfire.emailservice.model.employeeService;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.mongodb.core.mapping.Field;

import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class VisaStatus {
    @Field("id")
    private String id;                   // Unique identifier for the visa status entry
    private String visaType;             // e.g. "Green Card", "H1-B", "L2", etc.
    private Boolean activeFlag;          // true if currently active
    private Date startDate;
    private Date endDate;
    private Date lastModificationDate;
}