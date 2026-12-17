package com.gruppe4.projekt3_gruppe_4.service;

import com.gruppe4.projekt3_gruppe_4.exceptions.UserException;
import com.gruppe4.projekt3_gruppe_4.model.User;
import com.gruppe4.projekt3_gruppe_4.repository.UserRepo;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserService {
    private final UserRepo userRepo;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    // Ansvarlig: GC
    public UserService(UserRepo userRepo) {
        this.userRepo = userRepo;
    }

    // Ansvarlig: GC
    public String hashPassword(String rawpassword) {
        return encoder.encode(rawpassword);
    }

    // The password is compared with the saved hash, since the password itself is never saved.
    // Returns null if the username or password is wrong or the user is deactivated.
    // Ansvarlig: GC
    public User login(String username, String password) {
        User user = userRepo.findByUsername(username);
        if (user != null && user.isActive() && encoder.matches(password, user.getPasswordHash())) {
            return user;
        }
        return null;
    }

    // Ansvarlig: GC
    public List<User> findAllUsers() {
        return userRepo.findAllUsers();
    }


    // Ansvarlig: GC
    public User findUserById(int id) {
        return userRepo.findUserById(id);
    }

    // Ansvarlige: GC, AA
    public void createUser(User user, String rawPassword) {
        if (user.getUsername() == null || user.getUsername().isBlank() ||
                rawPassword == null || rawPassword.isBlank()) {
            throw new UserException("Username and password are required");
        }
        if (user.getRole() == null) {
            throw new UserException("A role must be chosen");
        }
        if (userRepo.findByUsername(user.getUsername()) != null) {
            throw new UserException("Username already exists");
        }
        user.setPasswordHash(hashPassword(rawPassword));
        try {
            userRepo.saveUser(user);
        } catch (DuplicateKeyException e) {
            throw new UserException("Username already exists", e);
        } catch (DataIntegrityViolationException e) {
            throw new UserException("Check the user details.", e);
        }
    }

    // Ansvarlige: GC, AA
    public void updateUser(User user) {
        if (user.getUsername() == null || user.getUsername().isBlank()) {
            throw new UserException("Username is required");
        }
        if (user.getRole() == null) {
            throw new UserException("A role must be chosen");
        }
        try {
            userRepo.updateUser(user);
        } catch (DuplicateKeyException e) {
            throw new UserException("Username already exists", e);
        } catch (DataIntegrityViolationException e) {
            throw new UserException("Check the user details.", e);
        }
    }

    // The user is not deleted, so the contracts the user has made still point to an existing user.
    // Ansvarlig: GC
    public void deactivateUser(int userId) {
        userRepo.updateActiveStatus(userId, false);
    }

    // Ansvarlig: GC
    public void activateUser(int userId) {
        userRepo.updateActiveStatus(userId, true);
    }
}