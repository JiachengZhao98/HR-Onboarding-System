package com.beaconfire.hronboardingsystemauth.dto.request;

import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.NotNull;

@Getter
@Setter
public class GenerateTokenRequest {
    @NotNull(message = "Please provide the email")
    private String email;
    @NotNull(message = "Please specify the create person")
    private String createdBy;
}
