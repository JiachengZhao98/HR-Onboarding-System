package com.beaconfire.applicationservice.domain.request;

import lombok.Data;

@Data
public class UpdateAppStatusRequest {
    private String status;
    private String comment = null;
}
