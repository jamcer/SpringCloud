package att.com.spring.msvc.products.services;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.core.env.Environment;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.springcloud.msvc.libs.commons.entities.Product;

//import att.com.spring.msvc.products.entities.Product;
import att.com.spring.msvc.products.repositories.ProducRepository;

@Service
public class ProductServiceImpl implements ProductService {

    final private ProducRepository productRepository;

    final private Environment environment;

    public ProductServiceImpl(ProducRepository productRepository, Environment environment) {
        this.environment = environment;
        this.productRepository = productRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Product> findAll() {
        return ((List<Product>) productRepository.findAll()).stream().map(product -> {
            product.setPort(Integer.parseInt(environment.getProperty("local.server.port")));
            return product;
        }).collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Product> findById(Long id) {
        return productRepository.findById(id).map(product -> {
            product.setPort(Integer.parseInt(environment.getProperty("local.server.port")));
            return product;
        });
    }

    @Override
    @Transactional
    public Product save(Product product) {
        // TODO Auto-generated method stub
        return productRepository.save(product);

    }

    @Override
    public void deleteById(Long id) {
        // TODO Auto-generated method stub
        productRepository.deleteById(id);
    }

}
