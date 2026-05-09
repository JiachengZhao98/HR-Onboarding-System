package com.beaconfire.hronboardingsystemauth.service.serviceImpl;

import com.beaconfire.hronboardingsystemauth.dto.request.LoginRequest;
import com.beaconfire.hronboardingsystemauth.dto.request.RegisterRequest;
import com.beaconfire.hronboardingsystemauth.entity.RegistrationToken;
import com.beaconfire.hronboardingsystemauth.entity.Role;
import com.beaconfire.hronboardingsystemauth.entity.User;
import com.beaconfire.hronboardingsystemauth.entity.UserRole;
import com.beaconfire.hronboardingsystemauth.exception.InvalidCredentialsException;
import com.beaconfire.hronboardingsystemauth.repository.RegistrationTokenRepository;
import com.beaconfire.hronboardingsystemauth.repository.RoleRepository;
import com.beaconfire.hronboardingsystemauth.repository.UserRepository;
import com.beaconfire.hronboardingsystemauth.repository.UserRoleRepository;
import com.beaconfire.hronboardingsystemauth.security.JwtUtil;
import com.beaconfire.hronboardingsystemauth.security.UserDetailsImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;

@ExtendWith(MockitoExtension.class)
class AuthServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private RoleRepository roleRepository;

    @Mock
    private UserRoleRepository userRoleRepository;

    @Mock
    private RegistrationTokenRepository registrationTokenRepository;

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtUtil jwtUtil;

    @InjectMocks
    private AuthServiceImpl authService;

    private LoginRequest loginRequest;
    private RegisterRequest registerRequest;
    private RegistrationToken registrationToken;

    @BeforeEach
    void setUp() {
        loginRequest = new LoginRequest();
        loginRequest.setUsernameOrEmail("testUser");
        loginRequest.setPassword("testPass");

        registerRequest = RegisterRequest.builder()
                .token("someToken")
                .username("newUser")
                .password("password123")
                .email("newUser@test.com")
                .build();

        registrationToken = RegistrationToken.builder()
                .token("someToken")
                .email("newUser@test.com")
                .expirationDate(LocalDateTime.now().plusDays(1))
                .build();
    }

    @Test
    void testLoginSuccess() {
        // 1) Create a mock or real UserDetailsImpl
        UserDetailsImpl userDetails = UserDetailsImpl.builder()
                .username("testUser")
                .build();

        // 2) We simulate a successful authentication result
        UsernamePasswordAuthenticationToken authResult =
                new UsernamePasswordAuthenticationToken(
                        userDetails,  // The principal
                        null,
                        userDetails.getAuthorities() // Possibly empty
                );

        // 3) Mock the AuthenticationManager so that ANY attempt to authenticate returns our authResult
        Mockito.when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(authResult);

        // 4) Also mock the JwtUtil to return a fake token
        Mockito.when(jwtUtil.createToken(userDetails))
                .thenReturn("mocked-jwt-token");

        // 5) Act: call the service
        String jwt = authService.login(loginRequest);

        // 6) Assert
        assertNotNull(jwt);
        assertEquals("mocked-jwt-token", jwt);
    }


    @Test
    void testLoginFail() {
        Mockito.when(authenticationManager.authenticate(any()))
                .thenThrow(new BadCredentialsException("Bad credentials"));

        assertThrows(InvalidCredentialsException.class,
                () -> authService.login(loginRequest));
    }

    @Test
    void testRegisterSuccess() {
        // Mock the registration token existing and valid
        Mockito.when(registrationTokenRepository.findByToken("someToken"))
                .thenReturn(Optional.of(registrationToken));

        // The user is NOT in the DB
        Mockito.when(userRepository.findByUsername("newUser"))
                .thenReturn(Optional.empty());
        Mockito.when(userRepository.findByEmail("newUser@test.com"))
                .thenReturn(Optional.empty());

        // Stub out saving the user
        User savedUser = User.builder()
                .username("newUser")
                .email("newUser@test.com")
                .password("encodedPassword")
                .build();

        Mockito.when(passwordEncoder.encode("password123"))
                .thenReturn("encodedPassword");

        Mockito.when(userRepository.save(any(User.class)))
                .thenReturn(savedUser);

        // Stub out the role
        Role employeeRole = Role.builder().roleName("EMPLOYEE").build();
        Mockito.when(roleRepository.findByRoleName("EMPLOYEE"))
                .thenReturn(employeeRole);

        // Stub out saving userRole
        Mockito.when(userRoleRepository.save(any(UserRole.class)))
                .thenReturn(new UserRole());

        // Now mock the authentication step:
        UserDetailsImpl userDetails = UserDetailsImpl.builder()
                .username("newUser")
                .password("encodedPassword")
                .build();

        // We create an auth result that has principal = userDetails
        UsernamePasswordAuthenticationToken authResult =
                new UsernamePasswordAuthenticationToken(
                        userDetails,
                        null,
                        userDetails.getAuthorities()
                );

        Mockito.when(authenticationManager.authenticate(any()))
                .thenReturn(authResult);

        Mockito.when(jwtUtil.createToken(userDetails))
                .thenReturn("mocked-jwt-token");

        // Finally, call the method
        String resultToken = authService.register(registerRequest);
        assertEquals("mocked-jwt-token", resultToken);
    }

    @Test
    void testRegisterInvalidToken() {
        Mockito.when(registrationTokenRepository.findByToken("someToken"))
                .thenReturn(Optional.empty());

        assertThrows(InvalidCredentialsException.class,
                () -> authService.register(registerRequest));
    }

    @Test
    void testRegisterTokenExpired() {
        // A token that expired yesterday
        registrationToken.setExpirationDate(LocalDateTime.now().minusDays(1));

        Mockito.when(registrationTokenRepository.findByToken("someToken"))
                .thenReturn(Optional.of(registrationToken));

        assertThrows(InvalidCredentialsException.class,
                () -> authService.register(registerRequest));
    }

    @Test
    void testRegisterEmailMismatch() {
        // The token’s email is newUser@test.com
        // The register request email is changed here to mismatch
        registerRequest.setEmail("mismatch@test.com");

        Mockito.when(registrationTokenRepository.findByToken("someToken"))
                .thenReturn(Optional.of(registrationToken));

        assertThrows(InvalidCredentialsException.class,
                () -> authService.register(registerRequest));
    }
}
