package com.eduplan.controller;

import com.eduplan.repository.SubjectRepository;
import com.eduplan.repository.TaskRepository;
import com.eduplan.repository.PlanRepository;
import com.eduplan.repository.LearningDocumentRepository;
import com.eduplan.repository.AccountRepository;
import com.eduplan.repository.ScheduleRepository;

import com.eduplan.entity.Task;
import com.eduplan.entity.Plan;
import com.eduplan.entity.LearningDocument;
import com.eduplan.entity.Account;
import com.eduplan.entity.Schedule;

import jakarta.servlet.http.HttpSession;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.time.LocalDate;
import java.time.DayOfWeek;
import java.util.List;
import java.util.Comparator;

@Controller
public class PageController {

    private final SubjectRepository subjectRepository;
    private final TaskRepository taskRepository;
    private final PlanRepository planRepository;
    private final LearningDocumentRepository documentRepository;
    private final AccountRepository accountRepository;
    private final ScheduleRepository scheduleRepository;

    public PageController(
            SubjectRepository subjectRepository,
            TaskRepository taskRepository,
            PlanRepository planRepository,
            LearningDocumentRepository documentRepository,
            AccountRepository accountRepository,
            ScheduleRepository scheduleRepository) {

        this.subjectRepository = subjectRepository;
        this.taskRepository = taskRepository;
        this.planRepository = planRepository;
        this.documentRepository = documentRepository;
        this.accountRepository = accountRepository;
        this.scheduleRepository = scheduleRepository;
    }

    @GetMapping("/")
    public String home() {
        return "redirect:/login";
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model, HttpSession session) {

        // Tên người dùng
        String userName = (String) session.getAttribute("userName");

        model.addAttribute("userName",
                userName != null ? userName : "Sinh viên");

        // Tài khoản đang đăng nhập
        Object accountId = session.getAttribute("accountId");

        Account account = null;

        if (accountId != null) {
            try {
                Long id = Long.valueOf(accountId.toString());

                account = accountRepository.findById(id)
                        .orElse(null);

            } catch (NumberFormatException e) {
                account = null;
            }
        }

        model.addAttribute("account", account);

        // Tổng số môn học
        model.addAttribute("subjectCount",
                subjectRepository.findAll().size());

        // Nhiệm vụ
        List<Task> tasks = taskRepository.findAll();

        long pendingTasks = tasks.stream()
                .filter(task -> task.getStatus() != null)
                .filter(task -> !task.getStatus().equals("Hoàn thành"))
                .count();

        model.addAttribute("taskCount", pendingTasks);
        model.addAttribute("upcomingTasks", tasks);

        // Kế hoạch
        List<Plan> plans = planRepository.findAll();

        model.addAttribute("plans", plans);

        int progress = 0;

        if (!plans.isEmpty()) {
            progress = (int) plans.stream()
                    .mapToInt(Plan::getProgress)
                    .average()
                    .orElse(0);
        }

        model.addAttribute("progress", progress);

        // Tài liệu học tập mới nhất
        List<LearningDocument> documents =
                documentRepository.findAll();

        documents.sort(
                Comparator.comparing(
                        LearningDocument::getUploadDate,
                        Comparator.nullsLast(
                                Comparator.reverseOrder()
                        )
                )
        );

        model.addAttribute("recentDocuments",
                documents.stream().limit(5).toList());

        // LỊCH HỌC HÔM NAY
        LocalDate today = LocalDate.now();

        // Java: Thứ 2 = 1, Chủ nhật = 7
        int todayDayOfWeek = today.getDayOfWeek().getValue();

        List<Schedule> todaySchedules =
                scheduleRepository.findAll().stream()

                // Lọc đúng thứ hôm nay
                .filter(schedule ->
                        schedule.getDayOfWeek() != null
                        && schedule.getDayOfWeek() == todayDayOfWeek)

                // Ngày bắt đầu: null hoặc đã bắt đầu
                .filter(schedule ->
                        schedule.getStartDate() == null
                        || !today.isBefore(schedule.getStartDate()))

                // Ngày kết thúc: null hoặc chưa kết thúc
                .filter(schedule ->
                        schedule.getEndDate() == null
                        || !today.isAfter(schedule.getEndDate()))

                // Sắp xếp theo giờ bắt đầu
                .sorted(Comparator.comparing(
                        Schedule::getStartTime,
                        Comparator.nullsLast(Comparator.naturalOrder())
                ))

                .toList();

        model.addAttribute("todaySchedules", todaySchedules);

        return "home";
    }
}