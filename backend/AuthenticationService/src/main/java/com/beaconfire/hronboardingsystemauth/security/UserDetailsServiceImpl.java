package com.beaconfire.hronboardingsystemauth.security;

import com.beaconfire.hronboardingsystemauth.entity.User;
import com.beaconfire.hronboardingsystemauth.entity.UserRole;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import com.beaconfire.hronboardingsystemauth.repository.UserRepository;
import com.beaconfire.hronboardingsystemauth.repository.UserRoleRepository;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class UserDetailsServiceImpl implements UserDetailsService {

    private final UserRoleRepository userRoleRepository;
    private final UserRepository userRepository;

    @Autowired
    public UserDetailsServiceImpl(UserRoleRepository userRoleRepository,
                                  UserRepository userRepository){
        this.userRoleRepository = userRoleRepository;
        this.userRepository = userRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String usernameOrEmail) throws UsernameNotFoundException {
        Optional<User> userOptional = userRepository.findByUsername(usernameOrEmail);
        if(!userOptional.isPresent()){
            userOptional = userRepository.findByEmail(usernameOrEmail);
            if(!userOptional.isPresent()){
                throw new UsernameNotFoundException("User not found");
            }
        }

        return UserDetailsImpl.builder()
                .username(userOptional.get().getUsername())
                .password(userOptional.get().getPassword())
                .authorities(getAuthoritiesFromUser(userOptional.get()))
                .build();
    }

    private List<GrantedAuthority> getAuthoritiesFromUser(User user){
        List<UserRole> userRoles = userRoleRepository.findUserRolesByUser(user);

        return userRoles.stream()
                .map(userRole -> userRole.getRole().getRoleName())
                .map(SimpleGrantedAuthority::new)
                .collect(Collectors.toList());
    }
}
