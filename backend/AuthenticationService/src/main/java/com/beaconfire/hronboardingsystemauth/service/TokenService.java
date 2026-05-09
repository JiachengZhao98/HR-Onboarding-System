package com.beaconfire.hronboardingsystemauth.service;

import com.beaconfire.hronboardingsystemauth.entity.RegistrationToken;

public interface TokenService {
    RegistrationToken generateRegistrationToken(String email, String createdBy);
    String getEmailByToken(String token);
}
