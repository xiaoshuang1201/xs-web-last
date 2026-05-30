package com.xdinglu.service;

import com.xdinglu.entity.Product;
import com.xdinglu.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;

    public List<Product> findAll(String category) {
        if (category != null && !category.isBlank()) {
            return productRepository.findByCategoryOrderBySortOrderAsc(category);
        }
        return productRepository.findAllByOrderBySortOrderAsc();
    }

    public Product findById(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("产品不存在"));
    }

    public Product create(Product product) {
        return productRepository.save(product);
    }

    public Product update(Long id, Product updated) {
        Product product = findById(id);
        product.setName(updated.getName());
        product.setModel(updated.getModel());
        product.setCategory(updated.getCategory());
        product.setPowerRange(updated.getPowerRange());
        product.setFrequencyRange(updated.getFrequencyRange());
        product.setVoltage(updated.getVoltage());
        product.setDescription(updated.getDescription());
        product.setFeatures(updated.getFeatures());
        product.setSpecs(updated.getSpecs());
        product.setImageUrl(updated.getImageUrl());
        product.setSortOrder(updated.getSortOrder());
        return productRepository.save(product);
    }

    public void delete(Long id) {
        Product product = findById(id);
        productRepository.delete(product);
    }
}
