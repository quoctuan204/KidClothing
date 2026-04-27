package com.vlu.kidclothing.controller.user;

import com.vlu.kidclothing.entity.User;
import com.vlu.kidclothing.repository.UserRepository;
import com.vlu.kidclothing.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import java.security.Principal;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
public class AuthController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private OrderService orderService;

    @GetMapping("/login")
    public String showLoginForm() {
        return "user/login";
    }

    @GetMapping("/register")
    public String showRegisterForm() {
        return "user/register";
    }

    @PostMapping("/register")
    public String processRegister(@RequestParam("username") String username,
                                  @RequestParam("password") String password,
                                  @RequestParam("email") String email,
                                  @RequestParam("phone") String phone,
                                  @RequestParam("fullName") String fullName,
                                  Model model) {
        if (password.length() < 6) {
            model.addAttribute("error", "Mật khẩu phải dài trên 6 ký tự!");
            return "user/register";
        }
        if (userRepository.findByUsername(username).isPresent()) {
            model.addAttribute("error", "Tên đăng nhập đã tồn tại!");
            return "user/register";
        }

        User newUser = new User();
        newUser.setUsername(username);
        newUser.setPassword(passwordEncoder.encode(password));
        newUser.setEmail(email);
        newUser.setPhone(phone);
        newUser.setFullName(fullName);
        newUser.setRole("USER");
        newUser.setMembershipTier("MEMBER");
        userRepository.save(newUser);
        return "redirect:/login?registered=true";
    }

    @GetMapping("/profile")
    public String viewProfile(Principal principal, Model model) {
        if (principal == null) return "redirect:/login";

        // DEBUG: Xem Principal hiện tại đang là gì
        System.out.println("=== DEBUG TRANG PROFILE ===");
        System.out.println("Tên định danh (Principal) đang truy cập: " + principal.getName());

        String username = principal.getName();

        // KIỂM TRA THÔNG MINH: Nếu đăng nhập bằng Google, trích xuất chính xác Email ra
        if (principal instanceof org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken) {
            org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken oauthToken = 
                (org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken) principal;
            String email = oauthToken.getPrincipal().getAttribute("email");
            if (email != null) {
                username = email;
            }
        }

        User user = userRepository.findByUsername(username).orElse(null);

        if (user == null) {
            System.out.println("CẢNH BÁO: Không tìm thấy user trong DB khớp với: " + username + ". Đẩy về trang đăng nhập.");
            return "redirect:/login?error=account_not_found";
        }

        // PHÂN LUỒNG: Nếu là Admin thì vào thẳng Dashboard
        if (user != null && "ADMIN".equals(user.getRole())) {
            return "redirect:/admin/dashboard";
        }

        model.addAttribute("user", user);
        int discount = 0;
        if(user != null && user.getMembershipTier() != null) {
            switch(user.getMembershipTier()) {
                case "SILVER": discount = 5; break;
                case "GOLD": discount = 10; break;
                case "DIAMOND": discount = 15; break;
                default: discount = 0;
            }
        }
        model.addAttribute("discount", discount);
        
        // Đẩy danh sách lịch sử đơn hàng ra ngoài giao diện
        model.addAttribute("orders", orderService.getOrdersByUser(user));
        
        return "user/profile";
    }

    @GetMapping("/order/{id}")
    public String viewOrderDetails(@PathVariable("id") Integer id, Principal principal, Model model) {
        if (principal == null) return "redirect:/login";
        
        String username = principal.getName();
        if (principal instanceof org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken) {
            org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken oauthToken = 
                (org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken) principal;
            String email = oauthToken.getPrincipal().getAttribute("email");
            if (email != null) username = email;
        }
        
        User user = userRepository.findByUsername(username).orElse(null);
        if (user == null) return "redirect:/login";

        com.vlu.kidclothing.entity.Order order = orderService.getOrderById(id);
        // Bảo mật: Đảm bảo đơn hàng này thuộc về user đang đăng nhập
        if (order == null || order.getUser() == null || !order.getUser().getId().equals(user.getId())) {
            return "redirect:/profile";
        }
        
        model.addAttribute("order", order);
        return "user/order-detail";
    }

    // Xử lý yêu cầu hủy đơn hàng từ khách hàng
    @PostMapping("/order/cancel")
    public String cancelOrder(@RequestParam("orderId") Integer orderId, @RequestParam(value = "cancelReason", required = false) String cancelReason) {
        orderService.cancelOrder(orderId, cancelReason);
        return "redirect:/profile";
    }
}