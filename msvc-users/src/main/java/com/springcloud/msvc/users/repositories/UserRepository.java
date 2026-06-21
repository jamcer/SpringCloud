package com.springcloud.msvc.users.repositories;

import com.springcloud.msvc.users.entities.User;
import org.springframework.data.repository.CrudRepository;
import java.util.Optional;

public interface UserRepository extends CrudRepository<User, Long> {
    // Método de utilidad útil si luego requieres buscar por username
    Optional<User> findByUsername(String username);
}