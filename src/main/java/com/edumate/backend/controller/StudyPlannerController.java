package com.edumate.backend.controller;

import com.edumate.backend.dto.*;
import com.edumate.backend.entity.User;
import com.edumate.backend.repository.UserRepository;
import com.edumate.backend.service.StudyPlannerService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/planner")
@RequiredArgsConstructor
public class StudyPlannerController {
    private final StudyPlannerService plannerService;
    private final UserRepository userRepository;

    // ========== GOALS ==========

    @GetMapping("/goals")
    public ResponseEntity<List<StudyGoalResponse>> getGoals() {
        return ResponseEntity.ok(plannerService.getGoals(getCurrentUser().getId()));
    }

    @PostMapping("/goals")
    public ResponseEntity<StudyGoalResponse> createGoal(@RequestBody Map<String, Object> body) {
        Long courseId = body.get("courseId") != null ? ((Number) body.get("courseId")).longValue() : null;
        Double hours = body.get("targetHoursPerWeek") != null ? ((Number) body.get("targetHoursPerWeek")).doubleValue() : null;
        return ResponseEntity.ok(plannerService.createGoal(
                getCurrentUser().getId(),
                (String) body.get("title"),
                (String) body.get("description"),
                hours,
                LocalDate.parse((String) body.get("startDate")),
                body.get("endDate") != null ? LocalDate.parse((String) body.get("endDate")) : null,
                courseId));
    }

    @PatchMapping("/goals/{id}/status")
    public ResponseEntity<StudyGoalResponse> updateGoalStatus(@PathVariable Long id, @RequestBody Map<String, String> body) {
        return ResponseEntity.ok(plannerService.updateGoalStatus(id, getCurrentUser().getId(), body.get("status")));
    }

    @DeleteMapping("/goals/{id}")
    public ResponseEntity<Void> deleteGoal(@PathVariable Long id) {
        plannerService.deleteGoal(id, getCurrentUser().getId());
        return ResponseEntity.ok().build();
    }

    // ========== EXAMS ==========

    @GetMapping("/exams")
    public ResponseEntity<List<ExamScheduleResponse>> getExams() {
        return ResponseEntity.ok(plannerService.getExams(getCurrentUser().getId()));
    }

    @PostMapping("/exams")
    public ResponseEntity<ExamScheduleResponse> createExam(@RequestBody Map<String, Object> body) {
        Long courseId = body.get("courseId") != null ? ((Number) body.get("courseId")).longValue() : null;
        return ResponseEntity.ok(plannerService.createExam(
                getCurrentUser().getId(),
                (String) body.get("title"),
                courseId,
                LocalDate.parse((String) body.get("examDate")),
                body.get("weight") != null ? body.get("weight").toString() : null,
                (String) body.get("notes")));
    }

    @DeleteMapping("/exams/{id}")
    public ResponseEntity<Void> deleteExam(@PathVariable Long id) {
        plannerService.deleteExam(id, getCurrentUser().getId());
        return ResponseEntity.ok().build();
    }

    // ========== TASKS ==========

    @GetMapping("/tasks")
    public ResponseEntity<List<StudyTaskResponse>> getTasks(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        LocalDate start = startDate != null ? LocalDate.parse(startDate) : null;
        LocalDate end = endDate != null ? LocalDate.parse(endDate) : null;
        return ResponseEntity.ok(plannerService.getTasks(getCurrentUser().getId(), start, end));
    }

    @GetMapping("/tasks/daily")
    public ResponseEntity<List<StudyTaskResponse>> getDailyTasks(@RequestParam String date) {
        return ResponseEntity.ok(plannerService.getDailyTasks(getCurrentUser().getId(), LocalDate.parse(date)));
    }

    @PostMapping("/tasks")
    public ResponseEntity<StudyTaskResponse> createTask(@RequestBody Map<String, Object> body) {
        Long courseId = body.get("courseId") != null ? ((Number) body.get("courseId")).longValue() : null;
        Long goalId = body.get("studyGoalId") != null ? ((Number) body.get("studyGoalId")).longValue() : null;
        Integer duration = body.get("durationMinutes") != null ? ((Number) body.get("durationMinutes")).intValue() : null;
        return ResponseEntity.ok(plannerService.createTask(
                getCurrentUser().getId(), courseId, goalId,
                (String) body.get("title"), (String) body.get("description"),
                LocalDate.parse((String) body.get("taskDate")),
                duration, (String) body.get("category")));
    }

    @PatchMapping("/tasks/{id}/toggle")
    public ResponseEntity<StudyTaskResponse> toggleTask(@PathVariable Long id) {
        return ResponseEntity.ok(plannerService.toggleTaskCompletion(id, getCurrentUser().getId()));
    }

    @DeleteMapping("/tasks/{id}")
    public ResponseEntity<Void> deleteTask(@PathVariable Long id) {
        plannerService.deleteTask(id, getCurrentUser().getId());
        return ResponseEntity.ok().build();
    }

    // ========== SCHEDULE GENERATION ==========

    @PostMapping("/goals/{id}/generate")
    public ResponseEntity<List<StudyTaskResponse>> generateSchedule(@PathVariable Long id) {
        return ResponseEntity.ok(plannerService.generateSchedule(id, getCurrentUser().getId()));
    }

    @GetMapping("/weekly")
    public ResponseEntity<Map<String, Object>> getWeeklyPlan(@RequestParam String weekStart) {
        return ResponseEntity.ok(plannerService.getWeeklyPlan(getCurrentUser().getId(), LocalDate.parse(weekStart)));
    }

    private User getCurrentUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByEmail(email).orElseThrow(() -> new RuntimeException("User not found"));
    }
}
