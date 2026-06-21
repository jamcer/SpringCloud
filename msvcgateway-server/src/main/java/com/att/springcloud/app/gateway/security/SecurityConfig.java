package com.att.springcloud.app.gateway.security;

import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.server.resource.authentication.ReactiveJwtAuthenticationConverter;
//import org.springframework.security.core.GrantedAuthority;
//import org.springframework.security.core.authority.SimpleGrantedAuthority;
//import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.security.web.server.SecurityWebFilterChain;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.core.convert.converter.Converter;

import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

//import reactor.core.publisher.Mono;

//import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.config.Customizer;

@Configuration
public class SecurityConfig {

    @Bean
    SecurityWebFilterChain securityWebFilterChain(ServerHttpSecurity http) throws Exception {

        return http
                .authorizeExchange(authz -> authz
                        .pathMatchers("/authorized", "/logout").permitAll()
                        .pathMatchers(HttpMethod.GET, "/api/items", "/api/products", "/api/users").permitAll()
                        .pathMatchers(HttpMethod.GET, "/api/items/{id}", "/api/products/{id}", "/api/users/{id}")
                        .hasAnyAuthority("ROLE_ADMIN", "ROLE_USER")
                        // .pathMatchers(HttpMethod.PUT, "/api/items/{id}", "/api/products/{id}",
                        // "/api/users/{id}")
                        // .hasAnyAuthority("ROLE_ADMIN")
                        // .pathMatchers(HttpMethod.POST, "/api/items", "/api/products", "/api/users")
                        // .hasAnyAuthority("ROLE_ADMIN")
                        // .pathMatchers(HttpMethod.DELETE, "/api/items/{id}", "/api/products/{id}",
                        // "/api/users/{id}")
                        // .hasAnyAuthority("ROLE_ADMIN")
                        .pathMatchers("/api/items/**", "/api/products/**", "/api/users/**")
                        .hasAnyAuthority("ROLE_ADMIN")
                        .anyExchange().authenticated())
                .csrf(csrf -> csrf.disable())
                .oauth2Login(Customizer.withDefaults())
                .oauth2Client(Customizer.withDefaults())
                // .oauth2ResourceServer(oauth2 -> oauth2.jwt(Customizer.withDefaults()))
                .oauth2ResourceServer(
                        oauth2 -> oauth2.jwt(jwt -> jwt.jwtAuthenticationConverter(jwtAuthenticationConverter())))
                .build(); // No olvides el .build() al final para retornar el objeto cor

    }

    // private Converter<Jwt, Mono<AbstractAuthenticationToken>>
    // jwtAuthenticationConverter() {
    // ReactiveJwtAuthenticationConverter converter = new
    // ReactiveJwtAuthenticationConverter();
    // converter.setJwtGrantedAuthoritiesConverter(jwt -> {
    // Leemos tu lista personalizada "roles" del token
    // List<String> roles = jwt.getClaimAsStringList("roles");
    // if (roles == null)
    // return Flux.empty();

    // Los mapeamos como autoridades válidas para Spring Security
    // Convertimos la lista de Strings a objetos SimpleGrantedAuthority
    // List<GrantedAuthority> authorities = roles.stream()
    // .map(SimpleGrantedAuthority::new)
    // .collect(Collectors.toList());

    // Transmutamos la lista clásica de Java en un Flux Reactivo
    // return Flux.fromIterable(authorities);
    // });
    // return converter;
    // }

    private Converter<Jwt, Mono<AbstractAuthenticationToken>> jwtAuthenticationConverter() {
        ReactiveJwtAuthenticationConverter converter = new ReactiveJwtAuthenticationConverter();

        converter.setJwtGrantedAuthoritiesConverter(jwt -> {
            // 1. Extraemos la lista de roles del token
            List<String> roles = jwt.getClaimAsStringList("roles");

            // Imprimimos en la consola del Gateway para diagnosticar qué viene en el JWT
            System.out.println("=== ROLES DETECTADOS EN EL TOKEN: " + roles + " ===");

            if (roles == null || roles.isEmpty()) {
                return Flux.empty();
            }

            // 2. Convertimos los textos a autoridades de Spring Security
            List<GrantedAuthority> authorities = roles.stream()
                    .map(SimpleGrantedAuthority::new)
                    .collect(Collectors.toList());

            return Flux.fromIterable(authorities);
        });

        return converter;
    }

}
