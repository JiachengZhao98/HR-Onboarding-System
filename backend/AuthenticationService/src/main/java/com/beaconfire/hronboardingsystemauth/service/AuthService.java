package com.beaconfire.hronboardingsystemauth.service;

import com.beaconfire.hronboardingsystemauth.dto.request.LoginRequest;
import com.beaconfire.hronboardingsystemauth.dto.request.RegisterRequest;

public interface AuthService {
    String login(LoginRequest loginRequest);
    String register(RegisterRequest registerRequest);
    String updateStatus(Long userId);
    String getEmailByUserId(Long userId);
}
