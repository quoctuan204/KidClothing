package com.vlu.kidclothing.config;

import com.vlu.kidclothing.entity.Order;
import com.vlu.kidclothing.entity.Product;
import com.vlu.kidclothing.entity.User;
import com.vlu.kidclothing.repository.UserRepository;
import com.vlu.kidclothing.service.OrderService;
import com.vlu.kidclothing.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.security.Principal;

@RestController
@RequestMapping("/api/chat")
public class ChatbotRestController {

    @Autowired private ProductService productService;
    @Autowired private OrderService orderService;
    @Autowired private UserRepository userRepository;

    @PostMapping
    public ResponseEntity<Map<String, String>> handleChatMessage(@RequestBody Map<String, String> payload, Principal principal) {
        String message = payload.get("message").trim().toLowerCase();
        StringBuilder responseHtml = new StringBuilder();

        // 1. Kịch bản: Khách chào hỏi
        if (message.equals("hi") || message.equals("hello") || message.equals("chào") || message.equals("xin chào")) {
            return ResponseEntity.ok(Map.of("reply", "Dạ KidClothing xin chào ba mẹ ạ! Ba mẹ muốn tìm sản phẩm gì hay muốn tra cứu mã đơn hàng nào ạ? (Ví dụ: 'Tìm áo bé trai' hoặc 'Kiểm tra đơn 12')"));
        }

        // 2. Kịch bản: Khách hỏi về mã giảm giá, khuyến mãi
        if (message.contains("mã giảm giá") || message.contains("khuyến mãi") || message.contains("voucher") || message.contains("coupon")) {
            return ResponseEntity.ok(Map.of("reply", "Dạ để nhận mã giảm giá, ba mẹ có thể theo dõi thanh thông báo chạy chữ ở phía trên cùng của trang web ạ. Ngoài ra, khi đăng ký thành viên và thăng hạng (SILVER, GOLD...), hệ thống sẽ tự động giảm giá từ 5% - 15% trực tiếp vào hóa đơn cho ba mẹ luôn đó ạ! 😍"));
        }

        // 3. Kịch bản: Khách tra cứu đơn hàng (Phát hiện có chứa các từ khóa và con số)
        Pattern pattern = Pattern.compile("\\d+");
        Matcher matcher = pattern.matcher(message);
        
        if (message.contains("đơn") || message.contains("kiểm tra") || message.contains("mã") || message.contains("tra cứu")) {
            // Kiểm tra: Nếu chưa đăng nhập thì yêu cầu đăng nhập
            if (principal == null) {
                return ResponseEntity.ok(Map.of("reply", "Dạ, để bảo mật thông tin, ba mẹ phải <a href='/login' class='text-pink-600 font-bold hover:underline'>đăng nhập tại đây</a> thì mới kiểm tra đơn hàng được ạ!"));
            }

            // Lấy thông tin tài khoản đang đăng nhập
            String currentUsername = principal.getName();
            if (principal instanceof org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken) {
                org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken oauthToken = 
                        (org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken) principal;
                String email = oauthToken.getPrincipal().getAttribute("email");
                if (email != null) currentUsername = email;
            }

            if (matcher.find()) {
                Integer orderId = Integer.parseInt(matcher.group()); // Lấy con số đầu tiên ra làm mã đơn
                Order order = orderService.getOrderById(orderId);
                
                if (order != null) {
                    if (order.getUser() == null || !currentUsername.equals(order.getUser().getUsername())) {
                        return ResponseEntity.ok(Map.of("reply", "Dạ, hệ thống bảo mật từ chối truy cập. Đơn hàng <b>#" + orderId + "</b> không thuộc tài khoản này, ba mẹ vui lòng kiểm tra lại nhé!"));
                    }

                    String status = "";
                    switch (order.getStatus()) {
                        case "PENDING": status = "Đang xử lý (Chờ xác nhận)"; break;
                        case "DELIVERED": status = "Đã giao hàng thành công"; break;
                        case "CANCELLED": status = "Đã bị hủy"; break;
                        case "PAID": status = "Đã thanh toán trước, đang chuẩn bị giao"; break;
                        default: status = order.getStatus();
                    }
                    responseHtml.append("Dạ, đơn hàng <b>#").append(orderId).append("</b> của ba mẹ hiện đang ở trạng thái: <span class='text-pink-600 font-bold'>").append(status).append("</span>.<br>Tổng tiền: ").append(String.format("%,.0f", order.getTotalPrice())).append("đ.");
                } else {
                    responseHtml.append("Dạ, hệ thống không tìm thấy đơn hàng nào có mã <b>#").append(orderId).append("</b> ạ. Ba mẹ vui lòng kiểm tra lại giúp shop nhé!");
                }
            } else {
                // Khách không cung cấp mã đơn -> Gợi ý 3 đơn gần nhất
                User user = userRepository.findByUsername(currentUsername).orElse(null);
                if (user != null) {
                    List<Order> userOrders = orderService.getOrdersByUser(user);
                    if (userOrders.isEmpty()) {
                        responseHtml.append("Dạ, hiện tại ba mẹ chưa có đơn hàng nào tại KidClothing ạ. Ba mẹ hãy dạo quanh shop để chọn đồ cho bé nhé!");
                    } else {
                        responseHtml.append("Dạ em không thấy mã đơn cụ thể, đây là 3 đơn hàng gần nhất của ba mẹ ạ:<br><ul class='mt-2 space-y-2'>");
                        int limit = Math.min(userOrders.size(), 3);
                        for (int i = 0; i < limit; i++) {
                            Order o = userOrders.get(i);
                            String status = o.getStatus().equals("PENDING") ? "Đang xử lý" :
                                            o.getStatus().equals("DELIVERED") ? "Đã giao" :
                                            o.getStatus().equals("CANCELLED") ? "Đã hủy" :
                                            o.getStatus().equals("PAID") ? "Đã thanh toán" : o.getStatus();
                            responseHtml.append("<li class='text-xs bg-pink-50 p-2 rounded-lg border border-pink-100'>")
                                        .append("<a href='/order/").append(o.getId()).append("' class='text-pink-600 font-bold hover:underline'>Đơn #").append(o.getId()).append("</a> - ")
                                        .append(String.format("%,.0f", o.getTotalPrice())).append("đ<br>")
                                        .append("Trạng thái: <span class='font-bold text-gray-700'>").append(status).append("</span>")
                                        .append("</li>");
                        }
                        responseHtml.append("</ul><br><a href='/profile' class='text-[10px] text-blue-500 hover:underline'>Vào Hồ sơ để xem tất cả lịch sử...</a>");
                    }
                }
            }
            return ResponseEntity.ok(Map.of("reply", responseHtml.toString()));
        }

        // 4. Kịch bản: Khách tìm kiếm sản phẩm
        String searchKeyword = message.replace("tìm", "").replace("mua", "").replace("có bán", "").replace("không", "").replace("?", "").replace("ạ", "").trim();
        List<Product> products = productService.searchProducts(searchKeyword, "newest");
        
        if (!products.isEmpty()) {
            responseHtml.append("Dạ đây là một số mẫu <b>").append(searchKeyword).append("</b> em tìm được cho ba mẹ ạ:<br><ul class='mt-2 space-y-2'>");
            int limit = Math.min(products.size(), 3); // Chỉ hiển thị tối đa 3 món để không tràn khung chat
            for (int i = 0; i < limit; i++) {
                Product p = products.get(i);
                responseHtml.append("<li class='flex items-center gap-3 text-xs bg-pink-50 p-2 rounded-lg border border-pink-100'>");
                String imageUrl = (p.getImage() != null && !p.getImage().isEmpty()) ? p.getImage() : "https://via.placeholder.com/40";
                responseHtml.append("<img src='").append(imageUrl).append("' class='w-10 h-10 object-cover rounded shadow-sm border border-white flex-shrink-0'>");
                responseHtml.append("<div><a href='/product/").append(p.getId()).append("' class='text-pink-600 font-bold hover:underline line-clamp-1'>").append(p.getName()).append("</a><div class='mt-0.5 text-gray-500'>Giá: <span class='font-bold text-gray-800'>").append(String.format("%,.0f", p.getPrice())).append("đ</span></div></div></li>");
            }
            responseHtml.append("</ul><br><a href='/search?keyword=").append(searchKeyword).append("' class='text-[10px] text-blue-500 hover:underline'>Xem tất cả kết quả...</a>");
        } else {
            responseHtml.append("Dạ hiện tại shop em chưa có sản phẩm nào khớp với từ khóa '<b>").append(searchKeyword).append("</b>' ạ. Ba mẹ thử tìm từ khóa khác xem sao nhé!");
        }
        return ResponseEntity.ok(Map.of("reply", responseHtml.toString()));
    }
}