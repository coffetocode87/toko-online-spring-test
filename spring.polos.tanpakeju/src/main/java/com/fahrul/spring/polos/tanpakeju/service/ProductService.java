package com.fahrul.spring.polos.tanpakeju.service;


import org.springframework.stereotype.Service;

import com.fahrul.spring.polos.tanpakeju.dto.ProductRequest;
import com.fahrul.spring.polos.tanpakeju.exception.ResourceNotFoundException;
import com.fahrul.spring.polos.tanpakeju.model.Product;
import com.fahrul.spring.polos.tanpakeju.repository.ProductRepository;

import java.util.List;

@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryService categoryService;

    public ProductService(ProductRepository productRepository, CategoryService categoryService) {
        this.productRepository = productRepository;
        this.categoryService = categoryService;
    }

    public List<Product> getAll() {
        return productRepository.findAll();
    }

    public Product getById(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Produk dengan id " + id + " tidak ditemukan"));
    }

    public List<Product> getByCategory(Long categoryId) {
        categoryService.getById(categoryId);
        return productRepository.findByCategoryId(categoryId);
    }

    public Product create(ProductRequest request) {
        categoryService.getById(request.categoryId());
        return productRepository.save(request);
    }

    public Product update(Long id, ProductRequest request) {
        getById(id);
        categoryService.getById(request.categoryId());
        return productRepository.update(id, request);
    }

    public void updateStock(Long id, Integer stock) {
        productRepository.updateStock(id, stock);
    }

    public void delete(Long id) {
        getById(id);
        productRepository.delete(id);
    }
}
