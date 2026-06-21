package com.att.springcloud.app.gateway.filter;

import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;

import reactor.core.publisher.Mono;

@Component
public class SampleGlobalFilter implements GlobalFilter, Ordered {

    private final Logger logger = LoggerFactory.getLogger(SampleGlobalFilter.class);

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {

        logger.info("ejecutando el filtro antes del request PRE");

        // exchange.getRequest().mutate().headers(h -> h.add("token",
        // "abcdefg")).build();

        ServerWebExchange mutatedExchange = exchange.mutate()
                .request(exchange.getRequest().mutate().headers(headers -> headers.add("token", "abcdefg")).build())
                .build();

        return chain.filter(mutatedExchange)
                .then(Mono.fromRunnable(() -> {
                    logger.info("Global Filter: Post-processing response");

                    // 3. Lee el token desde el exchange mutado
                    String token = mutatedExchange.getRequest().getHeaders().getFirst("token");
                    logger.info("token:" + token);

                    if (token != null) {
                        logger.info("token: " + token);
                        mutatedExchange.getResponse().getHeaders().add("token", token);
                    }

                    Optional.ofNullable(mutatedExchange.getRequest().getHeaders().getFirst("token"))
                            .ifPresent(value -> {
                                logger.info("token2: " + value);
                                mutatedExchange.getResponse().getHeaders().add("token2", value);
                            });

                    mutatedExchange.getResponse().getCookies().add("color",
                            ResponseCookie.from("color", "red").build());
                    mutatedExchange.getResponse().getHeaders()
                            .setContentType(org.springframework.http.MediaType.TEXT_PLAIN);
                }));

    }

    @Override
    public int getOrder() {
        return 100;
    }

}
