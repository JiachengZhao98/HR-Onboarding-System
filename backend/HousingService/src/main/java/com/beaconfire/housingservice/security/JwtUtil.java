package com.beaconfire.housingservice.security;

import com.beaconfire.housingservice.security.UserDetailsImpl;
import com.beaconfire.exception.InvalidCredentialsException;
import io.jsonwebtoken.*;
import lombok.Getter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class JwtUtil {
    @Value("${jwt.secret}")
    @Getter
    private String key;

    public UserDetailsImpl resolveToken(String token) {
//        if (!validateToken(token)) {
//            return null;
//        }

        if (token.startsWith("Bearer ")) {
            token = token.substring(7);
        }

        Claims claims = Jwts
                .parser()
                .setSigningKey(key)
                .parseClaimsJws(token)
                .getBody();

        Long id = claims.get("uid", Long.class);
        String username = claims.getSubject();
        List<String> roles = (List<String>) claims.get("authorities");
        List<GrantedAuthority> authorities = roles.stream()
                .map(SimpleGrantedAuthority::new)
                .collect(Collectors.toList());


        return UserDetailsImpl
                .builder()
                .id(id)
                .username(username)
                .authorities(authorities)
                .build();
    }

    // Validate the token: returns true if token is valid, false otherwise
    public boolean validateToken(String token) {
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
