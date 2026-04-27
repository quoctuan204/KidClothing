package com.vlu.kidclothing.controller.api;

import com.vlu.kidclothing.entity.Order;
import com.vlu.kidclothing.repository.OrderRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

@RestController
@RequestMapping("/api/sepay")
public class SePayWebhookController {

    @Autowired
    private OrderRepository orderRepository;

    // Class DTO để hứng dữ liệu JSON từ SePay gửi về
    public static class SePayTransaction {
        public String gateway;
        public String transactionDate;
        public String accountNumber;
        public Double amountIn;
        public Double amountOut;
        public String transactionContent;
        public String referenceNumber;
    }

    @PostMapping("/webhook")
    public ResponseEntity<String> handleSePayWebhook(@RequestBody SePayTransaction transaction) {
        try {
            // 1. Kiểm tra xem có phải là giao dịch tiền vào không
            if (transaction.amountIn == null || transaction.amountIn <= 0) {
                return ResponseEntity.ok("Không phải giao dịch nhận tiền");
            }

            // 2. Dùng Regex để tìm mã đơn hàng trong nội dung chuyển khoản (VD: "Chuyen tien don hang KID123")
            String content = transaction.transactionContent != null ? transaction.transactionContent.toUpperCase() : "";
            Pattern pattern = Pattern.compile("KID(\\d+)");
            Matcher matcher = pattern.matcher(content);

            if (matcher.find()) {
                // Trích xuất được con số 123
                String orderIdStr = matcher.group(1);
                Integer orderId = Integer.parseInt(orderIdStr);

                // 3. Tìm đơn hàng trong CSDL
                Order order = orderRepository.findById(orderId).orElse(null);
                
                if (order != null) {
                    // 4. Kiểm tra số tiền khách chuyển có đủ hoặc dư so với tổng tiền đơn hàng không
                    if (transaction.amountIn >= order.getTotalPrice()) {
                        
                        // 5. Cập nhật trạng thái đơn hàng thành Đã Thanh Toán
                        if ("PENDING".equals(order.getStatus())) {
                            order.setStatus("PAID"); // Trạng thái mới: Đã thanh toán
                            orderRepository.save(order);
                            System.out.println("✅ [SEPAY] Đã xác nhận thanh toán thành công cho đơn hàng #" + orderId);
                        } else {
                            System.out.println("⚠️ [SEPAY] Đơn hàng #" + orderId + " đã được xử lý trước đó rồi.");
                        }
                        
                    } else {
                        System.out.println("❌ [SEPAY] Đơn hàng #" + orderId + " chuyển THIẾU TIỀN. Cần: " + order.getTotalPrice() + ", Nhận: " + transaction.amountIn);
                        // Có thể tạo thêm trạng thái "PARTIAL_PAID" nếu muốn
                    }
                } else {
                    System.out.println("❌ [SEPAY] Không tìm thấy đơn hàng #" + orderId + " trong hệ thống.");
                }
            } else {
                System.out.println("⚠️ [SEPAY] Không tìm thấy cú pháp KIDxxx trong nội dung CK: " + content);
            }

            return ResponseEntity.ok("Đã tiếp nhận Webhook");
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body("Lỗi xử lý Webhook");
        }
    }
}