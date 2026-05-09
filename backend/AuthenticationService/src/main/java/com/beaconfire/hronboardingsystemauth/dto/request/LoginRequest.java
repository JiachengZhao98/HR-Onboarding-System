package com.beaconfire.hronboardingsystemauth.dto.request;

import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.NotNull;

@Getter
@Setter
public class LoginRequest {
    @NotNull(message = "Username or email is required")
    private String usernameOrEmail;
    @NotNull(message = "Password is required")
    private String password;
}
