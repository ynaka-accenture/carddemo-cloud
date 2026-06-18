package com.accenture.carddemo.repository;

import com.accenture.carddemo.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, String> {
}
