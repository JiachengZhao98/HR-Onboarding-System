package com.beaconfire.emailservice.dto.request;

import lombok.Data;

import javax.validation.constraints.Email;
import javax.validation.constraints.NotNull;

@Data
public class SentRegisterTokenRequest {

    @NotNull(message = "Please provide the recipient email")
    @Email(message = "Please provide a valid email")
    private String recipientEmail;

//    @NotNull(message = "Please specify the create person")
//    private String createdBy;
}