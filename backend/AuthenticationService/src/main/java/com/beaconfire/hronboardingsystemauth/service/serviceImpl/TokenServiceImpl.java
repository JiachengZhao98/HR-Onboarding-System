package com.beaconfire.hronboardingsystemauth.service.serviceImpl;

import com.beaconfire.hronboardingsystemauth.entity.User;
import com.beaconfire.hronboardingsystemauth.exception.InvalidCredentialsException;
import com.beaconfire.hronboardingsystemauth.exception.TokenNotExpiredException;
import com.beaconfire.hronboardingsystemauth.service.TokenService;
import com.beaconfire.hronboardingsystemauth.entity.RegistrationToken;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import com.beaconfire.hronboardingsystemauth.repository.RegistrationTokenRepository;
import com.beaconfire.hronboardingsystemauth.repository.UserRepository;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

@Service
public class TokenServiceImpl implements TokenService {

    @Value("${app.registration.token.expiration.hours}")
    private Integer tokenValidHours;
    private final RegistrationTokenRepository tokenRepository;
    private final UserRepository userRepository;

    @Autowired
    public TokenServiceImpl(RegistrationTokenRepository tokenRepository,
                            UserRepository userRepository){
        this.tokenRepository = tokenRepository;
        this.userRepository = userRepository;
    }

    @Override
    public RegistrationToken generateRegistrationToken(String email, String createdBy) {
        Optional<RegistrationToken> tokenOptional = tokenRepository.findFirstByEmail(email);
        if(tokenOptional.isPresent() && tokenOptional.get().getExpirationDate().isAfter(LocalDateTime.now())){
            throw new TokenNotExpiredException("Token is not expired, please do not regenerate");
        }

        String tokenValue = UUID.randomUUID().toString();
        LocalDateTime expiration = LocalDateTime.now().plusHours(tokenValidHours);
        Optional<User> createdUser = userRepository.findByUsername(createdBy);
        if(!createdUser.isPresent()){
            throw new InvalidCredentialsException("The creator does not exist");
        }

        RegistrationToken token = RegistrationToken.builder()
                .token(tokenValue)
                .email(email)
                .expirationDate(expiration)
                .createByUser(createdUser.get())
                .build();

        return tokenRepository.save(token);
    }

    @Override
    public String getEmailByToken(String token) {
        Optional<RegistrationToken> tokenOptional = tokenRepository.findByToken(token);
        if(!tokenOptional.isPresent()){
            throw new TokenNotExpiredException("Token does not exist, please check your registration email");
        }

        return tokenOptional.get().getEmail();
    }
}
