package com.vlu.kidclothing.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "reviews")
public class Review {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private int rating; // Điểm đánh giá (1 đến 5 sao)

    @Column(columnDefinition = "TEXT")
    private String comment;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    // 1 Đánh giá thuộc về 1 Sản phẩm
    @ManyToOne
    @JoinColumn(name = "product_id")
    private Product product;

    // 1 Đánh giá do 1 User viết
    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;
}