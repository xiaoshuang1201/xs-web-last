package com.xdinglu.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.xdinglu.entity.Product;
import com.xdinglu.mapper.ProductMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductMapper productMapper;

    public List<Product> findAll(String category) {
        if (category != null && !category.isBlank()) {
            return productMapper.selectList(
                    Wrappers.<Product>lambdaQuery()
                            .eq(Product::getCategory, category)
                            .orderByAsc(Product::getSortOrder));
        }
        return productMapper.selectList(
                Wrappers.<Product>lambdaQuery().orderByAsc(Product::getSortOrder));
    }

    public Product findById(Long id) {
        Product product = productMapper.selectById(id);
        if (product == null) {
            throw new RuntimeException("产品不存在");
        }
        return product;
    }

    public Product create(Product product) {
        productMapper.insert(product);
        return product;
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
        productMapper.updateById(product);
        return product;
    }

    public void delete(Long id) {
        productMapper.deleteById(id);
    }
}
