package com.accenture.carddemo.domain;

import jakarta.persistence.*;
import lombok.*;

/**
 * Security user. Source: USRSEC / copybook CSUSR01Y (SEC-USER-DATA).
 *
 * <p>Note: the legacy 8-char clear-text password (SEC-USR-PWD) is modernized
 * to a BCrypt hash stored in {@code password_hash}.</p>
 */
@Entity
@Table(name = "sec_user")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class User {

    /** SEC-USR-ID PIC X(08). */
    @Id
    @Column(name = "user_id", length = 8)
    private String userId;

    /** SEC-USR-FNAME PIC X(20). */
    @Column(name = "first_name", length = 20)
    private String firstName;

    /** SEC-USR-LNAME PIC X(20). */
    @Column(name = "last_name", length = 20)
    private String lastName;

    /** BCrypt hash of SEC-USR-PWD PIC X(08). */
    @Column(name = "password_hash", nullable = false)
    private String passwordHash;

    /** SEC-USR-TYPE PIC X(01). 'A' = admin, 'U' = regular user. */
    @Column(name = "user_type", length = 1, nullable = false)
    private String userType;
}
