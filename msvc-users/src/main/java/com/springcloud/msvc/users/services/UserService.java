package com.springcloud.msvc.users.services;

import com.springcloud.msvc.users.entities.User;
//import java.util.List;
import java.util.Optional;

public interface UserService {
    Iterable<User> findAll();

    Optional<User> findById(Long id);

    Optional<User> findByUsername(String username);

    User save(User user);

    // Optional<User> update(User user, Long id);
    Optional<User> update(User user, Long id);

    void deleteById(Long id);
}