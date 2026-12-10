package com.eduplan.controller;

import com.eduplan.entity.Subject;
import com.eduplan.repository.SubjectRepository;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/subjects")
public class SubjectController {

    private final SubjectRepository subjectRepository;

    public SubjectController(SubjectRepository subjectRepository) {
        this.subjectRepository = subjectRepository;
    }

    // Xem danh sách môn học
    @GetMapping
    public String listSubjects(
            @RequestParam(required = false) String add,
            Model model) {

        model.addAttribute("subjects", subjectRepository.findAll());
        model.addAttribute("subject", new Subject());
        model.addAttribute("editing", false);

        if ("true".equals(add)) {
            model.addAttribute("openModal", true);
        }

        return "subjects";
    }

    // Thêm hoặc cập nhật môn học
    @PostMapping("/save")
    public String saveSubject(@ModelAttribute Subject subject, Model model) {

        if (subject.getSubjectName() == null ||
                subject.getSubjectName().trim().isEmpty() ||
                subject.getSubjectCode() == null ||
                subject.getSubjectCode().trim().isEmpty()) {

            model.addAttribute("error", "Vui lòng nhập tên và mã môn học.");
            model.addAttribute("subjects", subjectRepository.findAll());
            model.addAttribute("editing", subject.getId() != null);
            model.addAttribute("subject", subject);
            model.addAttribute("openModal", true);
            return "subjects";
        }

        String code = subject.getSubjectCode().trim().toUpperCase();

        boolean duplicate = subjectRepository.findBySubjectCode(code)
                .filter(existing -> !existing.getId().equals(subject.getId()))
                .isPresent();

        if (duplicate) {
            model.addAttribute("error", "Mã môn học đã tồn tại.");
            model.addAttribute("subjects", subjectRepository.findAll());
            model.addAttribute("editing", subject.getId() != null);
            model.addAttribute("subject", subject);
            model.addAttribute("openModal", true);
            return "subjects";
        }

        subject.setSubjectName(subject.getSubjectName().trim());
        subject.setSubjectCode(code);

        if (subject.getSubjectType() == null ||
                subject.getSubjectType().isBlank()) {
            subject.setSubjectType("Bắt buộc");
        }

        if (subject.getCredits() == null || subject.getCredits() < 1) {
            subject.setCredits(3);
        }

        subjectRepository.save(subject);

        return "redirect:/subjects";
    }

    // Mở màn hình chỉnh sửa
    @GetMapping("/edit/{id}")
    public String editSubject(@PathVariable Long id, Model model) {

        Subject subject = subjectRepository.findById(id).orElse(null);

        if (subject == null) {
            return "redirect:/subjects";
        }

        model.addAttribute("subjects", subjectRepository.findAll());
        model.addAttribute("subject", subject);
        model.addAttribute("editing", true);
        model.addAttribute("openModal", true);

        return "subjects";
    }

    // Xóa môn học
    @GetMapping("/delete/{id}")
    public String deleteSubject(@PathVariable Long id) {

        if (subjectRepository.existsById(id)) {
            subjectRepository.deleteById(id);
        }

        return "redirect:/subjects";
    }
}
