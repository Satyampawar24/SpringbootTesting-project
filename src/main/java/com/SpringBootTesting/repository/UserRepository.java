package com.SpringBootTesting.repository;

import com.SpringBootTesting.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {

    // For login validation
    User findByUsername(String username);
}