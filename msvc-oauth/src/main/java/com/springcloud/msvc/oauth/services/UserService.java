package com.springcloud.msvc.oauth.services;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import com.springcloud.msvc.oauth.models.User;

@Service
public class UserService implements UserDetailsService {

    private Logger logger = LoggerFactory.getLogger(UserService.class);

    public UserService() {
    }

    @Autowired
    private WebClient.Builder client;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {

        logger.info("Ingresando al metodo del UserService::loadUserByUsername {}", username);
        Map<String, String> params = new HashMap<>();
        params.put("username", username);
        try {
            User user = client.build().get().uri("/username/{username}", params)
                    .accept(MediaType.APPLICATION_JSON)
                    .retrieve()
                    .bodyToMono(User.class)
                    .block();

            List<GrantedAuthority> roles = user.getRoles().stream()
                    .map(role -> new SimpleGrantedAuthority(role.getName()))
                    .collect(Collectors.toList());

            logger.info("Ha iniciado sesion con exito by username {}", user);
            return new org.springframework.security.core.userdetails.User(
                    user.getUsername(), user.getPassword(),
                    user.isEnable(), true, true, true, roles);

        } catch (WebClientResponseException exception) {
            String error = "Error en el login, no existe el user" + username + "en el sistema";
            logger.info(error);
            throw new UsernameNotFoundException(error);

        }

    }

}
