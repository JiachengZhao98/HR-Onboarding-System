package com.beaconfire.hronboardingsystemauth.dto.response;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class AuthResponse {
    private String message;
    private String token;
}
