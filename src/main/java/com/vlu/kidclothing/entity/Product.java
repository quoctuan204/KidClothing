package com.vlu.kidclothing.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;
import lombok.ToString;
import lombok.EqualsAndHashCode;

@Data
@Entity
@Table(name = "products")
public class Product {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private String name;
    private Double price;

    @Column(columnDefinition = "TEXT")
    private String description;

    private String image;
    private Boolean isBestSeller;

    // ĐÃ THÊM: Quản lý số lượng tồn kho (Mặc định là 20 nếu không nhập)
    @Column(name = "stock_quantity", nullable = false)
    private Integer stockQuantity = 20;

    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;

    @ManyToOne
    @JoinColumn(name = "category_id")
    private Category category;

    // Liên kết 1 Sản phẩm có nhiều Đánh giá
    @OneToMany(mappedBy = "product", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private List<Review> reviews;

    // Hàm tiện ích giúp Thymeleaf tự động tính điểm trung bình
    public double getAverageRating() {
        if (reviews == null || reviews.isEmpty()) return 0.0;
        double sum = 0;
        for (Review r : reviews) {
            sum += r.getRating();
        }
        return sum / reviews.size();
    }
}