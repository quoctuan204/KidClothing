# 🚀 NHẬT KÝ CẬP NHẬT DỰ ÁN KIDCLOTHING (TỔNG HỢP)

Dưới đây là danh sách toàn bộ các tính năng và bản vá lỗi đã được tích hợp vào dự án.

## 1. Xác Thực & Người Dùng (Authentication)
- **OAuth2 Login:** Tích hợp đăng nhập nhanh bằng Google/Facebook (`spring-boot-starter-oauth2-client`).
- **Tự động lưu DB:** Tạo `CustomOAuth2UserService` để tự động trích xuất Email, Tên và lưu vào bảng User kèm mật khẩu mã hóa mặc định khi khách đăng nhập lần đầu.
- **Avatar thông minh:** Tự động lấy ảnh đại diện thật từ Google hoặc tạo ảnh từ chữ cái đầu tiên (`@ModelAttribute userAvatar`).
- **Trang Profile:** Giao diện chia 2 cột (Tab Thông tin & Tab Lịch sử), sử dụng Javascript để chuyển Tab mượt mà.

## 2. Giỏ Hàng & Thanh Toán (Cart & Checkout)
- **AJAX Cart:** Thêm, Sửa số lượng, Xóa sản phẩm khỏi giỏ hàng không cần tải lại trang. Tự động cập nhật số lượng trên Menu.
- **Form Thanh Toán:** Tách riêng trang `/checkout` yêu cầu điền đầy đủ Tên, SĐT, Địa chỉ, Email và Phương thức thanh toán (COD/Chuyển khoản).
- **Tích hợp SePay:** 
  - Tự động sinh mã QR quét thanh toán chuyển khoản với nội dung (Ví dụ: `KID123`).
  - Bắt Webhook tự động cập nhật trạng thái đơn hàng thành `PAID` (Đã thanh toán).

## 3. Quản Lý Đơn Hàng (Order Management)
- **Phía Khách Hàng:**
  - Xem lịch sử đơn hàng kèm trạng thái màu sắc nổi bật.
  - Hủy đơn hàng (Kèm Modal bắt buộc nhập lý do hủy).
  - Xem chi tiết đơn hàng (Có danh sách từng sản phẩm và tính tổng tiền).
- **Phía Admin:**
  - Xem danh sách đơn hàng có Phân trang (Pagination) và Tìm kiếm theo Mã/SĐT.
  - Cập nhật trạng thái đơn hàng (Dropdown).
  - Xem lý do hủy đơn.
  - Xem chi tiết đơn hàng và in hóa đơn ra máy in/PDF.

## 4. Sản Phẩm & Trải Nghiệm Mua Sắm (Products & Shopping)
- **Phân Trang & Tìm Kiếm:** Áp dụng Phân trang (Pagination) cho Trang chủ, Danh mục, Kết quả tìm kiếm và danh sách Admin.
- **Bộ Lọc Sắp Xếp:** Thêm Dropdown sắp xếp theo Mới nhất, Giá tăng/giảm, Tồn kho.
- **Hiển thị thông minh:**
  - Trang chủ hiển thị 1 hàng "Hàng mới lên kệ" và 1 hàng "Bán chạy nhất (HOT)".
  - Chi tiết sản phẩm hiển thị thêm 4 "Sản phẩm liên quan" cùng danh mục.
- **Đánh Giá & Nhận Xét (Review):**
  - Thêm Entity `Review`.
  - Khách hàng có thể vote sao và viết bình luận.
  - Tự động tính Điểm đánh giá trung bình hiển thị ra thẻ sản phẩm (Ví dụ: ★ 4.5).

## 5. Giao Diện Người Dùng (UI/UX)
- **Thanh Menu Sticky:** Tự động ghim trên cùng kèm hiệu ứng kính mờ (backdrop-blur) khi cuộn trang.
- **Banner Marquee:** Dòng chữ chạy quảng cáo khuyến mãi trên cùng.
- **Smooth Scrolling:** Trượt mượt mà lên đầu danh sách khi ấn chuyển trang.
- **Back to Top:** Nút cuộn lên đầu trang tự động hiện khi kéo chuột xuống sâu.

## 6. Trợ Lý Ảo Chatbot (Customer Support)
- **Bong bóng chat:** Tích hợp giao diện Chatbot nổi ở góc dưới màn hình.
- **Kịch bản tự động:**
  - Chào hỏi & Nút gợi ý câu hỏi thường gặp.
  - Hướng dẫn lấy mã giảm giá.
  - Tìm kiếm sản phẩm theo từ khóa (Tự cắt bỏ các từ như "không", "?", "ạ" để tìm chính xác) -> Trả về danh sách kèm Hình ảnh thu nhỏ (Thumbnail).
  - Tra cứu trạng thái đơn hàng thông qua Mã đơn (Kèm bảo mật: Chỉ chủ đơn hàng mới tra được).
  - Tự động gợi ý 3 đơn hàng gần nhất nếu khách không nhớ mã đơn.

## 7. Báo Cáo Thống Kê (Admin Dashboard)
- **Chart.js:** Vẽ 3 biểu đồ: Doanh thu theo tháng (Đường), Tỉ lệ trạng thái đơn (Tròn), Thống kê tổng quan (Cột).
- **Lọc theo ngày:** Thêm Form chọn `startDate` và `endDate` để tự động tính toán lại toàn bộ doanh thu và biểu đồ.

---
*Dự án hoàn thiện với Spring Boot 3, Spring Security, Spring Data JPA, Thymeleaf và Tailwind CSS.*