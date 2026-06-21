package att.com.spring.msvc.products.repositories;

import org.springframework.data.repository.CrudRepository;

import com.springcloud.msvc.libs.commons.entities.Product;

//import att.com.spring.msvc.products.entities.Product;

public interface ProducRepository extends CrudRepository<Product, Long> {

}
