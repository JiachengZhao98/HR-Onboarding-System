package com.beaconfire.housingservice.controller;

import com.beaconfire.housingservice.dto.FacilityReportDetailRequest;
import com.beaconfire.housingservice.dto.FacilityReportRequest;
import com.beaconfire.housingservice.dto.NewHouseRequest;
import com.beaconfire.housingservice.dto.UpdateFacilityReportDetailRequest;
import com.beaconfire.housingservice.entity.FacilityReport;
import com.beaconfire.housingservice.entity.FacilityReportDetail;
import com.beaconfire.housingservice.entity.House;
import com.beaconfire.housingservice.entity.Landlord;
import com.beaconfire.housingservice.service.HousingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/housing/hr")
@PreAuthorize("hasAuthority('HR')")
public class HousingHRController {

    private final HousingService housingService;

    @Autowired
    public HousingHRController(HousingService housingService) {
        this.housingService = housingService;
    }

    // GET all houses ✅
    @GetMapping("/houses")
    public List<House> getAllHouses() {
        return housingService.getAllHouses();
    }

    // DELETE House by HouseID ✅
    @DeleteMapping("/house/{id}/delete")
    public String deleteHouse(@PathVariable Long id) {
        return housingService.deleteHouseById(id);
    }

    // GET house by HouseID ✅
    @GetMapping("/house/{id}")
    public House getHouseById(@PathVariable Long id) {
        return housingService.getHouseById(id);
    }

    // POST create house ✅
    @PostMapping("/add-house")
    public House createHouse(@RequestBody NewHouseRequest houseDTO) {
        return housingService.createHouse(houseDTO);
    }

    // GET all landlords ✅
    @GetMapping("/landlords")
    public List<Landlord> getAllLandlords() {
        return housingService.getAllLandlords();
    }

    // PATCH update FacilityReportByFacilityReportID (update status=IN PROGRESS) ✅
    @PatchMapping("/facilityReports/{id}/inProgress")
    public FacilityReport updateFacilityReportInProgress(@PathVariable Long id) {
        return housingService.updateFacilityReportStatus(id, "IN PROGRESS");
    }

    // PATCH update FacilityReportByFacilityReportID (update status=CLOSED) ✅
    @PatchMapping("/facilityReports/{id}/closed")
    public FacilityReport updateFacilityReportClosed(@PathVariable Long id) {
        return housingService.updateFacilityReportStatus(id, "CLOSED");
    }

    // GET list of FacilityReports by HouseID
    @GetMapping("/{id}/facilityReports")
    public List<FacilityReport> getFacilityReportsByHouseId(@PathVariable Long id) {
        return housingService.getFacilityReportsByHouseId(id);
    }

    // GET list of FacilityReportDetails by FacilityReportID
    @GetMapping("/facilityReports/{id}/details")
    public List<FacilityReportDetail> getFacilityReportDetailsByReportId(@PathVariable Long id) {
        return housingService.getFacilityReportDetailsByReportId(id);
    }

    // POST create FacilityReportDetail ✅
    @PostMapping("/facilityReportDetail")
    public FacilityReportDetail createFacilityReportDetail(@RequestBody FacilityReportDetailRequest detailDTO) {
        return housingService.createFacilityReportDetail(detailDTO);
    }

    // PATCH update FacilityReportDetail ✅
    @PatchMapping("/facilityReportDetail/{id}")
    public FacilityReportDetail updateFacilityReportDetail(
            @PathVariable Long id,
            @RequestBody UpdateFacilityReportDetailRequest detailDTO) {
        return housingService.updateFacilityReportDetail(id, detailDTO);
    }

    //  GET available houseID ✅
    @GetMapping("/available")
    public Long getAvailableHouse(@RequestHeader("Authorization") String token) {
        return housingService.getAvailableHouseId(token);
    }

}
