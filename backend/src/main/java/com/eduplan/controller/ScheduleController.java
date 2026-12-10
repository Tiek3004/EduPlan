
package com.eduplan.controller;

import com.eduplan.entity.Schedule;
import com.eduplan.repository.ScheduleRepository;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Controller
@RequestMapping("/schedule")
public class ScheduleController {

    private final ScheduleRepository scheduleRepository;

    public ScheduleController(ScheduleRepository scheduleRepository) {
        this.scheduleRepository = scheduleRepository;
    }

    // HIỂN THỊ DANH SÁCH VÀ FORM THÊM / SỬA
    @GetMapping
    public String schedule(
            @RequestParam(required = false) Long editId,
            Model model) {

        model.addAttribute(
                "schedules",
                scheduleRepository.findAllByOrderByDayOfWeekAscStartTimeAsc()
        );

        Schedule editSchedule = new Schedule();
        List<Integer> selectedDays = new ArrayList<>();

        if (editId != null) {

            Schedule selected = scheduleRepository.findById(editId)
                    .orElse(null);

            if (selected != null) {

                editSchedule = selected;

                String groupId = selected.getScheduleGroupId();

                // Lấy tất cả ngày trong cùng nhóm lịch
                if (groupId != null && !groupId.isBlank()) {

                    List<Schedule> group =
                            scheduleRepository.findByScheduleGroupId(groupId);

                    for (Schedule item : group) {
                        if (item.getDayOfWeek() != null) {
                            selectedDays.add(item.getDayOfWeek());
                        }
                    }
                }

                // Lịch cũ chưa có nhóm thì lấy ngày của lịch đang sửa
                if (selectedDays.isEmpty()
                        && selected.getDayOfWeek() != null) {
                    selectedDays.add(selected.getDayOfWeek());
                }
            }
        }

        if (editSchedule.getStartDate() == null) {
            editSchedule.setStartDate(LocalDate.now());
        }

        if (editSchedule.getEndDate() == null) {
            editSchedule.setEndDate(LocalDate.now().plusMonths(3));
        }

        if (editSchedule.getStartTime() == null) {
            editSchedule.setStartTime(LocalTime.of(13, 0));
        }

        if (editSchedule.getEndTime() == null) {
            editSchedule.setEndTime(LocalTime.of(15, 0));
        }

        model.addAttribute("editSchedule", editSchedule);
        model.addAttribute("selectedDays", selectedDays);
        model.addAttribute("editing", editId != null);

        return "schedule";
    }


    // THÊM MỚI HOẶC CẬP NHẬT TOÀN BỘ NHÓM LỊCH
    @PostMapping("/save")
    public String save(
            @RequestParam(required = false) Long id,
            @RequestParam(required = false) String scheduleGroupId,
            @RequestParam String subjectName,
            @RequestParam LocalDate startDate,
            @RequestParam LocalDate endDate,
            @RequestParam LocalTime startTime,
            @RequestParam LocalTime endTime,
            @RequestParam List<Integer> days,
            @RequestParam(required = false) String room,
            @RequestParam(required = false) String notes,
            RedirectAttributes ra) {

        // Kiểm tra tên học phần
        if (subjectName == null || subjectName.trim().isEmpty()) {
            ra.addFlashAttribute("errorMessage",
                    "Vui lòng nhập tên học phần!");
            return "redirect:/schedule";
        }

        // Kiểm tra ngày học
        if (days == null || days.isEmpty()) {
            ra.addFlashAttribute("errorMessage",
                    "Vui lòng chọn ít nhất một ngày học!");
            return "redirect:/schedule";
        }

        // Kiểm tra khoảng ngày
        if (endDate.isBefore(startDate)) {
            ra.addFlashAttribute("errorMessage",
                    "Ngày kết thúc phải sau ngày bắt đầu!");
            return "redirect:/schedule";
        }

        // Kiểm tra giờ học
        if (!endTime.isAfter(startTime)) {
            ra.addFlashAttribute("errorMessage",
                    "Giờ kết thúc phải sau giờ bắt đầu!");
            return "redirect:/schedule";
        }

        // Nếu đang sửa mà chưa truyền groupId thì tìm nhóm từ id
        if ((scheduleGroupId == null || scheduleGroupId.isBlank())
                && id != null) {

            Schedule old = scheduleRepository.findById(id)
                    .orElse(null);

            if (old != null) {
                scheduleGroupId = old.getScheduleGroupId();
            }
        }

        // Nếu vẫn chưa có nhóm thì tạo nhóm mới
        if (scheduleGroupId == null || scheduleGroupId.isBlank()) {
            scheduleGroupId = UUID.randomUUID().toString();
        } else {
            // Xóa toàn bộ lịch cũ trong nhóm để lưu lại dữ liệu mới
            scheduleRepository.deleteByScheduleGroupId(scheduleGroupId);
        }

        // Tạo lại lịch cho các thứ đã chọn
        for (Integer day : days) {

            if (day == null || day < 1 || day > 7) {
                continue;
            }

            Schedule schedule = new Schedule();

            schedule.setScheduleGroupId(scheduleGroupId);
            schedule.setSubjectName(subjectName.trim());
            schedule.setDayOfWeek(day);
            schedule.setStartDate(startDate);
            schedule.setEndDate(endDate);
            schedule.setStartTime(startTime);
            schedule.setEndTime(endTime);
            schedule.setRoom(room);
            schedule.setNotes(notes);

            scheduleRepository.save(schedule);
        }

        ra.addFlashAttribute("successMessage",
                "Lưu lịch học thành công!");

        return "redirect:/schedule";
    }


    // XÓA TOÀN BỘ NHÓM LỊCH THEO ID CỦA MỘT LỊCH
    @PostMapping("/delete/{id}")
    public String delete(
            @PathVariable Long id,
            RedirectAttributes ra) {

        Schedule schedule = scheduleRepository.findById(id)
                .orElse(null);

        if (schedule != null) {

            String groupId = schedule.getScheduleGroupId();

            if (groupId != null && !groupId.isBlank()) {

                // Xóa toàn bộ các ngày thuộc nhóm
                scheduleRepository.deleteByScheduleGroupId(groupId);

                ra.addFlashAttribute("successMessage",
                        "Đã xóa toàn bộ nhóm lịch học thành công!");

            } else {

                // Lịch cũ không có groupId thì chỉ xóa lịch này
                scheduleRepository.deleteById(id);

                ra.addFlashAttribute("successMessage",
                        "Đã xóa lịch học!");
            }

        } else {
            ra.addFlashAttribute("errorMessage",
                    "Không tìm thấy lịch học cần xóa!");
        }

        return "redirect:/schedule";
    }
}
