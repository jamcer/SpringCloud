package com.springcloud.msvc.itemsn.services;

import com.springcloud.msvc.itemsn.models.Item;
//import com.springcloud.msvc.itemsn.models.Product;
import com.springcloud.msvc.libs.commons.entities.Product;

import java.util.List;
import java.util.Optional;

public interface ItemService {

    List<Item> findAll();

    Optional<Item> findById(Long id);

    Product save(Product product);

    Product update(Product product, Long id);

    void deleteById(Long id);

}
