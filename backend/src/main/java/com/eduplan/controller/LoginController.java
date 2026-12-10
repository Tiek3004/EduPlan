
package com.eduplan.controller;

import com.eduplan.entity.Account;
import com.eduplan.repository.AccountRepository;

import jakarta.servlet.http.HttpSession;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

@Controller
public class LoginController {

    private final AccountRepository accountRepository;

    private final BCryptPasswordEncoder passwordEncoder =
            new BCryptPasswordEncoder();

    public LoginController(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    @PostMapping("/login")
    public String login(
            @RequestParam String email,
            @RequestParam String password,
            Model model,
            HttpSession session) {

        Account account = accountRepository
                .findByEmail(email.trim().toLowerCase())
                .orElse(null);

        if (account == null ||
                !passwordEncoder.matches(password, account.getPassword())) {

            model.addAttribute(
                    "error",
                    "Email hoặc mật khẩu không chính xác."
            );

            return "login";
        }

     // Lưu thông tin tài khoản vào session
        session.setAttribute("accountId", account.getId());
        session.setAttribute("userName", account.getFullName());
        session.setAttribute("userEmail", account.getEmail());

        return "redirect:/dashboard";
    }
}
