package com.poly.dao;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import com.poly.entity.Product;

public interface ProductDAO extends JpaRepository<Product, Integer> {
    
    // Tìm theo danh mục có phân trang
    @Query("SELECT p FROM Product p WHERE p.category.id = ?1")
    Page<Product> findByCategoryId(String cid, Pageable pageable);

    // Tìm kiếm theo từ khóa có phân trang
    @Query("SELECT p FROM Product p WHERE p.name LIKE %?1%")
    Page<Product> findByKeywords(String keywords, Pageable pageable);
}