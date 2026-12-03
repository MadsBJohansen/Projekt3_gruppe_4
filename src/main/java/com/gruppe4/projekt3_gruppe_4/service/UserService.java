package com.gruppe4.projekt3_gruppe_4.service;

import com.gruppe4.projekt3_gruppe_4.enums.Role;
import com.gruppe4.projekt3_gruppe_4.exceptions.UserException;
import com.gruppe4.projekt3_gruppe_4.model.Customer;
import com.gruppe4.projekt3_gruppe_4.model.User;
import com.gruppe4.projekt3_gruppe_4.repository.UserRepo;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserService {
    private final UserRepo userRepo;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public UserService(UserRepo userRepo) {
        this.userRepo = userRepo;
    }

    public String hashPassword(String rawpassword) {
        return encoder.encode(rawpassword);
    }

    public User login(String username, String password) {
        User user = userRepo.findByUsername(username);
        if (user != null && user.isActive() && encoder.matches(password, user.getPasswordHash())) {
            return user;
        }
        return null;
    }

    public List<User> findAllUsers() {
        return userRepo.findAllUsers();
    }

    public List<User> findAllUsersByRole(Role role) {
        return userRepo.findAllUsersByRole(role);
    }

    public User findUserById(int id) {
        return userRepo.findUserById(id);
    }

    public void createUser(User user, String rawPassword) {
        if (user.getUsername() == null || user.getUsername().isBlank() ||
                rawPassword == null || rawPassword.isBlank()) {
            throw new UserException("Username and password are required");
        }
        if (userRepo.findByUsername(user.getUsername()) != null) {
            throw new UserException("Username already exists");
        }
        user.setPasswordHash(hashPassword(rawPassword));
        userRepo.saveUser(user);
    }

    public void updateUser(User user) {
        userRepo.updateUser(user);
    }

    public void deactivateUser(int userId) {
        userRepo.updateActiveStatus(userId, false);
    }

    public void activateUser(int userId) {
        userRepo.updateActiveStatus(userId, true);
    }
}
