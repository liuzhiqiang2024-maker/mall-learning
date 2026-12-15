package com.example.malldemo.service;

import com.example.malldemo.entity.Product;
import java.util.List;
public interface ProductService {
    public Product getProductById(Long productId);
    List<Product> listAll();
}
