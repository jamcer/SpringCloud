package com.att.springcloud.app.gateway.controllers;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import reactor.core.publisher.Mono;

@RestController
public class AppController {

    @GetMapping("/authorized")
    public Map<String, String> autorizhed(@RequestParam String code) {
        Map<String, String> map = new HashMap<>();

        map.put("code", code);
        return map;
        // return Mono.just(map);

    }

    @PostMapping("/logout")
    public Map<String, String> logout(@RequestParam String code) {

        // return Collections.singletonMap("logout", "OK");
        return Map.of("logout", "OK");

    }

}
