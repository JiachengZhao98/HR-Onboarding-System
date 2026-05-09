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
import com.beaconfire.hronboardingsystemauth.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final UserRoleRepository userRoleRepository;
    private final RegistrationTokenRepository registrationTokenRepository;
    private final AuthenticationManager authenticationManager;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    @Autowired
    public AuthServiceImpl(UserRepository userRepository,
                           RoleRepository roleRepository,
                           UserRoleRepository userRoleRepository,
                           RegistrationTokenRepository registrationTokenRepository,
                           AuthenticationManager authenticationManager,
                           PasswordEncoder passwordEncoder,
                           JwtUtil jwtUtil) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.userRoleRepository = userRoleRepository;
        this.registrationTokenRepository = registrationTokenRepository;
        this.authenticationManager = authenticationManager;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    @Override
    public String login(LoginRequest loginRequest) {
        Authentication authentication;
        try {
            authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            loginRequest.getUsernameOrEmail(),
                            loginRequest.getPassword()
                    )
            );
        } catch (AuthenticationException e) {
            throw new InvalidCredentialsException("Incorrect credentials, please try again.");
        }

        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal(); //getPrincipal() returns the user object

        return jwtUtil.createToken(userDetails);
    }

    @Override
    public String register(RegisterRequest registerRequest) {
        String token = registerRequest.getToken();
        Optional<RegistrationToken> registrationTokenOptional = registrationTokenRepository.findByToken(token);
        if(!registrationTokenOptional.isPresent()){
            throw new InvalidCredentialsException("Invalid token");
        }

        RegistrationToken rt = registrationTokenOptional.get();
        if(LocalDateTime.now().isAfter(rt.getExpirationDate())){
            throw new InvalidCredentialsException("Token has expired");
        }
        if(!rt.getEmail().equalsIgnoreCase(registerRequest.getEmail())){
            throw new InvalidCredentialsException("Email mismatch");
        }

        if(userRepository.findByUsername(registerRequest.getUsername()).isPresent()){
            throw new InvalidCredentialsException("Username is already used");
        }
        if(userRepository.findByEmail(registerRequest.getEmail()).isPresent()){
            throw new InvalidCredentialsException("Email is already used");
        }

        User user = User.builder()
                .username(registerRequest.getUsername())
                .email(registerRequest.getEmail())
                .password(passwordEncoder.encode(registerRequest.getPassword()))
                .createDate(LocalDateTime.now())
                .lastModificationDate(LocalDateTime.now())
                .activeFlag(false)
                .build();

        user = userRepository.save(user);

        // By default, new user has "Employee" role (for example)
        Role employeeRole = roleRepository.findByRoleName("EMPLOYEE");
        if (employeeRole == null) {
            // create if not exist
            employeeRole = Role.builder()
                    .roleName("EMPLOYEE")
                    .roleDescription("Default Employee Role")
                    .createDate(LocalDateTime.now())
                    .lastModificationDate(LocalDateTime.now())
                    .build();
            employeeRole = roleRepository.save(employeeRole);
        }

        UserRole userRole = UserRole.builder()
                .user(user)
                .role(employeeRole)
                .activeFlag(false)
                .createDate(LocalDateTime.now())
                .build();
        userRoleRepository.save(userRole);

        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setUsernameOrEmail(user.getUsername());
        loginRequest.setPassword(user.getPassword());

        return login(loginRequest);
    }

    @Override
    public String updateStatus(Long userId) {
        Optional<User> userOptional = userRepository.findByUserId(userId);
        if(!userOptional.isPresent()){
            throw new InvalidCredentialsException("User does not exist");
        }

        User user = userOptional.get();
        user.setActiveFlag(true);
        user.setLastModificationDate(LocalDateTime.now());
        userRepository.save(user);

        List<UserRole> userRoles = userRoleRepository.findUserRolesByUser(user);
        for(UserRole ur : userRoles){
            ur.setActiveFlag(true);
            userRoleRepository.save(ur);
        }
        return "Successfully updated the active status";
    }

    @Override
    public String getEmailByUserId(Long userId) {
        Optional<User> userOptional = userRepository.findByUserId(userId);
        if(!userOptional.isPresent()){
            throw new InvalidCredentialsException("User does not exist");
        }

        return userOptional.get().getEmail();
    }
}
