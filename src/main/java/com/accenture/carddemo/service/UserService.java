package com.accenture.carddemo.service;

import com.accenture.carddemo.domain.User;
import com.accenture.carddemo.dto.UserDtos.UserCreateRequest;
import com.accenture.carddemo.dto.UserDtos.UserUpdateRequest;
import com.accenture.carddemo.dto.UserDtos.UserView;
import com.accenture.carddemo.exception.BusinessException;
import com.accenture.carddemo.exception.ResourceNotFoundException;
import com.accenture.carddemo.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** User administration (COUSR00C list / 01C add / 02C update / 03C delete). */
@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public List<UserView> list() {
        return userRepository.findAll().stream().map(UserView::from).toList();
    }

    @Transactional(readOnly = true)
    public UserView view(String userId) {
        return UserView.from(getOrThrow(userId));
    }

    @Transactional
    public UserView create(UserCreateRequest req) {
        if (userRepository.existsById(req.userId())) {
            throw new BusinessException("User already exists: " + req.userId());
        }
        User u = User.builder()
                .userId(req.userId())
                .firstName(req.firstName())
                .lastName(req.lastName())
                .passwordHash(passwordEncoder.encode(req.password()))
                .userType(req.userType())
                .build();
        return UserView.from(userRepository.save(u));
    }

    @Transactional
    public UserView update(String userId, UserUpdateRequest req) {
        User u = getOrThrow(userId);
        u.setFirstName(req.firstName());
        u.setLastName(req.lastName());
        u.setUserType(req.userType());
        if (req.password() != null && !req.password().isBlank()) {
            u.setPasswordHash(passwordEncoder.encode(req.password()));
        }
        return UserView.from(userRepository.save(u));
    }

    @Transactional
    public void delete(String userId) {
        if (!userRepository.existsById(userId)) {
            throw new ResourceNotFoundException("User not found: " + userId);
        }
        userRepository.deleteById(userId);
    }

    private User getOrThrow(String userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + userId));
    }
}
