package com.vlu.kidclothing.service;

import com.vlu.kidclothing.entity.User;
import com.vlu.kidclothing.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.user.DefaultOAuth2User;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.context.annotation.Lazy;

@Service
public class CustomOAuth2UserService extends DefaultOAuth2UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    @Lazy
    private PasswordEncoder passwordEncoder;

    @Override
    public OAuth2User loadUser(OAuth2UserRequest userRequest) throws OAuth2AuthenticationException {
        // Lấy đối tượng user mặc định mà Spring Security parse từ Google
        OAuth2User oAuth2User = super.loadUser(userRequest);

        // DEBUG: In ra log để xem Google trả về những gì
        System.out.println("=== THÔNG TIN TỪ GOOGLE ===");
        System.out.println(oAuth2User.getAttributes());

        // Trích xuất thông tin
        String email = oAuth2User.getAttribute("email");
        String name = oAuth2User.getAttribute("name");

        if (email != null) {
            // Kiểm tra xem User này đã tồn tại trong CSDL chưa (dùng email làm username)
            User user = userRepository.findByUsername(email).orElse(null);

            if (user == null) {
                user = new User();
                user.setUsername(email); // Dùng chính email làm username để đảm bảo duy nhất
                user.setEmail(email);
                user.setFullName(name != null ? name : "Người dùng tự động");
                user.setPassword(passwordEncoder.encode("123456")); // Mật khẩu ảo được mã hóa chuẩn
                user.setRole("USER");
                user.setPhone("Chưa cập nhật"); // FIX LỖI: Thêm số ĐT mặc định để Database không báo lỗi NOT NULL
                user.setMembershipTier("MEMBER");
                
                try {
                    userRepository.save(user);
                    System.out.println("Đã lưu user mới từ Google vào DB thành công!");
                } catch (Exception e) {
                    System.out.println("LỖI CRASH KHI LƯU USER GOOGLE VÀO DB: " + e.getMessage());
                }
            }

            // Bắt buộc đổi Name mặc định thành "email" để đồng bộ với cơ chế principal.getName() hiện tại của ứng dụng
            return new DefaultOAuth2User(oAuth2User.getAuthorities(), oAuth2User.getAttributes(), "email");
        }

        return oAuth2User;
    }
}