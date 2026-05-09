package com.beaconfire.housingservice.entity;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import lombok.*;
import javax.persistence.*;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "FacilityReport")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FacilityReport {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "FacilityID", referencedColumnName = "ID", nullable = false)
    @JsonIgnore
    private Facility facility;

    @Column(name = "EmployeeID", nullable = false, length = 255)
    private String employeeId;

    @Column(name = "Title", nullable = false, length = 255)
    private String title;

    @Column(name = "Description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "CreateDate", nullable = false)
    private LocalDateTime createDate;

    @Column(name = "Status", nullable = false, length = 50)
    private String status;

    @OneToMany(mappedBy = "facilityReport", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private List<FacilityReportDetail> facilityReportDetails;
}
