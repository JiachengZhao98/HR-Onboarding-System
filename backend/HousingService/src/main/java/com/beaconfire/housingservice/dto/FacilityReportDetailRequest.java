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
public class FacilityReportDetailRequest {
    private Long facilityReportId;
    private String employeeId;
    private String comment;
}
