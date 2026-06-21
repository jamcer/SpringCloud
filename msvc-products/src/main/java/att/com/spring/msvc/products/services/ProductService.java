package att.com.spring.msvc.products.services;

import java.util.List;
import java.util.Optional;

import com.springcloud.msvc.libs.commons.entities.Product;

//import att.com.spring.msvc.products.entities.Product;

public interface ProductService {

    List<Product> findAll();

    Optional<Product> findById(Long id);

    Product save(Product product);

    void deleteById(Long id);

}
