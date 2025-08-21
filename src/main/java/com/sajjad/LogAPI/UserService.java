package com.sajjad.LogAPI;

import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
public class UserService {
    private static final Logger log = LoggerFactory.getLogger(UserService.class);

    private final UserRepository repo;

    public UserService(UserRepository repo) {
        this.repo = repo;
    }

    public User create(String name, String address) {
        User saved = repo.save(new User(name, address));
        log.info("User created: id={}, name='{}'", saved.getId(), saved.getName());
        return saved;
    }

    public java.util.List<User> getAll() {
        return repo.findAll();
    }

    public User getById(Long id) {
        return repo.findById(id).orElse(null);
    }
}
