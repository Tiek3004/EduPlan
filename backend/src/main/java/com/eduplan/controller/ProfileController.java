
package com.eduplan.controller;

import com.eduplan.entity.Account;
import com.eduplan.repository.AccountRepository;

import jakarta.servlet.http.HttpSession;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

@Controller
@RequestMapping("/profile")
public class ProfileController {

    private final AccountRepository accountRepository;

    private final BCryptPasswordEncoder passwordEncoder =
            new BCryptPasswordEncoder();

    public ProfileController(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    private Account getLoggedInAccount(HttpSession session) {
        Long accountId = (Long) session.getAttribute("accountId");

        if (accountId == null) {
            return null;
        }

        return accountRepository.findById(accountId).orElse(null);
    }

    @GetMapping
    public String profile(HttpSession session, Model model) {
        Account account = getLoggedInAccount(session);

        if (account == null) {
            return "redirect:/login";
        }

        model.addAttribute("account", account);

        return "profile";
    }

    // CẬP NHẬT THÔNG TIN CÁ NHÂN
    @PostMapping("/update")
    public String updateProfile(
            @RequestParam String fullName,
            @RequestParam String email,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        Account account = getLoggedInAccount(session);

        if (account == null) {
            return "redirect:/login";
        }

        fullName = fullName.trim();
        email = email.trim().toLowerCase();

        if (fullName.isEmpty() || email.isEmpty()) {
            redirectAttributes.addFlashAttribute(
                    "error", "Họ tên và email không được để trống!");
            return "redirect:/profile";
        }

        if (accountRepository.existsByEmail(email)
                && !account.getEmail().equalsIgnoreCase(email)) {
            redirectAttributes.addFlashAttribute(
                    "error", "Email đã được sử dụng!");
            return "redirect:/profile";
        }

        account.setFullName(fullName);
        account.setEmail(email);

        accountRepository.save(account);

        session.setAttribute("userName", fullName);
        session.setAttribute("userEmail", email);

        redirectAttributes.addFlashAttribute(
                "success", "Cập nhật thông tin thành công!");

        return "redirect:/profile";
    }

    // UPLOAD ẢNH ĐẠI DIỆN
    @PostMapping("/upload-avatar")
    public String uploadAvatar(
            @RequestParam("avatar") MultipartFile file,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        Account account = getLoggedInAccount(session);

        if (account == null) {
            return "redirect:/login";
        }

        if (file.isEmpty()) {
            redirectAttributes.addFlashAttribute(
                    "error", "Vui lòng chọn ảnh đại diện!");
            return "redirect:/profile";
        }

        String contentType = file.getContentType();

        if (contentType == null ||
                !(contentType.equals("image/jpeg")
                || contentType.equals("image/png")
                || contentType.equals("image/webp"))) {

            redirectAttributes.addFlashAttribute(
                    "error", "Chỉ được chọn ảnh JPG, PNG hoặc WEBP!");
            return "redirect:/profile";
        }

        if (file.getSize() > 5 * 1024 * 1024) {
            redirectAttributes.addFlashAttribute(
                    "error", "Ảnh không được vượt quá 5MB!");
            return "redirect:/profile";
        }

        try {
            Path uploadPath = Path.of(
                    "frontend/static/uploads/avatars");

            Files.createDirectories(uploadPath);

            String extension;

            switch (contentType) {
                case "image/png":
                    extension = ".png";
                    break;

                case "image/webp":
                    extension = ".webp";
                    break;

                default:
                    extension = ".jpg";
                    break;
            }

            String fileName = UUID.randomUUID() + extension;

            Path filePath = uploadPath.resolve(fileName);

            Files.copy(file.getInputStream(), filePath);

            account.setAvatarPath("/uploads/avatars/" + fileName);

            accountRepository.save(account);

            session.setAttribute(
                    "avatarPath", account.getAvatarPath());

            redirectAttributes.addFlashAttribute(
                    "success", "Cập nhật ảnh đại diện thành công!");

        } catch (IOException e) {
            redirectAttributes.addFlashAttribute(
                    "error", "Có lỗi xảy ra khi tải ảnh lên!");
        }

        return "redirect:/profile";
    }

    // ĐỔI MẬT KHẨU
    @PostMapping("/change-password")
    public String changePassword(
            @RequestParam String oldPassword,
            @RequestParam String newPassword,
            @RequestParam String confirmPassword,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        Account account = getLoggedInAccount(session);

        if (account == null) {
            return "redirect:/login";
        }

        if (!passwordEncoder.matches(
                oldPassword, account.getPassword())) {

            redirectAttributes.addFlashAttribute(
                    "error", "Mật khẩu hiện tại không chính xác!");
            return "redirect:/profile";
        }

        if (newPassword.length() < 6) {
            redirectAttributes.addFlashAttribute(
                    "error", "Mật khẩu mới phải có ít nhất 6 ký tự!");
            return "redirect:/profile";
        }

        if (!newPassword.equals(confirmPassword)) {
            redirectAttributes.addFlashAttribute(
                    "error", "Mật khẩu xác nhận không khớp!");
            return "redirect:/profile";
        }

        account.setPassword(
                passwordEncoder.encode(newPassword));

        accountRepository.save(account);

        redirectAttributes.addFlashAttribute(
                "success", "Đổi mật khẩu thành công!");

        return "redirect:/profile";
    }
}
