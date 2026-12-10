
package com.eduplan.controller;

import com.eduplan.entity.Task;
import com.eduplan.repository.TaskRepository;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@Controller
@RequestMapping("/tasks")
public class TaskController {

    private final TaskRepository taskRepository;

    public TaskController(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    @GetMapping
    public String tasks(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String subjectName,
            @RequestParam(required = false) LocalDate deadline,
            @RequestParam(required = false) String priority,
            @RequestParam(required = false) String status,
            Model model) {

        if (keyword != null && keyword.isBlank()) {
            keyword = null;
        }

        if (subjectName != null && subjectName.isBlank()) {
            subjectName = null;
        }

        if (priority != null && priority.isBlank()) {
            priority = null;
        }

        if (status != null && status.isBlank()) {
            status = null;
        }

        List<Task> tasks = taskRepository.searchTasks(
                keyword, subjectName, deadline, priority, status);

        List<Task> allTasks = taskRepository.findAll();

        List<String> subjects = allTasks.stream()
                .map(Task::getSubjectName)
                .filter(s -> s != null && !s.isBlank())
                .distinct()
                .sorted()
                .toList();

        long completedTasks = allTasks.stream()
                .filter(t -> "Hoàn thành".equals(t.getStatus()))
                .count();

        model.addAttribute("tasks", tasks);
        model.addAttribute("subjects", subjects);

        model.addAttribute("keyword", keyword);
        model.addAttribute("subjectName", subjectName);
        model.addAttribute("deadline", deadline);
        model.addAttribute("priority", priority);
        model.addAttribute("status", status);

        model.addAttribute("totalTasks", allTasks.size());
        model.addAttribute("completedTasks", completedTasks);
        model.addAttribute("today", LocalDate.now());

        return "tasks";
    }

    @PostMapping("/status/{id}")
    public String updateStatus(
            @PathVariable Long id,
            @RequestParam String status) {

        if (!List.of(
                "Chưa hoàn thành",
                "Đang thực hiện",
                "Hoàn thành"
        ).contains(status)) {
            return "redirect:/tasks";
        }

        Task task = taskRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Không tìm thấy nhiệm vụ"));

        task.setStatus(status);

        taskRepository.save(task);

        return "redirect:/tasks";
    }

    @PostMapping("/delete/{id}")
    public String deleteTask(@PathVariable Long id) {

        taskRepository.deleteById(id);

        return "redirect:/tasks";
    }
}
