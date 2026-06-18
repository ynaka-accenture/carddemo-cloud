package com.accenture.carddemo.dto;

import com.accenture.carddemo.domain.User;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** DTOs for user admin (COUSR00C/01C/02C/03C). */
public final class UserDtos {

    private UserDtos() {}

    public record UserView(String userId, String firstName, String lastName, String userType) {
        public static UserView from(User u) {
            return new UserView(u.getUserId(), u.getFirstName(), u.getLastName(), u.getUserType());
        }
    }

    public record UserCreateRequest(
            @NotBlank @Size(max = 8) String userId,
            @NotBlank @Size(max = 20) String firstName,
            @NotBlank @Size(max = 20) String lastName,
            @NotBlank @Size(min = 8) String password,
            @NotBlank @Pattern(regexp = "[AU]") String userType) {
    }

    public record UserUpdateRequest(
            @NotBlank @Size(max = 20) String firstName,
            @NotBlank @Size(max = 20) String lastName,
            @Size(min = 8) String password,
            @NotBlank @Pattern(regexp = "[AU]") String userType) {
    }
}
