package com.beaconfire.housingservice.controller;

import com.beaconfire.housingservice.dto.FacilityReportDetailRequest;
import com.beaconfire.housingservice.dto.FacilityReportRequest;
import com.beaconfire.housingservice.dto.UpdateFacilityReportDetailRequest;
import com.beaconfire.housingservice.entity.FacilityReport;
import com.beaconfire.housingservice.entity.FacilityReportDetail;
import com.beaconfire.housingservice.entity.House;
import com.beaconfire.housingservice.service.HousingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/housing")
@PreAuthorize("hasAuthority('EMPLOYEE')")
public class HousingController {

    private final HousingService housingService;

    @Autowired
    public HousingController(HousingService housingService) {
        this.housingService = housingService;
    }

    // GET house by ID ✅
    @GetMapping("/{id}")
    public House getHouse(@PathVariable Long id) {
        return housingService.getHouseById(id);
    }

    // GET list of FacilityReports by HouseID ✅
    @GetMapping("/{id}/facilityReports")
    public List<FacilityReport> getFacilityReportsByHouseId(@PathVariable Long id) {
        return housingService.getFacilityReportsByHouseId(id);
    }

    // GET list of FacilityReportDetails by FacilityReportID
    @GetMapping("/facilityReport/{id}/details")
    public List<FacilityReportDetail> getFacilityReportDetailsByReportId(@PathVariable Long id) {
        return housingService.getFacilityReportDetailsByReportId(id);
    }

    // POST new FacilityReport ✅
    @PostMapping("/facilityReports")
    public FacilityReport createFacilityReport(@RequestBody FacilityReportRequest reportDTO) {
        return housingService.createFacilityReport(reportDTO);
    }

    // POST new FacilityReportDetail ✅
    @PostMapping("/facilityReportDetail")
    public FacilityReportDetail createFacilityReportDetail(@RequestBody FacilityReportDetailRequest detailDTO) {
        return housingService.createFacilityReportDetail(detailDTO);
    }

    // PATCH update FacilityReportDetail (Modify Comment) ✅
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
