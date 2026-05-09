package com.beaconfire.housingservice.dto;

import lombok.*;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FacilityReportRequest {
    private Long facilityId;
    private String employeeId;
    private String title;
    private String description;
    private String status;
}