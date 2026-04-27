package com.vlu.kidclothing.controller.admin;

import com.vlu.kidclothing.entity.Order;
import com.vlu.kidclothing.repository.OrderRepository;
import com.vlu.kidclothing.repository.ProductRepository;
import com.vlu.kidclothing.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDate;
import java.util.List;

@Controller
public class AdminDashboardController {

    @Autowired private OrderRepository orderRepository;
    @Autowired private ProductRepository productRepository;
    @Autowired private UserRepository userRepository;

    @GetMapping("/admin/dashboard")
    public String dashboard(
            @RequestParam(value = "startDate", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(value = "endDate", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            Model model) {
            
        List<Order> allOrders = orderRepository.findAll();

        // Lọc đơn hàng theo khoảng thời gian nếu Admin có chọn
        if (startDate != null) {
            allOrders = allOrders.stream().filter(o -> o.getCreatedAt() != null && !o.getCreatedAt().toLocalDate().isBefore(startDate)).toList();
        }
        if (endDate != null) {
            allOrders = allOrders.stream().filter(o -> o.getCreatedAt() != null && !o.getCreatedAt().toLocalDate().isAfter(endDate)).toList();
        }

        // Thống kê số lượng
        model.addAttribute("totalOrders", allOrders.size());
        model.addAttribute("totalProducts", productRepository.count());
        model.addAttribute("totalUsers", userRepository.count());

        // Tính tổng doanh thu (Chỉ tính các đơn hàng đã hoàn thành - DELIVERED)
        double revenue = allOrders.stream()
                .filter(o -> "DELIVERED".equals(o.getStatus()))
                .mapToDouble(o -> o.getTotalPrice() != null ? o.getTotalPrice() : 0)
                .sum();
        model.addAttribute("totalRevenue", revenue);

        // Đếm trạng thái đơn hàng để vẽ biểu đồ tròn
        long pendingCount = allOrders.stream().filter(o -> "PENDING".equals(o.getStatus())).count();
        long deliveredCount = allOrders.stream().filter(o -> "DELIVERED".equals(o.getStatus())).count();
        long cancelledCount = allOrders.stream().filter(o -> "CANCELLED".equals(o.getStatus())).count();
        model.addAttribute("pendingCount", pendingCount);
        model.addAttribute("deliveredCount", deliveredCount);
        model.addAttribute("cancelledCount", cancelledCount);

        // Tính doanh thu theo từng tháng trong năm nay để vẽ biểu đồ đường
        double[] monthlyRevenue = new double[12];
        allOrders.stream()
                .filter(o -> "DELIVERED".equals(o.getStatus()) && o.getCreatedAt() != null)
                .forEach(o -> {
                    int month = o.getCreatedAt().getMonthValue() - 1; // Mảng tính từ 0
                    monthlyRevenue[month] += o.getTotalPrice() != null ? o.getTotalPrice() : 0;
                });
        model.addAttribute("monthlyRevenue", monthlyRevenue);
        model.addAttribute("startDate", startDate);
        model.addAttribute("endDate", endDate);

        return "admin/dashboard";
    }
}