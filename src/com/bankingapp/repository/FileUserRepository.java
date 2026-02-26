package com.bankingapp.repository;

import com.bankingapp.model.User;
import java.util.List;

public class FileUserRepository implements UserRepository {

    private final FileRepository<User> fileRepository;
    private List<User> users;

    public FileUserRepository(String filePath) {
        this.fileRepository = new FileRepository<>(filePath);
        this.users = fileRepository.findAll();
    }

    @Override
    public void save(User user) {
        users.add(user);
        fileRepository.saveAll(users);
    }

    @Override
    public void update(User user) {
        for (int i = 0; i < users.size(); i++) {
            if (users.get(i).getUserId().equals(user.getUserId())) {
                users.set(i, user);
                fileRepository.saveAll(users);
                return;
            }
        }
        throw new RuntimeException("User not found: " + user.getUserId());
    }

    @Override
    public User findById(String userId) {
        return users.stream()
                .filter(u -> u.getUserId().equals(userId))
                .findFirst().orElse(null);
    }

    @Override
    public User findByEmail(String email) {
        return users.stream()
                .filter(u -> u.getEmail().equalsIgnoreCase(email))
                .findFirst().orElse(null);
    }

    @Override
    public List<User> findAll() {
        return users;
    }

    @Override
    public void delete(String userId) {
        users.removeIf(u -> u.getUserId().equals(userId));
        fileRepository.saveAll(users);
    }
}