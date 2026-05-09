package com.beaconfire.hronboardingsystemauth.service.serviceImpl;

import com.beaconfire.hronboardingsystemauth.entity.RegistrationToken;
import com.beaconfire.hronboardingsystemauth.entity.User;
import com.beaconfire.hronboardingsystemauth.exception.InvalidCredentialsException;
import com.beaconfire.hronboardingsystemauth.exception.TokenNotExpiredException;
import com.beaconfire.hronboardingsystemauth.repository.RegistrationTokenRepository;
import com.beaconfire.hronboardingsystemauth.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.LocalDateTime;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;

@ExtendWith(MockitoExtension.class)
class TokenServiceImplTest {

    @Mock
    private RegistrationTokenRepository tokenRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private TokenServiceImpl tokenService;

    private User creator;
    private RegistrationToken existingToken;

    @BeforeEach
    void setUp() {
        creator = User.builder()
                .username("hrUser")
                .userId(100L)
                .build();

        existingToken = RegistrationToken.builder()
                .token("existingToken")
                .email("test@example.com")
                .expirationDate(LocalDateTime.now().plusHours(5)) // still valid
                .createByUser(creator)
                .build();

        org.springframework.test.util.ReflectionTestUtils.setField(tokenService,
                "tokenValidHours", 3);
    }

    @Test
    void testGenerateRegistrationTokenSuccess() {
        // There's no existing valid token, or the existing one is expired
        // So let's pretend there's no existing token.
        Mockito.when(tokenRepository.findByEmail("test@example.com"))
                .thenReturn(Optional.empty());

        Mockito.when(userRepository.findByUsername("hrUser"))
                .thenReturn(Optional.of(creator));

        // Stub tokenRepository.save(...) to return a new token
        Mockito.when(tokenRepository.save(any(RegistrationToken.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        RegistrationToken token = tokenService.generateRegistrationToken("test@example.com", "hrUser");
        assertNotNull(token);
        assertNotNull(token.getToken());
        assertEquals("test@example.com", token.getEmail());
        assertEquals(creator, token.getCreateByUser());
    }

    @Test
    void testGenerateRegistrationTokenTokenNotExpired() {
        // The existing token for "test@example.com" is not expired
        Mockito.when(tokenRepository.findByEmail("test@example.com"))
                .thenReturn(Optional.of(existingToken));

        assertThrows(TokenNotExpiredException.class, () ->
                tokenService.generateRegistrationToken("test@example.com", "hrUser")
        );
    }

    @Test
    void testGenerateRegistrationTokenCreatorNotFound() {
        // No existing token
        Mockito.when(tokenRepository.findByEmail("test@example.com"))
                .thenReturn(Optional.empty());

        // userRepository can't find "hrUser"
        Mockito.when(userRepository.findByUsername("hrUser"))
                .thenReturn(Optional.empty());

        // We expect an InvalidCredentialsException
        assertThrows(InvalidCredentialsException.class, () ->
                tokenService.generateRegistrationToken("test@example.com", "hrUser")
        );
    }
}
