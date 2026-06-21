package com.att.springcloud.app.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import jakarta.annotation.PostConstruct;
import reactor.core.publisher.Hooks;

@SpringBootApplication
public class MsvcgatewayServerApplication {

	public static void main(String[] args) {
		SpringApplication.run(MsvcgatewayServerApplication.class, args);
	}

    @PostConstruct
    public void init() {
        // Obliga a Netty y a los filtros globales del Gateway a arrastrar el MDC/TraceID
        Hooks.enableAutomaticContextPropagation();
    }

}
