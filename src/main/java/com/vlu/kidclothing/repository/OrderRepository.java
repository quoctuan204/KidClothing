package com.vlu.kidclothing.repository;

import com.vlu.kidclothing.entity.Order;
import com.vlu.kidclothing.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface OrderRepository extends JpaRepository<Order, Integer> {
    
    // Lấy danh sách đơn hàng của một user cụ thể (sắp xếp mới nhất lên đầu)
    List<Order> findByUserOrderByCreatedAtDesc(User user);

    // Tìm kiếm đơn hàng theo Mã đơn hoặc Số điện thoại
    List<Order> findByIdOrCustomerPhoneContainingOrderByCreatedAtDesc(Integer id, String customerPhone);

    // Tìm kiếm đơn hàng chỉ theo Số điện thoại (nếu từ khóa không phải là số)
    List<Order> findByCustomerPhoneContainingOrderByCreatedAtDesc(String customerPhone);

    // --- CÁC HÀM HỖ TRỢ PHÂN TRANG ---
    Page<Order> findByIdOrCustomerPhoneContaining(Integer id, String customerPhone, Pageable pageable);
    
    Page<Order> findByCustomerPhoneContaining(String customerPhone, Pageable pageable);
}