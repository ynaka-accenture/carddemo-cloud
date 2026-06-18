package com.accenture.carddemo.service;

import com.accenture.carddemo.domain.User;
import com.accenture.carddemo.dto.AuthDtos.LoginRequest;
import com.accenture.carddemo.dto.AuthDtos.LoginResponse;
import com.accenture.carddemo.exception.ResourceNotFoundException;
import com.accenture.carddemo.repository.UserRepository;
import com.accenture.carddemo.security.JwtTokenProvider;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Service;

/** Sign-on service (COSGN00C equivalent). */
@Service
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider tokenProvider;
    private final UserRepository userRepository;

    public AuthService(AuthenticationManager authenticationManager,
                       JwtTokenProvider tokenProvider,
                       UserRepository userRepository) {
        this.authenticationManager = authenticationManager;
        this.tokenProvider = tokenProvider;
        this.userRepository = userRepository;
    }

    public LoginResponse login(LoginRequest req) {
        // Validate credentials (throws on bad password).
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(req.userId(), req.password()));

        User user = userRepository.findById(req.userId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + req.userId()));
        String role = "A".equalsIgnoreCase(user.getUserType()) ? "ROLE_ADMIN" : "ROLE_USER";
        String token = tokenProvider.generateToken(user.getUserId(), role);

        return new LoginResponse(token, user.getUserId(), user.getFirstName(),
                user.getLastName(), user.getUserType(), tokenProvider.getValiditySeconds());
    }
}
