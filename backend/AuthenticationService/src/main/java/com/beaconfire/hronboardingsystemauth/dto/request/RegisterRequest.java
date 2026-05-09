package com.beaconfire.hronboardingsystemauth.dto.request;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.Email;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

@Getter
@Setter
@Builder
public class RegisterRequest {
    @NotNull(message = "Not valid registration")
    private String token;
    @NotNull(message = "Username is required")
    private String username;
    @NotNull(message = "Password is required")
    @Size(min = 8, message = "Password must contain at least 8 characters")
    private String password;
    @NotNull(message = "Email is required")
    @Email(message = "Please use a valid email")
    private String email;
}
