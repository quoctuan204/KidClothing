package com.vlu.kidclothing.config;

import com.vlu.kidclothing.service.CustomUserDetailsService;
import com.vlu.kidclothing.service.CustomOAuth2UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Autowired
    private CustomUserDetailsService userDetailsService;

    @Autowired
    private CustomOAuth2UserService customOAuth2UserService;

    // Mã hóa mật khẩu
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // Cung cấp thông tin User cho Spring Security
    @Bean
    public DaoAuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
        authProvider.setUserDetailsService(userDetailsService);
        authProvider.setPasswordEncoder(passwordEncoder());
        return authProvider;
    }

    // Cấu hình phân quyền URL
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                // Tắt CSRF để tránh lỗi khi submit form (nếu bạn chưa cấu hình token)
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(authorize -> authorize
                        // Các trang ai cũng vào được
                        .requestMatchers("/", "/search", "/category/**", "/product/**", "/login", "/register", "/css/**", "/js/**", "/images/**", "/api/sepay/webhook", "/api/chat", "/error").permitAll()
                        // Chỉ tài khoản có role ADMIN mới được vào /admin
                        .requestMatchers("/admin/**").hasAuthority("ROLE_ADMIN")
                        // Các request còn lại (như /profile, /checkout) yêu cầu đăng nhập
                        .anyRequest().authenticated()
                )
                .formLogin(form -> form
                        .loginPage("/login") // Custom trang đăng nhập

                        // Đổi true thành false. 
                        // Nếu bị ép đăng nhập (VD: ấn Thêm giỏ hàng), sẽ quay lại giỏ hàng.
                        // Nếu chủ động ấn nút Đăng nhập trên menu, sẽ về trang /profile.
                        .defaultSuccessUrl("/profile", false)

                        .permitAll()
                )
                .oauth2Login(oauth2 -> oauth2
                        .loginPage("/login")
                        .defaultSuccessUrl("/profile", false)
                        // Đăng ký Service xử lý logic tự động lưu Database ở đây
                        .userInfoEndpoint(userInfo -> userInfo
                                .userService(customOAuth2UserService)
                        )
                )
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/") // Đăng xuất xong về trang chủ
                        .permitAll()
                );

        return http.build();
    }
}