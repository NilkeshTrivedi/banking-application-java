package com.bankingapp.service;

import com.bankingapp.model.User;
import com.bankingapp.repository.UserRepository;
import com.bankingapp.util.DateUtil;
import com.bankingapp.util.HashUtil;
import com.bankingapp.util.IdGeneratorUtil;

import java.util.List;

public class UserService {

    private final UserRepository userRepository;
    private User loggedInUser = null;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /**
     * Register a new user. Role defaults to CUSTOMER.
     */
    public User register(String fullName, String email, String phone, String password, String role) {
        if (userRepository.findByEmail(email) != null) {
            throw new RuntimeException("Email already registered: " + email);
        }
        String userId       = IdGeneratorUtil.generateUserId();
        String passwordHash = HashUtil.hashPassword(password);
        User user = new User(userId, fullName, email, phone, passwordHash, role, "ACTIVE", DateUtil.now());
        userRepository.save(user);
        return user;
    }

    /**
     * Authenticate user — returns User on success.
     */
    public User login(String email, String password) {
        User user = userRepository.findByEmail(email);
        if (user == null) {
            throw new RuntimeException("No account found for email: " + email);
        }
        if (!"ACTIVE".equals(user.getStatus())) {
            throw new RuntimeException("Account is " + user.getStatus() + ". Contact support.");
        }
        if (!user.getPasswordHash().equals(HashUtil.hashPassword(password))) {
            throw new RuntimeException("Incorrect password.");
        }
        this.loggedInUser = user;
        return user;
    }

    public void logout() {
        this.loggedInUser = null;
    }

    public User getLoggedInUser() {
        return loggedInUser;
    }

    public boolean isLoggedIn() {
        return loggedInUser != null;
    }

    public void changePassword(String userId, String oldPassword, String newPassword) {
        User user = userRepository.findById(userId);
        if (user == null) throw new RuntimeException("User not found.");
        if (!user.getPasswordHash().equals(HashUtil.hashPassword(oldPassword))) {
            throw new RuntimeException("Old password is incorrect.");
        }
        user.setPasswordHash(HashUtil.hashPassword(newPassword));
        userRepository.update(user);
    }

    public void updateProfile(String userId, String fullName, String phone) {
        User user = userRepository.findById(userId);
        if (user == null) throw new RuntimeException("User not found.");
        user.setFullName(fullName);
        user.setPhone(phone);
        userRepository.update(user);
    }

    public void suspendUser(String userId) {
        User user = userRepository.findById(userId);
        if (user == null) throw new RuntimeException("User not found.");
        user.setStatus("SUSPENDED");
        userRepository.update(user);
    }

    public void activateUser(String userId) {
        User user = userRepository.findById(userId);
        if (user == null) throw new RuntimeException("User not found.");
        user.setStatus("ACTIVE");
        userRepository.update(user);
    }

    public User findById(String userId) {
        return userRepository.findById(userId);
    }

    public User findByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public void deleteUser(String userId) {
        userRepository.delete(userId);
    }
}