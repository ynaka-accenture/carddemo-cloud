package com.accenture.carddemo.security;

import com.accenture.carddemo.domain.User;
import com.accenture.carddemo.repository.UserRepository;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Loads users from USRSEC (sec_user). SEC-USR-TYPE 'A' -> ROLE_ADMIN, else ROLE_USER.
 */
@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    public CustomUserDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String userId) throws UsernameNotFoundException {
        User u = userRepository.findById(userId)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + userId));
        String role = "A".equalsIgnoreCase(u.getUserType()) ? "ROLE_ADMIN" : "ROLE_USER";
        return org.springframework.security.core.userdetails.User
                .withUsername(u.getUserId())
                .password(u.getPasswordHash())
                .authorities(List.of(new SimpleGrantedAuthority(role)))
                .build();
    }
}
