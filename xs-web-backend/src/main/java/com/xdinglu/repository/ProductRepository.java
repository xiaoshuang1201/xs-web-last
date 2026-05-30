package com.xdinglu.repository;

import com.xdinglu.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ProductRepository extends JpaRepository<Product, Long> {
    List<Product> findByCategoryOrderBySortOrderAsc(String category);
    List<Product> findAllByOrderBySortOrderAsc();
}
