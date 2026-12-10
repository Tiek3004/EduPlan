
package com.eduplan.controller;

import com.eduplan.entity.LearningDocument;
import com.eduplan.repository.LearningDocumentRepository;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.List;
import java.util.UUID;

@Controller
public class LearningDocumentController {

    private final LearningDocumentRepository repository;

    private final Path uploadPath =
            Paths.get("uploads", "documents").toAbsolutePath().normalize();

    public LearningDocumentController(
            LearningDocumentRepository repository) {
        this.repository = repository;
    }

    // Danh sách tài liệu
    @GetMapping("/documents")
    public String documents(
            @RequestParam(required = false) String keyword,
            Model model) {

        List<LearningDocument> documents;

        if (keyword != null && !keyword.trim().isEmpty()) {
            documents =
                repository.findByTitleContainingIgnoreCaseOrSubjectNameContainingIgnoreCase(
                    keyword.trim(), keyword.trim());
        } else {
            documents = repository.findAll();
        }

        model.addAttribute("documents", documents);
        model.addAttribute("keyword", keyword);

        return "documents";
    }

    // Thêm tài liệu
    @PostMapping("/documents/save")
    public String saveDocument(
            @RequestParam String title,
            @RequestParam String subjectName,
            @RequestParam String documentType,
            @RequestParam(required = false) String description,
            @RequestParam("file") MultipartFile file,
            Model model) {

        try {
            if (title.trim().isEmpty()) {
                return "redirect:/documents?error=title";
            }

            if (file.isEmpty()) {
                return "redirect:/documents?error=file";
            }

            String originalName = file.getOriginalFilename();

            if (originalName == null || originalName.isBlank()) {
                return "redirect:/documents?error=file";
            }

            originalName = Paths.get(originalName).getFileName().toString();

            String extension = "";

            int dotIndex = originalName.lastIndexOf(".");

            if (dotIndex >= 0) {
                extension = originalName.substring(dotIndex).toLowerCase();
            }

            List<String> allowedExtensions = List.of(
                ".pdf", ".doc", ".docx", ".ppt", ".pptx",
                ".txt", ".jpg", ".jpeg", ".png"
            );

            if (!allowedExtensions.contains(extension)) {
                return "redirect:/documents?error=type";
            }

            if (file.getSize() > 10 * 1024 * 1024) {
                return "redirect:/documents?error=size";
            }

            Files.createDirectories(uploadPath);

            String storedName = UUID.randomUUID() + extension;

            Path destination = uploadPath.resolve(storedName).normalize();

            if (!destination.startsWith(uploadPath)) {
                return "redirect:/documents?error=file";
            }

            Files.copy(file.getInputStream(), destination);

            LearningDocument document = new LearningDocument();

            document.setTitle(title.trim());
            document.setSubjectName(subjectName.trim());
            document.setDocumentType(documentType);
            document.setDescription(description);
            document.setOriginalFileName(originalName);
            document.setStoredFileName(storedName);

            repository.save(document);

            return "redirect:/documents?success=1";

        } catch (IOException e) {
            e.printStackTrace();
            return "redirect:/documents?error=upload";
        }
    }

    // Tải tài liệu
    @GetMapping("/documents/download/{id}")
    public ResponseEntity<Resource> downloadDocument(
            @PathVariable Long id) {

        LearningDocument document = repository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Không tìm thấy tài liệu"));

        Path filePath = uploadPath.resolve(
                document.getStoredFileName()).normalize();

        if (!filePath.startsWith(uploadPath)
                || !Files.exists(filePath)) {
            return ResponseEntity.notFound().build();
        }

        Resource resource = new FileSystemResource(filePath);

        String encodedName = URLEncoder.encode(
                document.getOriginalFileName(),
                StandardCharsets.UTF_8
        ).replace("+", "%20");

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename*=UTF-8''" + encodedName)
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(resource);
    }

    // Xóa tài liệu
    @PostMapping("/documents/delete/{id}")
    public String deleteDocument(@PathVariable Long id) {

        repository.findById(id).ifPresent(document -> {

            Path filePath = uploadPath.resolve(
                    document.getStoredFileName()).normalize();

            try {
                if (filePath.startsWith(uploadPath)) {
                    Files.deleteIfExists(filePath);
                }
            } catch (IOException e) {
                e.printStackTrace();
            }

            repository.delete(document);
        });

        return "redirect:/documents?deleted=1";
    }
}
