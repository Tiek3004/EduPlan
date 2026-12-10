package com.eduplan.repository;

import com.eduplan.entity.Task;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface TaskRepository extends JpaRepository<Task, Long> {

    @Query("""
        SELECT t FROM Task t
        WHERE (:keyword IS NULL OR LOWER(t.taskName)
            LIKE LOWER(CONCAT('%', :keyword, '%')))
        AND (:subjectName IS NULL OR t.subjectName = :subjectName)
        AND (:deadline IS NULL OR t.deadline = :deadline)
        AND (:priority IS NULL OR t.priority = :priority)
        AND (:status IS NULL OR t.status = :status)
        ORDER BY t.deadline ASC
    """)
    List<Task> searchTasks(
            @Param("keyword") String keyword,
            @Param("subjectName") String subjectName,
            @Param("deadline") LocalDate deadline,
            @Param("priority") String priority,
            @Param("status") String status
    );

    // Lấy danh sách nhiệm vụ thuộc một kế hoạch, sắp xếp theo hạn hoàn thành
    List<Task> findByPlan_IdOrderByDeadlineAsc(Long id);
}