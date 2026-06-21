package com.springcloud.msvc.itemsn.controllers;

import java.time.LocalDate;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.client.circuitbreaker.CircuitBreakerFactory;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.core.env.Environment;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.springcloud.msvc.itemsn.models.Item;
//import com.springcloud.msvc.itemsn.models.Product;
import com.springcloud.msvc.itemsn.services.ItemService;
import com.springcloud.msvc.libs.commons.entities.Product;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.timelimiter.annotation.TimeLimiter;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

@RefreshScope
@RestController
public class ItemController {

    private Logger logger = LoggerFactory.getLogger(ItemController.class);
    private final ItemService service;
    private final CircuitBreakerFactory cBreakerFactory;

    @Value("${configuracion.texto}")
    // @Value("${configuracion.texto:Texto alternativo de respaldo}")
    private String text;

    // @Autowired
    private Environment env;

    // public ItemController(@Qualifier("itemServiceWebClient") ItemService service,
    public ItemController(@Qualifier("itemServiceFeign") ItemService service,
            CircuitBreakerFactory cBreakerFactory) {
        this.service = service;
        this.cBreakerFactory = cBreakerFactory;
    }

    @GetMapping("/obtener-config")
    public ResponseEntity<?> obtenerConfig(@Value("${server.port}") String puerto) {
        Map<String, String> json = new HashMap<>();
        json.put("texto", text);
        json.put("puerto", puerto);
        logger.info(text);
        logger.info(puerto);

        if (env.getActiveProfiles().length > 0 && env.getActiveProfiles()[0].equals("dev")) {
            json.put("autor.nombre", env.getProperty("configuracion.autor.nombre"));
            json.put("autor.email", env.getProperty("configuracion.autor.email"));
        }
        return ResponseEntity.ok(json);
    }

    @GetMapping
    public List<Item> list(@RequestParam(name = "name", required = false) String name,
            @RequestHeader(name = "token-request", required = false) String token) {
        logger.info("Llamada metodo ItemController::list()");
        logger.info("token-request: {}", token);
        logger.info("Request Paraeter : {}", name);
        return service.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> details(@PathVariable Long id) {
        // Optional<Item> itemOptional = service.findById(id);
        Optional<Item> itemOptional = cBreakerFactory.create("items").run(() -> service.findById(id), e -> {
            System.out.println(e.getMessage());
            logger.error(e.getMessage());

            Product product = new Product();
            product.setCreatedAt(LocalDate.now());
            product.setId(1L);
            product.setName("Camara Sony");
            product.setPrice(500.00);
            return Optional.of(new Item(product, 5));
        });

        if (itemOptional.isPresent()) {
            return ResponseEntity.ok(itemOptional.get());
        }
        return ResponseEntity.status(404)
                .body(Collections.singletonMap(
                        "message",
                        "No existe el producto en el microservicio msvc-products"));
    }

    @CircuitBreaker(name = "items", fallbackMethod = "metodoAlternativo")
    @GetMapping("/details/{id}")
    public ResponseEntity<?> details2(@PathVariable Long id) {
        // Optional<Item> itemOptional = service.findById(id);
        Optional<Item> itemOptional = service.findById(id);
        System.out.println(">>> EL SERVICIO ACTIVO ES: " + this.service.getClass().getSimpleName());

        if (itemOptional.isPresent()) {
            return ResponseEntity.ok(itemOptional.get());
        }
        return ResponseEntity.status(404)
                .body(Collections.singletonMap(
                        "message",
                        "No existe el producto en el microservicio msvc-products"));
    }

    @CircuitBreaker(name = "items")
    @TimeLimiter(name = "items", fallbackMethod = "metodoAlternativo2")
    @GetMapping("/details2/{id}")
    public CompletableFuture<?> details3(@PathVariable Long id) {
        // Optional<Item> itemOptional = service.findById(id);
        return CompletableFuture.supplyAsync(() -> {

            Optional<Item> itemOptional = service.findById(id);
            System.out.println(">>> EL SERVICIO ACTIVO ES: " + this.service.getClass().getSimpleName());

            if (itemOptional.isPresent()) {
                return ResponseEntity.ok(itemOptional.get());
            }
            return ResponseEntity.status(404)
                    .body(Collections.singletonMap(
                            "message",
                            "No existe el producto en el microservicio msvc-products"));

        }

        );

    }

    public ResponseEntity<?> metodoAlternativo(Throwable e) {

        System.out.println(e.getMessage());
        logger.error(e.getMessage());

        Product product = new Product();
        product.setCreatedAt(LocalDate.now());
        product.setId(1L);
        product.setName("Camara Sony");
        product.setPrice(500.00);
        Item item = new Item(product, 5);
        return ResponseEntity.ok(item);
    }

    public CompletableFuture<?> metodoAlternativo2(Throwable e) {

        return CompletableFuture.supplyAsync(() -> {
            System.out.println(e.getMessage());
            logger.error(e.getMessage());
            Product product = new Product();
            product.setCreatedAt(LocalDate.now());
            product.setId(1L);
            product.setName("Camara Sony");
            product.setPrice(500.00);
            Item item = new Item(product, 5);
            return ResponseEntity.ok(item);
        });
    }

    @PostMapping
    @ResponseStatus(code = org.springframework.http.HttpStatus.CREATED)
    public Product create(@RequestBody Product product) {
        // TODO: process PUT request
        logger.info("Produc creando {}", product);
        return service.save(product);
    }

    @PutMapping("/{id}")
    @ResponseStatus(code = org.springframework.http.HttpStatus.OK)
    public Product update(@RequestBody Product product, @PathVariable Long id) {
        logger.info("Produc actualizando  {}", product);
        return service.update(product, id);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(code = org.springframework.http.HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        logger.info("Produc eliminado con id   {}", id);
        service.deleteById(id);
    }

}
