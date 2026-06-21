package att.com.spring.msvc.products.controllers;

import java.util.Optional;
import java.util.Timer;
import java.util.concurrent.TimeUnit;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
//import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.springcloud.msvc.libs.commons.entities.Product;

//import att.com.spring.msvc.products.entities.Product;

import att.com.spring.msvc.products.services.ProductService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.PutMapping;

@RestController
// @RequestMapping("/api/products")
public class ProductController {

    private Logger logger = LoggerFactory.getLogger(ProductController.class);

    final ProductService service;

    public ProductController(ProductService service) {
        this.service = service;
    }

    // @GetMapping
    // public List<Product> list() {
    // return this.service.findAll();
    // }

    // @GetMapping
    // public ResponseEntity<List<Product>> list() {
    // return ResponseEntity.ok(this.service.findAll());
    // }

    @GetMapping
    public ResponseEntity<?> list() {
        logger.info("Ingresando al metodo del ProductController::list");
        return ResponseEntity.ok(this.service.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Product> details(@PathVariable Long id) throws InterruptedException {
        logger.info("Ingresando al metodo del ProductController::details");
        if (id == 10L) {
            throw new IllegalStateException("Product with id 10 not found");
        }

        if (id == 7L) {
            TimeUnit.SECONDS.sleep(2);
        }
        Optional<Product> ProductOptional = this.service.findById(id);
        if (ProductOptional.isPresent()) {
            return ResponseEntity.ok(ProductOptional.orElseThrow());
        }
        return ResponseEntity.notFound().build();
    }

    @PostMapping
    public ResponseEntity<Product> create(@RequestBody Product product) {
        // TODO: process POST request
        logger.info("Ingresando al metodo del ProductController::create, creando: {}", product);

        return ResponseEntity.status(HttpStatus.CREATED).body(this.service.save(product));
    }

    @PutMapping("/{id}")
    public ResponseEntity update(@PathVariable Long id, @RequestBody Product product) {
        logger.info("Ingresando al metodo del ProductController::update {}", product);
        // TODO: process PUT request
        Optional<Product> ProductOptional = this.service.findById(id);
        if (ProductOptional.isPresent()) {

            Product productDB = ProductOptional.orElseThrow();
            productDB.setName(product.getName());
            productDB.setPrice(product.getPrice());
            productDB.setCreatedAt(product.getCreatedAt());

            return ResponseEntity.status(HttpStatus.CREATED).body(this.service.save(productDB));
        }

        return ResponseEntity.notFound().build();

    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id) {

        Optional<Product> ProductOptional = this.service.findById(id);
        this.service.deleteById(id);
        logger.info("Ingresando al metodo del ProductController::delete {}", ProductOptional.get());
        if (ProductOptional.isPresent()) {
            return ResponseEntity.noContent().build();
        }

        return ResponseEntity.notFound().build();

    }

}
