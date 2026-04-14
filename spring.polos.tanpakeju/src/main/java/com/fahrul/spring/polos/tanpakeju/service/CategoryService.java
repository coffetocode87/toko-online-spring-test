package com.fahrul.spring.polos.tanpakeju.service;


import org.springframework.stereotype.Service;

import com.fahrul.spring.polos.tanpakeju.dto.CategoryRequest;
import com.fahrul.spring.polos.tanpakeju.exception.BadRequestException;
import com.fahrul.spring.polos.tanpakeju.exception.ResourceNotFoundException;
import com.fahrul.spring.polos.tanpakeju.model.Category;
import com.fahrul.spring.polos.tanpakeju.repository.CategoryRepository;
import com.fahrul.spring.polos.tanpakeju.repository.ProductRepository;

import java.util.List;

@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;

    public CategoryService(CategoryRepository categoryRepository, ProductRepository productRepository) {
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
    }

    public List<Category> getAll() {
        return categoryRepository.findAll();
    }

    public Category getById(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Kategori dengan id " + id + " tidak ditemukan"));
    }

    public Category create(CategoryRequest request) {
        if (categoryRepository.existsByName(request.name())) {
            throw new BadRequestException("Nama kategori sudah digunakan");
        }
        return categoryRepository.save(request);
    }

    public Category update(Long id, CategoryRequest request) {
        Category existing = getById(id);
        if (!existing.name().equalsIgnoreCase(request.name()) && categoryRepository.existsByName(request.name())) {
            throw new BadRequestException("Nama kategori sudah digunakan");
        }
        return categoryRepository.update(id, request);
    }

    public void delete(Long id) {
        getById(id);
        if (productRepository.existsByCategoryId(id)) {
            throw new BadRequestException("Kategori tidak bisa dihapus karena masih dipakai produk");
        }
        categoryRepository.delete(id);
    }
}
