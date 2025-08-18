package com.milou.service;

import com.milou.model.User;
import com.milou.repo.UserRepository;

import java.util.Objects;

public class AuthService {
    private final UserRepository userRepo = new UserRepository();

    public String normalizeEmail(String input) {
        String e = input.trim().toLowerCase();
        if (!e.contains("@"))
            e = e + "@milou.com";
        return e;
    }

    public User signup(String name, String emailRaw, String password) {
        String email = normalizeEmail(emailRaw);
        if (password == null || password.length() < 8) {
            throw new AppException("Password must be at least 8 characters.");
        }
        if (userRepo.findByEmail(email) != null) {
            throw new AppException("This email is already taken.");
        }
        String hash = hash(password);
        return userRepo.save(new User(name, email, hash));
    }

    public User login(String emailRaw, String password) {
        String email = normalizeEmail(emailRaw);
        User u = userRepo.findByEmail(email);
        if (u == null || !Objects.equals(u.getPasswordHash(), hash(password))) {
            throw new AppException("Invalid email or password.");
        }
        return u;
    }

    private String hash(String s) {
        return Integer.toHexString(Objects.hash(s));
    }
}
