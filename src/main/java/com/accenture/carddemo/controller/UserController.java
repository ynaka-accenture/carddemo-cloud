package com.accenture.carddemo.controller;

import com.accenture.carddemo.dto.UserDtos.UserCreateRequest;
import com.accenture.carddemo.dto.UserDtos.UserUpdateRequest;
import com.accenture.carddemo.dto.UserDtos.UserView;
import com.accenture.carddemo.service.UserService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "User", description = "User admin (COUSR00C/01C/02C/03C) - admin only")
@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    public List<UserView> list() {
        return userService.list();
    }

    @GetMapping("/{userId}")
    public UserView view(@PathVariable String userId) {
        return userService.view(userId);
    }

    @ResponseStatus(HttpStatus.CREATED)
    @PostMapping
    public UserView create(@Valid @RequestBody UserCreateRequest request) {
        return userService.create(request);
    }

    @PutMapping("/{userId}")
    public UserView update(@PathVariable String userId,
                           @Valid @RequestBody UserUpdateRequest request) {
        return userService.update(userId, request);
    }

    @ResponseStatus(HttpStatus.NO_CONTENT)
    @DeleteMapping("/{userId}")
    public void delete(@PathVariable String userId) {
        userService.delete(userId);
    }
}
