package com.beaconfire.hronboardingsystemauth.security;

import com.beaconfire.hronboardingsystemauth.exception.InvalidCredentialsException;
import com.beaconfire.hronboardingsystemauth.repository.UserRepository;
import io.jsonwebtoken.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class JwtUtil {
    @Value("${jwt.secret}")
    private String key;
    @Value("${jwt.expiration}")
    private Long jwtExpirationTime;
    private UserRepository userRepository;

    @Autowired
    public JwtUtil(UserRepository userRepository){
        this.userRepository = userRepository;
    }

    public String createToken(UserDetails userDetails) {
        //Claims is essentially a key-value pair, where the key is a string and the value is an object
        Claims claims = Jwts.claims().setSubject(userDetails.getUsername()); // user identifier

        Long userId = userRepository.findByUsername(userDetails.getUsername()).get().getUserId();
        claims.put("uid", userId);

        Boolean activeFlag = userRepository.findByUsername(userDetails.getUsername()).get().getActiveFlag();
        claims.put("active", activeFlag);

        List<String> roles = userDetails.getAuthorities()
                .stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toList());
        claims.put("authorities", roles);

        Date currentDate = new Date();
        Date expireDate = new Date(currentDate.getTime() + jwtExpirationTime);

        return Jwts.builder()
                .setClaims(claims)
                .setIssuedAt(currentDate)
                .setExpiration(expireDate)
                .signWith(SignatureAlgorithm.HS256, key) // algorithm and key to sign the token
                .compact();
    }

    public UserDetailsImpl resolveToken(String token) {
        if (!validateToken(token)) {
            return null;
        }

        Claims claims = Jwts
                .parser()
                .setSigningKey(key)
                .parseClaimsJws(token)
                .getBody();

        String username = claims.getSubject();
        List<String> roles = (List<String>) claims.get("authorities");
        List<GrantedAuthority> authorities = roles.stream()
                .map(SimpleGrantedAuthority::new)
                .collect(Collectors.toList());


        return UserDetailsImpl
                .builder()
                .username(username)
                .authorities(authorities)
                .build();
    }

    public boolean validateToken(String token){
        try {
            Jwts.parser().setSigningKey(key).parseClaimsJws(token);
            return true;
        } catch (SignatureException e) {
            throw new InvalidCredentialsException("Invalid JWT signature");
        } catch (MalformedJwtException e) {
            throw new InvalidCredentialsException("Invalid JWT token");
        } catch (ExpiredJwtException e) {
            throw new InvalidCredentialsException("JWT token is expired");
        } catch (UnsupportedJwtException e) {
            throw new InvalidCredentialsException("JWT token is unsupported");
        } catch (IllegalArgumentException e) {
            throw new InvalidCredentialsException("JWT claims string is empty");
        }
    }
}
