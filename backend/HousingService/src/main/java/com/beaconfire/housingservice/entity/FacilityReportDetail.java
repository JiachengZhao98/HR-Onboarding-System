package com.beaconfire.housingservice.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import lombok.*;
import javax.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "FacilityReportDetail")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FacilityReportDetail {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "FacilityReportID", referencedColumnName = "ID", nullable = false)
    @JsonIgnore
    private FacilityReport facilityReport;

    @Column(name = "EmployeeID", nullable = false, length = 255)
    private String employeeId;

    @Column(name = "Comment", columnDefinition = "TEXT")
    private String comment;

    @Column(name = "CreateDate", nullable = false)
    private LocalDateTime createDate;

    @Column(name = "LastModificationDate", nullable = false)
    private LocalDateTime lastModificationDate;
}
