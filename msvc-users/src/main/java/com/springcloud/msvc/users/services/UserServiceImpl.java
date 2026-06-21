package com.springcloud.msvc.users.services;

import com.springcloud.msvc.users.entities.Role;
import com.springcloud.msvc.users.entities.User;
import com.springcloud.msvc.users.repositories.RoleRepository;
import com.springcloud.msvc.users.repositories.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserRepository repository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    @Transactional(readOnly = true)
    // public List<User> findAll() {
    // return (List<User>) repository.findAll();
    public Iterable<User> findAll() {
        return repository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<User> findById(Long id) {
        return repository.findById(id);
    }

    @Transactional(readOnly = true)
    public Optional<User> findByUsername(String username) {
        return repository.findByUsername(username);
    }

    @Override
    @Transactional
    public User save(User user) {
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setRoles(getRoleOpt(user));
        user.setEnable(true);
        return repository.save(user);
    }

    @Override
    @Transactional
    public Optional<User> update(User user, Long id) {

        Optional<User> userOptional = this.findById(id);

        return userOptional.map(userDb -> {
            userDb.setUsername(user.getUsername());
            userDb.setEmail(user.getEmail());
            if (user.isEnable() == null) {
                userDb.setEnable(true);
            } else
                userDb.setEnable(user.isEnable());
            userDb.setRoles(getRoleOpt(user));
            return Optional.of(repository.save(userDb));
        }).orElseGet(() -> Optional.empty());

    }

    @Override
    @Transactional
    public void deleteById(Long id) {
        repository.deleteById(id);
    }

    private List<Role> getRoleOpt(User user) {
        List<Role> roles = new java.util.ArrayList<>();
        Optional<Role> roleOpt = roleRepository.findByName("ROLE_USER");
        roleOpt.ifPresent(roles::add);
        if (user.isAdmin()) {
            Optional<Role> adminRoleOptional = roleRepository.findByName("ROLE_ADMIN");
            adminRoleOptional.ifPresent(role -> roles.add(role));
        }
        return roles;
    }

}