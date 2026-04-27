package com.vlu.kidclothing.config;

import com.vlu.kidclothing.entity.User;
import com.vlu.kidclothing.repository.UserRepository;
import com.vlu.kidclothing.service.CartService;
import com.vlu.kidclothing.dto.CartItem;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;
import java.security.Principal;

@ControllerAdvice
public class GlobalControllerAdvice {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CartService cartService;

    @ModelAttribute("currentUser")
    public User getCurrentUser(Principal principal) {
        if (principal != null) {
            String username = principal.getName();
            
            // Lấy email nếu là tài khoản Google
            if (principal instanceof org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken) {
                org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken oauthToken = 
                    (org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken) principal;
                String email = oauthToken.getPrincipal().getAttribute("email");
                if (email != null) username = email;
            }
            
            return userRepository.findByUsername(username).orElse(null);
        }
        return null;
    }

    // Biến "userAvatar" tự động lấy ảnh Google thật hoặc tạo ảnh mặc định
    @ModelAttribute("userAvatar")
    public String getUserAvatar(Principal principal) {
        if (principal != null) {
            // Nếu đăng nhập bằng Google, lấy đường dẫn ảnh thật
            if (principal instanceof org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken) {
                org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken oauthToken = 
                    (org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken) principal;
                String picture = oauthToken.getPrincipal().getAttribute("picture");
                if (picture != null) return picture;
            }
            
            // Nếu là tài khoản thường, dùng API tạo ảnh từ chữ cái đầu tiên
            return "https://ui-avatars.com/api/?name=" + principal.getName() + "&background=random";
        }
        return null;
    }

    // Biến "cartItemCount" sẽ tự động được gửi tới tất cả các trang HTML
    @ModelAttribute("cartItemCount")
    public int getCartItemCount() {
        if (cartService != null && cartService.getCartItems() != null) {
            // Tính tổng số lượng các món trong giỏ (VD: 2 áo + 1 quần = 3)
            return cartService.getCartItems().stream().mapToInt(CartItem::getQuantity).sum();
        }
        return 0;
    }
}