package com.bankingapp.repository;

import com.bankingapp.model.User;
import java.util.List;

public interface UserRepository {
    void save(User user);
    void update(User user);
    User findById(String userId);
    User findByEmail(String email);
    List<User> findAll();
    void delete(String userId);
}