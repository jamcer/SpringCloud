package com.springcloud.msvc.itemsn.services;

import java.util.List;
import java.util.Optional;
import java.util.Random;
import java.util.stream.Collectors;

import com.springcloud.msvc.itemsn.client.ProductClientFeign;
import com.springcloud.msvc.itemsn.models.Item;
//import com.springcloud.msvc.itemsn.models.Product;
import com.springcloud.msvc.libs.commons.entities.Product;

import feign.FeignException;

import org.springframework.stereotype.Service;

@Service
public class ItemServiceFeign implements ItemService {

    private ProductClientFeign client;

    public ItemServiceFeign(ProductClientFeign client) {
        this.client = client;
    }

    @Override
    public List<Item> findAll() {
        return client.findAll()
                .stream()
                .map(product -> new Item(product, new Random().nextInt(10) + 1))
                .collect(Collectors.toList());

    }

    @Override
    public Optional<Item> findById(Long id) {
        try {
            Product product = client.details(id);
            return Optional.of(new Item(product, new Random().nextInt(10) + 1));
        } catch (FeignException e) {
            return Optional.empty();
        }
    }

    @Override
    public Product save(Product product) {
        // TODO Auto-generated method stub
        return client.create(product);
    }

    @Override
    public Product update(Product product, Long id) {
        // TODO Auto-generated method stub
        return client.update(product, id);
    }

    @Override
    public void deleteById(Long id) {
        // TODO Auto-generated method stub
        client.delete(id);
    }
}
