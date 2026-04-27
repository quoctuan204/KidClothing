package com.vlu.kidclothing.config;

import com.vlu.kidclothing.dto.CartItem;
import com.vlu.kidclothing.service.CartService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/cart")
public class CartRestController {

    @Autowired
    private CartService cartService;

    // API này trả về duy nhất 1 con số: Tổng số lượng sản phẩm trong giỏ
    @GetMapping("/count")
    public ResponseEntity<Integer> getCartCount() {
        int count = 0;
        if (cartService != null && cartService.getCartItems() != null) {
            count = cartService.getCartItems().stream().mapToInt(CartItem::getQuantity).sum();
        }
        return ResponseEntity.ok(count);
    }

    // API xóa sản phẩm khỏi giỏ hàng bằng AJAX
    @GetMapping("/remove/{id}")
    public ResponseEntity<Map<String, Object>> removeItem(@PathVariable("id") Integer id) {
        // Gọi hàm xóa trong CartService 
        // LƯU Ý: Đổi tên hàm "remove(id)" cho khớp với tên hàm thực tế trong CartService của bạn (ví dụ: removeProduct, deleteItem...)
        cartService.remove(id); 

        // Tính toán lại số lượng và tổng tiền sau khi xóa
        int count = 0;
        if (cartService.getCartItems() != null) {
            count = cartService.getCartItems().stream().mapToInt(CartItem::getQuantity).sum();
        }
        double totalAmount = cartService.getFinalAmount();

        // Trả về JSON để Javascript cập nhật giao diện
        Map<String, Object> response = new HashMap<>();
        response.put("count", count);
        response.put("totalAmount", totalAmount);
        
        return ResponseEntity.ok(response);
    }

    // API cập nhật số lượng sản phẩm (Tăng/Giảm) bằng AJAX
    @GetMapping("/update/{id}")
    public ResponseEntity<Map<String, Object>> updateQuantity(
            @PathVariable("id") Integer id,
            @RequestParam("qty") int qty) {
        
        // Gọi hàm cập nhật số lượng trong CartService
        // LƯU Ý: Tùy vào tên hàm thực tế trong CartService của bạn (VD: update, updateQuantity...)
        cartService.update(id, qty);

        int count = 0;
        double itemTotal = 0.0;
        
        if (cartService.getCartItems() != null) {
            count = cartService.getCartItems().stream().mapToInt(CartItem::getQuantity).sum();
            
            // Lấy ra tổng tiền của riêng món hàng này sau khi đổi số lượng
            for (CartItem item : cartService.getCartItems()) {
                if (item.getProductId().equals(id)) {
                    itemTotal = item.getPrice() * item.getQuantity();
                    break;
                }
            }
        }

        Map<String, Object> response = new HashMap<>();
        response.put("count", count);
        response.put("totalAmount", cartService.getFinalAmount());
        response.put("itemTotal", itemTotal);
        
        return ResponseEntity.ok(response);
    }
}