package com.beaconfire.housingservice.service;

import com.beaconfire.housingservice.dto.FacilityReportDetailRequest;
import com.beaconfire.housingservice.dto.FacilityReportRequest;
import com.beaconfire.housingservice.dto.NewHouseRequest;
import com.beaconfire.housingservice.dto.UpdateFacilityReportDetailRequest;
import com.beaconfire.housingservice.entity.*;
import com.beaconfire.housingservice.entity.employee.Employee;
import com.beaconfire.housingservice.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class HousingService {

    private final LandlordRepository landlordRepository;
    private final HouseRepository houseRepository;
    private final FacilityRepository facilityRepository;
    private final FacilityReportRepository facilityReportRepository;
    private final FacilityReportDetailRepository facilityReportDetailRepository;

    private final RemoteEmployeeService employeeService;

    @Autowired
    public HousingService(
            LandlordRepository landlordRepository,
            HouseRepository houseRepository,
            FacilityRepository facilityRepository,
            FacilityReportRepository facilityReportRepository,
            FacilityReportDetailRepository facilityReportDetailRepository,
            RemoteEmployeeService employeeService) {
        this.landlordRepository = landlordRepository;
        this.houseRepository = houseRepository;
        this.facilityRepository = facilityRepository;
        this.facilityReportRepository = facilityReportRepository;
        this.facilityReportDetailRepository = facilityReportDetailRepository;
        this.employeeService = employeeService;
    }

    // GET house by ID
    public House getHouseById(Long id) {
        return houseRepository.findById(id).orElse(null);
    }

    // GET list of FacilityReports by HouseID
    public List<FacilityReport> getFacilityReportsByHouseId(Long houseId) {
        List<Facility> facilities = facilityRepository.findByHouseId(houseId);
        return facilities.stream()
                .flatMap(facility -> facilityReportRepository.findByFacilityId(facility.getId()).stream())
                .collect(Collectors.toList());
    }

    // GET list of FacilityReportDetails by FacilityReportID
    public List<FacilityReportDetail> getFacilityReportDetailsByReportId(Long reportId) {
        return facilityReportDetailRepository.findByFacilityReportId(reportId);
    }

    // POST FacilityReport
    public FacilityReport createFacilityReport(FacilityReportRequest reportDTO) {
        Facility facility = facilityRepository.findById(reportDTO.getFacilityId()).orElseThrow(
                () -> new IllegalArgumentException("Facility not found")
        );

        FacilityReport report = FacilityReport.builder()
                .facility(facility)
                .employeeId(reportDTO.getEmployeeId())
                .title(reportDTO.getTitle())
                .description(reportDTO.getDescription())
                .createDate(LocalDateTime.now())
                .status("OPEN")
                .build();

        return facilityReportRepository.save(report);
    }

    // POST FacilityReportDetail
    public FacilityReportDetail createFacilityReportDetail(FacilityReportDetailRequest detailDTO) {
        FacilityReport report = facilityReportRepository.findById(detailDTO.getFacilityReportId()).orElseThrow(
                () -> new IllegalArgumentException("Facility Report not found")
        );

        FacilityReportDetail detail = FacilityReportDetail.builder()
                .facilityReport(report)
                .employeeId(detailDTO.getEmployeeId())
                .comment(detailDTO.getComment())
                .createDate(LocalDateTime.now())
                .lastModificationDate(LocalDateTime.now())
                .build();

        return facilityReportDetailRepository.save(detail);
    }

    // PATCH Update FacilityReportDetail
    public FacilityReportDetail updateFacilityReportDetail(Long id, UpdateFacilityReportDetailRequest detailDTO) {
        FacilityReportDetail detail = facilityReportDetailRepository.findById(id).orElseThrow(
                () -> new IllegalArgumentException("Facility Report Detail not found")
        );

        detail.setComment(detailDTO.getComment());
        detail.setLastModificationDate(LocalDateTime.now());

        return facilityReportDetailRepository.save(detail);
    }

    // GET all houses
    public List<House> getAllHouses() {
        return houseRepository.findAll();
    }

    // DELETE House by HouseID
    public String deleteHouseById(Long id) {
        if (houseRepository.existsById(id)) {
            houseRepository.deleteById(id);
            return "House with ID " + id + " deleted successfully.";
        }
        return "House not found.";
    }

    // POST create house
    @Transactional
    public House createHouse(NewHouseRequest houseDTO) {
        // Check if Landlord exists by email, otherwise create a new one
        Optional<Landlord> existingLandlord = landlordRepository.findByEmail(houseDTO.getEmail());
        Landlord landlord = existingLandlord.orElseGet(() -> {
            Landlord newLandlord = new Landlord();
            newLandlord.setFirstName(houseDTO.getFirstName());
            newLandlord.setLastName(houseDTO.getLastName());
            newLandlord.setEmail(houseDTO.getEmail());
            newLandlord.setCell(houseDTO.getCell());
            return landlordRepository.save(newLandlord);  // Save new Landlord
        });

        // Create House
        House house = new House();
        house.setAddress(houseDTO.getAddress());
        house.setMaxOccupant(houseDTO.getMaxOccupant());
        house.setLandlord(landlord);
        House savedHouse = houseRepository.save(house); // Save and get generated ID

        // Create Facilities and associate with the House
        List<Facility> facilities = Arrays.asList(
                Facility.builder()
                        .house(savedHouse)
                        .type("Bed")
                        .description("Bed for House#" + savedHouse.getId())
                        .quantity(houseDTO.getBedQty())
                        .build(),

                Facility.builder()
                        .house(savedHouse)
                        .type("Mattress")
                        .description("Mattress for House#" + savedHouse.getId())
                        .quantity(houseDTO.getMattressQty())
                        .build(),

                Facility.builder()
                        .house(savedHouse)
                        .type("Table")
                        .description("Table for House#" + savedHouse.getId())
                        .quantity(houseDTO.getTableQty())
                        .build(),

                Facility.builder()
                        .house(savedHouse)
                        .type("Chair")
                        .description("Chair for House#" + savedHouse.getId())
                        .quantity(houseDTO.getChairQty())
                        .build()
        );

        facilityRepository.saveAll(facilities);
        savedHouse.setFacilities(facilities);

        return savedHouse;  // Return house with facilities
    }



    // GET all landlords
    public List<Landlord> getAllLandlords() {
        return landlordRepository.findAll();
    }

    // PATCH update FacilityReport status
    public FacilityReport updateFacilityReportStatus(Long id, String status) {
        FacilityReport report = facilityReportRepository.findById(id).orElseThrow(
                () -> new IllegalArgumentException("Facility Report not found")
        );
        report.setStatus(status);
        return facilityReportRepository.save(report);
    }

    public Long getAvailableHouseId(String token) {

        String formattedToken = token.startsWith("Bearer ") ? token : "Bearer " + token;
        System.out.println(formattedToken);

        List<House> houses = getAllHouses();
        for (House house : houses) {
            List<Employee> employees = employeeService.getEmployeesByHouseId(formattedToken, house.getId().toString());
            if (employees.size() < house.getMaxOccupant()) {
                return house.getId();
            }
        }
        return null;
    }
}
