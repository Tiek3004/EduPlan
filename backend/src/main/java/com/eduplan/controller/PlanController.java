package com.eduplan.controller;

import com.eduplan.entity.Plan;
import com.eduplan.entity.Task;
import com.eduplan.repository.PlanRepository;
import com.eduplan.repository.TaskRepository;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
public class PlanController {

    private final PlanRepository planRepository;
    private final TaskRepository taskRepository;

    public PlanController(
            PlanRepository planRepository,
            TaskRepository taskRepository) {
        this.planRepository = planRepository;
        this.taskRepository = taskRepository;
    }

    // Hiển thị danh sách, tìm kiếm và lọc kế hoạch
    @GetMapping("/plans")
    public String listPlans(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String add,
            Model model) {

        List<Plan> plans = planRepository.findAll();

        if (keyword != null && !keyword.trim().isEmpty()) {
            String search = keyword.trim().toLowerCase();

            plans = plans.stream()
                    .filter(p -> p.getTitle() != null
                            && p.getTitle().toLowerCase().contains(search))
                    .toList();
        }

        if (status != null && !status.isEmpty()) {
            plans = plans.stream()
                    .filter(p -> status.equals(p.getStatus()))
                    .toList();
        }

        model.addAttribute("plans", plans);
        model.addAttribute("plan", new Plan());
        model.addAttribute("keyword", keyword);
        model.addAttribute("selectedStatus", status);
        model.addAttribute("editing", false);
        model.addAttribute("openModal", "true".equals(add));

        return "plans";
    }

    // Thêm hoặc cập nhật kế hoạch
    @PostMapping("/plans/save")
    public String savePlan(
            @ModelAttribute Plan plan,
            Model model) {

        if (plan.getTitle() == null
                || plan.getTitle().trim().isEmpty()) {
            return showFormWithError(
                    plan, model, "Vui lòng nhập tên kế hoạch.");
        }

        if (plan.getStartDate() != null
                && plan.getEndDate() != null
                && plan.getEndDate().isBefore(plan.getStartDate())) {
            return showFormWithError(
                    plan, model,
                    "Ngày kết thúc phải sau ngày bắt đầu.");
        }

        if (plan.getProgress() == null) {
            plan.setProgress(0);
        }

        plan.setProgress(
                Math.max(0, Math.min(100, plan.getProgress())));

        if (plan.getProgress() == 100) {
            plan.setStatus("Hoàn thành");
        } else if (plan.getProgress() > 0) {
            plan.setStatus("Đang thực hiện");
        } else {
            plan.setStatus("Chưa bắt đầu");
        }

        plan.setTitle(plan.getTitle().trim());

        planRepository.save(plan);

        return "redirect:/plans";
    }

    // Hiển thị lại form khi có lỗi
    private String showFormWithError(
            Plan plan,
            Model model,
            String error) {

        model.addAttribute("plans", planRepository.findAll());
        model.addAttribute("plan", plan);
        model.addAttribute("editing", plan.getId() != null);
        model.addAttribute("openModal", true);
        model.addAttribute("error", error);
        model.addAttribute("keyword", "");
        model.addAttribute("selectedStatus", "");

        return "plans";
    }

    // Mở form sửa kế hoạch
    @GetMapping("/plans/edit/{id}")
    public String editPlan(
            @PathVariable Long id,
            Model model) {

        Plan plan = planRepository.findById(id).orElse(null);

        if (plan == null) {
            return "redirect:/plans";
        }

        model.addAttribute("plans", planRepository.findAll());
        model.addAttribute("plan", plan);
        model.addAttribute("editing", true);
        model.addAttribute("openModal", true);
        model.addAttribute("keyword", "");
        model.addAttribute("selectedStatus", "");

        return "plans";
    }

    // Xóa kế hoạch
    @GetMapping("/plans/delete/{id}")
    public String deletePlan(
            @PathVariable Long id) {

        if (planRepository.existsById(id)) {
            planRepository.deleteById(id);
        }

        return "redirect:/plans";
    }

    // Xem chi tiết kế hoạch và danh sách nhiệm vụ
    @GetMapping("/plans/detail/{id}")
    public String planDetail(
            @PathVariable Long id,
            Model model) {

        Plan plan = planRepository.findById(id).orElse(null);

        if (plan == null) {
            return "redirect:/plans";
        }

        List<Task> tasks =
                taskRepository.findByPlan_IdOrderByDeadlineAsc(id);

        long totalTasks = tasks.size();

        long completedTasks = tasks.stream()
                .filter(task -> "Hoàn thành".equals(task.getStatus()))
                .count();

        model.addAttribute("plan", plan);
        model.addAttribute("tasks", tasks);
        model.addAttribute("newTask", new Task());
        model.addAttribute("totalTasks", totalTasks);
        model.addAttribute("completedTasks", completedTasks);
        model.addAttribute("progress", plan.getProgress());

        return "plan-detail";
    }

    // Thêm nhiệm vụ mới vào kế hoạch
    @PostMapping("/plans/detail/{id}/tasks/save")
    public String saveTask(
            @PathVariable Long id,
            @ModelAttribute("newTask") Task formTask,
            RedirectAttributes redirectAttributes) {

        Plan plan = planRepository.findById(id).orElse(null);

        if (plan == null) {
            return "redirect:/plans";
        }

        if (formTask.getTaskName() == null
                || formTask.getTaskName().trim().isEmpty()) {

            redirectAttributes.addFlashAttribute(
                    "error", "Vui lòng nhập tên nhiệm vụ!");

            return "redirect:/plans/detail/" + id;
        }

        // Tạo nhiệm vụ mới, không sử dụng ID nhận từ form
        Task task = new Task();

        task.setTaskName(formTask.getTaskName().trim());
        task.setDeadline(formTask.getDeadline());
        task.setSubjectName(formTask.getSubjectName());
        task.setPriority(formTask.getPriority());
        task.setStatus("Chưa hoàn thành");
        task.setPlan(plan);

        taskRepository.save(task);

        redirectAttributes.addFlashAttribute(
                "success", "Thêm nhiệm vụ thành công!");

        return "redirect:/plans/detail/" + id;
    }

    // Cập nhật tiến độ kế hoạch thủ công
    @PostMapping("/plans/update-progress/{id}")
    public String updateProgress(
            @PathVariable Long id,
            @RequestParam int progress,
            RedirectAttributes redirectAttributes) {

        Plan plan = planRepository.findById(id).orElse(null);

        if (plan == null) {
            redirectAttributes.addFlashAttribute(
                    "error", "Không tìm thấy kế hoạch!");

            return "redirect:/plans";
        }

        progress = Math.max(0, Math.min(100, progress));

        plan.setProgress(progress);

        if (progress == 0) {
            plan.setStatus("Chưa bắt đầu");
        } else if (progress == 100) {
            plan.setStatus("Hoàn thành");
        } else {
            plan.setStatus("Đang thực hiện");
        }

        planRepository.save(plan);

        redirectAttributes.addFlashAttribute(
                "success", "Cập nhật tiến độ thành công!");

        return "redirect:/plans/detail/" + id;
    }

    // Đánh dấu nhiệm vụ hoàn thành
    @PostMapping("/tasks/{id}/complete")
    public String completeTask(
            @PathVariable Long id) {

        Task task = taskRepository.findById(id).orElse(null);

        if (task == null) {
            return "redirect:/plans";
        }

        task.setStatus("Hoàn thành");

        taskRepository.save(task);

        if (task.getPlan() != null) {
            return "redirect:/plans/detail/" + task.getPlan().getId();
        }

        return "redirect:/tasks";
    }
}