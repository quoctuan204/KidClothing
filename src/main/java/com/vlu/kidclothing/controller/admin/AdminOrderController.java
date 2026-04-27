package com.vlu.kidclothing.controller.admin;

import com.vlu.kidclothing.service.OrderService;

import com.vlu.kidclothing.entity.Order;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.PathVariable;

@Controller
@RequestMapping("/admin/orders")
public class AdminOrderController {

    @Autowired
    private OrderService orderService;

    @GetMapping
    public String listOrders(
            @RequestParam(value = "keyword", required = false) String keyword,
            @RequestParam(value = "page", defaultValue = "1") int page,
            Model model) {
            
        int pageSize = 10; // Hiển thị 10 đơn hàng trên 1 trang
        Page<Order> pageInfo = orderService.getPaginatedSearchOrders(keyword, page, pageSize);

        model.addAttribute("orders", pageInfo.getContent()); // Lấy danh sách để hiển thị
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", pageInfo.getTotalPages());
        model.addAttribute("totalItems", pageInfo.getTotalElements());
        model.addAttribute("keyword", keyword);
        
        return "admin/orders";
    }

    @GetMapping("/{id}")
    public String viewOrderDetails(@PathVariable("id") Integer id, Model model) {
        Order order = orderService.getOrderById(id);
        if (order == null) return "redirect:/admin/orders";
        model.addAttribute("order", order);
        return "admin/order-detail";
    }

    @PostMapping("/update-status")
    public String updateOrderStatus(@RequestParam("orderId") Integer orderId, @RequestParam("status") String status) {
        orderService.updateOrderStatus(orderId, status);
        return "redirect:/admin/orders";
    }
}