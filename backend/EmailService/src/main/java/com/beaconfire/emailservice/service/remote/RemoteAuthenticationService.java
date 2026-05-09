package com.beaconfire.emailservice.service.remote;

import com.beaconfire.emailservice.dto.request.GenerateTokenRequest;
import com.beaconfire.emailservice.model.applicationService.ApplicationWorkflow;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

@FeignClient(name = "authentication-service", url = "http://localhost:9005")
public interface RemoteAuthenticationService {

    @PostMapping("/generate-token")
    ResponseEntity<String> generateToken(@RequestHeader("Authorization") String token, @Valid @RequestBody GenerateTokenRequest generateTokenRequest);

}
