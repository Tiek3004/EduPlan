package com.eduplan.config;

import jakarta.servlet.http.HttpSession;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http)
            throws Exception {

        http
            .authorizeHttpRequests(auth -> auth
                .requestMatchers(
                    "/",
                    "/login",
                    "/register",
                    "/css/**",
                    "/js/**",
                    "/images/**",
                    "/favicon.ico"
                ).permitAll()
                .anyRequest().permitAll()
            )

            // Đăng nhập email và mật khẩu do LoginController xử lý
            .formLogin(form -> form.disable())

            // Đăng nhập Google và GitHub
            .oauth2Login(oauth -> oauth
                .loginPage("/login")
                .successHandler(oAuth2SuccessHandler())
            )

            // Tạm tắt CSRF để tương thích form đăng nhập hiện tại
            .csrf(csrf -> csrf.disable());

        return http.build();
    }

    @Bean
    public AuthenticationSuccessHandler oAuth2SuccessHandler() {

        return (request, response, authentication) -> {

            OAuth2User user =
                    (OAuth2User) authentication.getPrincipal();

            // Lấy tên người dùng
            String name = user.getAttribute("name");

            // Google có thể trả preferred_username
            if (name == null || name.isBlank()) {
                name = user.getAttribute("preferred_username");
            }

            // GitHub thường trả login
            if (name == null || name.isBlank()) {
                name = user.getAttribute("login");
            }

            // Lấy email
            String email = user.getAttribute("email");

            // Lưu session
            HttpSession session = request.getSession();

            session.setAttribute("userName", name);
            session.setAttribute("userEmail", email);

            // Lưu nhà cung cấp đăng nhập
            String provider = "Google";

            if (user.getAttribute("login") != null) {
                provider = "GitHub";
            }

            session.setAttribute("loginProvider", provider);

            // Chuyển về trang chủ
            response.sendRedirect("/dashboard");
        };
    }
}