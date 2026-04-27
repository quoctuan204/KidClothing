package com.vlu.kidclothing.service;

import com.vlu.kidclothing.entity.Product;
import com.vlu.kidclothing.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

@Service
public class ProductService {

    @Autowired
    private ProductRepository productRepository;

    // Lấy tất cả sản phẩm
    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    // Lấy chi tiết 1 sản phẩm theo ID
    public Product getProductById(Integer id) {
        return productRepository.findById(id).orElse(null);
    }

    // Lưu sản phẩm (Thêm mới / Cập nhật)
    public Product saveProduct(Product product) {
        return productRepository.save(product);
    }

    // Xóa sản phẩm
    public void deleteProduct(Integer id) {
        productRepository.deleteById(id);
    }

    // Lấy danh sách sản phẩm thuộc 1 danh mục cụ thể
    public List<Product> getProductsByCategory(Integer categoryId, String sortParam) {
        return productRepository.findByCategoryId(categoryId, buildSort(sortParam));
    }

    // Xử lý logic tìm kiếm sản phẩm cho ô Search
    public List<Product> searchProducts(String keyword, String sortParam) {
        return productRepository.findByNameContainingIgnoreCase(keyword, buildSort(sortParam));
    }

    // Lấy tất cả sản phẩm có sắp xếp (dùng khi tìm kiếm trống)
    public List<Product> getAllProductsSorted(String sortParam) {
        return productRepository.findAll(buildSort(sortParam));
    }

    // Hàm dùng chung để tạo đối tượng Sort
    private Sort buildSort(String sortParam) {
        Sort sort = Sort.by(Sort.Direction.DESC, "id"); 
        
        if ("price_asc".equals(sortParam)) {
            sort = Sort.by(Sort.Direction.ASC, "price");
        } else if ("price_desc".equals(sortParam)) {
            sort = Sort.by(Sort.Direction.DESC, "price");
        } else if ("stock_desc".equals(sortParam)) {
            sort = Sort.by(Sort.Direction.DESC, "stockQuantity");
        }
        
        return sort;
    }

    // Lấy danh sách sản phẩm có phân trang và tìm kiếm
    public Page<Product> getPaginatedSearchProducts(String keyword, int pageNo, int pageSize, String sortParam) {
        Pageable pageable = PageRequest.of(pageNo - 1, pageSize, buildSort(sortParam));
        
        if (keyword == null || keyword.trim().isEmpty()) {
            return productRepository.findAll(pageable);
        }
        return productRepository.findByNameContainingIgnoreCase(keyword.trim(), pageable);
    }

    // Lấy danh sách sản phẩm thuộc 1 danh mục có phân trang
    public Page<Product> getPaginatedProductsByCategory(Integer categoryId, int pageNo, int pageSize, String sortParam) {
        Pageable pageable = PageRequest.of(pageNo - 1, pageSize, buildSort(sortParam));
        return productRepository.findByCategoryId(categoryId, pageable);
    }

    // Lấy tất cả sản phẩm có phân trang (Cho trang chủ)
    public Page<Product> getPaginatedAllProducts(int pageNo, int pageSize, String sortParam) {
        Pageable pageable = PageRequest.of(pageNo - 1, pageSize, buildSort(sortParam));
        return productRepository.findAll(pageable);
    }

    // Lấy danh sách sản phẩm mới nhất (giới hạn số lượng)
    public List<Product> getLatestProducts(int limit) {
        return productRepository.findAll(PageRequest.of(0, limit, Sort.by(Sort.Direction.DESC, "createdAt"))).getContent();
    }

    // Lấy danh sách sản phẩm bán chạy nhất (giới hạn số lượng)
    public List<Product> getBestSellerProducts(int limit) {
        return productRepository.findByIsBestSellerTrue(PageRequest.of(0, limit, Sort.by(Sort.Direction.DESC, "createdAt"))).getContent();
    }

    // Lấy danh sách sản phẩm liên quan
    public List<Product> getRelatedProducts(Integer categoryId, Integer productId, int limit) {
        return productRepository.findByCategoryIdAndIdNot(
                categoryId,
                productId,
                PageRequest.of(0, limit, Sort.by(Sort.Direction.DESC, "createdAt"))
        ).getContent();
    }
}