
package com.eduplan.controller;

import com.eduplan.entity.Task;
import com.eduplan.repository.TaskRepository;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Controller
public class StatisticsController {

    private final TaskRepository taskRepository;

    public StatisticsController(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    @GetMapping("/statistics")
    public String statistics(
            @RequestParam(defaultValue = "all") String period,
            Model model) {

        LocalDate today = LocalDate.now();

        List<Task> allTasks = taskRepository.findAll();

        LocalDate startDate = null;

        switch (period) {
            case "today":
                startDate = today;
                break;

            case "week":
                startDate = today.minusDays(6);
                break;

            case "month":
                startDate = today.withDayOfMonth(1);
                break;

            default:
                period = "all";
        }

        final LocalDate filterStart = startDate;

        List<Task> tasks;

        if (filterStart == null) {
            tasks = allTasks;
        } else {
            tasks = allTasks.stream()
                    .filter(task -> task.getDeadline() != null)
                    .filter(task ->
                            !task.getDeadline().isBefore(filterStart)
                            && !task.getDeadline().isAfter(today))
                    .collect(Collectors.toList());
        }

        long total = tasks.size();

        long completed = tasks.stream()
                .filter(task -> "Hoàn thành".equals(task.getStatus()))
                .count();

        long doing = tasks.stream()
                .filter(task -> "Đang thực hiện".equals(task.getStatus()))
                .count();

        long pending = tasks.stream()
                .filter(task -> "Chưa hoàn thành".equals(task.getStatus())
                        || "Chưa bắt đầu".equals(task.getStatus()))
                .count();

        Map<String, Long> subjectStats = tasks.stream()
                .filter(task -> task.getSubjectName() != null
                        && !task.getSubjectName().isBlank())
                .collect(Collectors.groupingBy(
                        Task::getSubjectName,
                        LinkedHashMap::new,
                        Collectors.counting()
                ));

        model.addAttribute("period", period);
        model.addAttribute("total", total);
        model.addAttribute("completed", completed);
        model.addAttribute("doing", doing);
        model.addAttribute("pending", pending);
        model.addAttribute("subjectStats", subjectStats);
        model.addAttribute("today", today);

        return "statistics";
    }
}
