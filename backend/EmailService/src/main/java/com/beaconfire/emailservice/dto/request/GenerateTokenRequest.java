package com.beaconfire.emailservice.dto.request;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.NotNull;

@Getter
@Setter
@Builder
public class GenerateTokenRequest {
    @NotNull(message = "Please provide the email")
    private String email;
    @NotNull(message = "Please specify the create person")
    private String createdBy;
}
