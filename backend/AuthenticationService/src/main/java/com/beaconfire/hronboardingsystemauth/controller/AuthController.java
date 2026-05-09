package com.beaconfire.hronboardingsystemauth.controller;

import com.beaconfire.hronboardingsystemauth.dto.request.GenerateTokenRequest;
import com.beaconfire.hronboardingsystemauth.dto.request.LoginRequest;
import com.beaconfire.hronboardingsystemauth.dto.request.RegisterRequest;
import com.beaconfire.hronboardingsystemauth.dto.response.AuthResponse;
import com.beaconfire.hronboardingsystemauth.security.JwtUtil;
import com.beaconfire.hronboardingsystemauth.security.UserDetailsImpl;
import com.beaconfire.hronboardingsystemauth.service.AuthService;
import com.beaconfire.hronboardingsystemauth.service.TokenService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

@RestController
@Tag(
        name = "Authentication APIs"
)
public class AuthController {

    private final AuthService authService;
    private final TokenService tokenService;
    private final JwtUtil jwtUtil;

    @Autowired
    public AuthController(AuthService authService,
                          TokenService tokenService,
                          JwtUtil jwtUtil){
        this.authService = authService;
        this.tokenService = tokenService;
        this.jwtUtil = jwtUtil;
    }

    @Operation(
            summary = "Generate Token API",
            description = "Used for generating registration tokens"
    )
    @ApiResponse(
            responseCode = "200",
            description = "HTTP Status 200 SUCCESS"
    )
    @PostMapping("/generate-token")
    @PreAuthorize("hasAuthority('HR')")
    @SecurityRequirement(name="Bearer Authentication")
    public ResponseEntity<String> generateToken(@Valid @RequestBody GenerateTokenRequest generateTokenRequest){
        String email = generateTokenRequest.getEmail();
        String createdBy = generateTokenRequest.getCreatedBy();

        String token = tokenService.generateRegistrationToken(email, createdBy).getToken();
        return ResponseEntity.ok(token);
    }

    @Operation(
            summary = "Login API",
            description = "Used for logging in and getting JWT tokens"
    )
    @ApiResponse(
            responseCode = "200",
            description = "HTTP Status 200 SUCCESS"
    )
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest loginRequest){
        String jwtToken = authService.login(loginRequest);

        AuthResponse authResponse = AuthResponse.builder()
                .message("Successfully authenticated")
                .token(jwtToken)
                .build();
        return ResponseEntity.ok(authResponse);
    }

    @Operation(
            summary = "Register API",
            description = "Used for registering then logging in"
    )
    @ApiResponse(
            responseCode = "201",
            description = "HTTP Status 201 CREATED"
    )
    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest registerRequest){
        String jwtToken = authService.register(registerRequest);

        AuthResponse authResponse = AuthResponse.builder()
                .message("Successfully registered")
                .token(jwtToken)
                .build();
        return ResponseEntity.status(HttpStatus.CREATED).body(authResponse);
    }

    @Operation(
            summary = "Validate API",
            description = "Used for validating JWT tokens"
    )
    @ApiResponse(
            responseCode = "200",
            description = "HTTP Status 200 SUCCESS"
    )
    @GetMapping("/validate")
    public ResponseEntity<UserDetailsImpl> validateJwtToken(@RequestParam(name = "token") String jwtToken){
        UserDetailsImpl userDetails = jwtUtil.resolveToken(jwtToken);

        return ResponseEntity.ok(userDetails);
    }

    @Operation(
            summary = "Get Email API",
            description = "Used for fetching email address from the token"
    )
    @ApiResponse(
            responseCode = "200",
            description = "HTTP Status 200 SUCCESS"
    )
    @GetMapping("/getemail")
    public ResponseEntity<String> getEmailByToken(@RequestParam(name = "token") String token){
        String email = tokenService.getEmailByToken(token);

        return ResponseEntity.ok(email);
    }

    @Operation(
            summary = "Get Email API",
            description = "Used for fetching email address by user ID"
    )
    @ApiResponse(
            responseCode = "200",
            description = "HTTP Status 200 SUCCESS"
    )
    @GetMapping("/getemailbyid")
    public ResponseEntity<String> getEmailById(@RequestParam(name = "userId") Long userId){
        String email = authService.getEmailByUserId(userId);

        return ResponseEntity.ok(email);
    }

    @Operation(
            summary = "Update the active status",
            description = "Used for updating the active status of an employee"
    )
    @ApiResponse(
            responseCode = "200",
            description = "HTTP Status 200 SUCCESS"
    )
    @PatchMapping("/update-status")
    public ResponseEntity<String> updateStatus(@RequestParam(name = "userId") Long userId){
        return ResponseEntity.ok(authService.updateStatus(userId));
    }
}
