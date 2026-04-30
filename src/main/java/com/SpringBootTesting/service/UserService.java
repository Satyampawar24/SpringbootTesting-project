package com.SpringBootTesting.service;

import com.SpringBootTesting.entity.User;
import com.SpringBootTesting.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    @Autowired
    private UserRepository repo;

    // Register new user
    public User register(User user) {
        // Basic validation
        if (user.getUsername() == null || user.getUsername().isEmpty()) {
            return null; // or handle simply
        }

        // check duplicate username
        if (repo.findByUsername(user.getUsername()) != null) {
            return null;
        }

        return repo.save(user);
    }

    // Login
    public User login(String username, String password) {
        User user = repo.findByUsername(username);

        if (user == null) {
            return null;  // user not found
        }

        if (!user.getPassword().equals(password)) {
            return null;  // incorrect password
        }

        return user; // success
    }
}