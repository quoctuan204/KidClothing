package com.vlu.kidclothing.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;
import lombok.ToString;
import lombok.EqualsAndHashCode;

@Data
@Entity
@Table(name = "orders")
public class Order {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "total_price")
    private Double totalPrice;

    private String status = "PENDING";

    // ĐÃ SỬA: Xóa insertable = false để lưu được ngày giờ hiện tại
    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = true)
    private User user;

    // ĐÃ SỬA: Xóa hàm tự sinh gây lỗi và khai báo đầy đủ các cột dữ liệu
    @Column(name = "customer_name")
    private String customerName;

    @Column(name = "customer_phone")
    private String customerPhone;

    @Column(name = "customer_address")
    private String customerAddress;

    @Column(name = "customer_email")
    private String customerEmail;

    @Column(name = "payment_method")
    private String paymentMethod;

    @Column(name = "cancel_reason", columnDefinition = "TEXT")
    private String cancelReason;

    // ĐÃ THÊM: Liên kết 1 Đơn Hàng chứa Nhiều Chi Tiết Đơn Hàng
    // Dùng Exclude để tránh lỗi vòng lặp vô tận (StackOverflow) của thư viện Lombok
    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private List<OrderDetail> orderDetails;
}