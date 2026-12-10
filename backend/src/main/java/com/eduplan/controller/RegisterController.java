package com.eduplan.controller;

import com.eduplan.entity.Account;
import com.eduplan.repository.AccountRepository;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

@Controller
public class RegisterController {

    private final AccountRepository accountRepository;
    private final BCryptPasswordEncoder passwordEncoder =
            new BCryptPasswordEncoder();

    public RegisterController(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    @GetMapping("/register")
    public String showRegister() {
        return "register";
    }

    @PostMapping("/register")
    public String register(
            @RequestParam String fullName,
            @RequestParam String email,
            @RequestParam String password,
            @RequestParam String confirmPassword,
            Model model) {

        if (fullName.trim().length() < 2) {
            model.addAttribute("error", "Họ tên phải có ít nhất 2 ký tự.");
            return "register";
        }

        if (password.length() < 8) {
            model.addAttribute("error", "Mật khẩu phải có ít nhất 8 ký tự.");
            return "register";
        }

        if (!password.equals(confirmPassword)) {
            model.addAttribute("error", "Mật khẩu xác nhận không khớp.");
            return "register";
        }

        if (accountRepository.existsByEmail(email.trim().toLowerCase())) {
            model.addAttribute("error", "Email này đã được đăng ký.");
            return "register";
        }

        Account account = new Account(
                fullName.trim(),
                email.trim().toLowerCase(),
                passwordEncoder.encode(password)
        );

        accountRepository.save(account);

        return "redirect:/login?registered";
    }
}
