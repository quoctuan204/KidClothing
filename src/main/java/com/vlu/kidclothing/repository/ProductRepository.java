package com.vlu.kidclothing.repository;

import com.vlu.kidclothing.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

@Repository
public interface ProductRepository extends JpaRepository<Product, Integer> {

    // Tìm danh sách sản phẩm theo ID của danh mục
    List<Product> findByCategoryId(Integer categoryId);
    List<Product> findByCategoryId(Integer categoryId, Sort sort);
    Page<Product> findByCategoryId(Integer categoryId, Pageable pageable);

    // Tìm sản phẩm bán chạy nhất
    Page<Product> findByIsBestSellerTrue(Pageable pageable);

    // Tìm sản phẩm liên quan (cùng danh mục, trừ sản phẩm hiện tại)
    Page<Product> findByCategoryIdAndIdNot(Integer categoryId, Integer productId, Pageable pageable);

    // Tìm kiếm sản phẩm theo từ khóa (có chứa từ khóa và không phân biệt hoa/thường)
    List<Product> findByNameContainingIgnoreCase(String keyword);
    List<Product> findByNameContainingIgnoreCase(String keyword, Sort sort);

    // Phân trang tìm kiếm sản phẩm
    Page<Product> findByNameContainingIgnoreCase(String keyword, Pageable pageable);
}