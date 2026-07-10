package com.edumate.backend.service;

import com.edumate.backend.dto.*;
import com.edumate.backend.entity.*;
import com.edumate.backend.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class StudyPlannerService {
    private final StudyGoalRepository studyGoalRepository;
    private final ExamScheduleRepository examScheduleRepository;
    private final StudyTaskRepository studyTaskRepository;
    private final UserRepository userRepository;
    private final CourseRepository courseRepository;

    // ========== STUDY GOALS ==========

    public List<StudyGoalResponse> getGoals(Long studentId) {
        return studyGoalRepository.findByStudentIdOrderByCreatedAtDesc(studentId).stream()
                .map(this::toGoalResponse).collect(Collectors.toList());
    }

    @Transactional
    public StudyGoalResponse createGoal(Long studentId, String title, String description,
                                         Double targetHoursPerWeek, LocalDate startDate,
                                         LocalDate endDate, Long courseId) {
        User student = userRepository.findById(studentId).orElseThrow();
        Course course = courseId != null ? courseRepository.findById(courseId).orElse(null) : null;
        StudyGoal goal = StudyGoal.builder()
                .student(student).course(course).title(title).description(description)
                .targetHoursPerWeek(targetHoursPerWeek)
                .startDate(startDate).endDate(endDate).status("ACTIVE").build();
        return toGoalResponse(studyGoalRepository.save(goal));
    }

    @Transactional
    public StudyGoalResponse updateGoalStatus(Long goalId, Long studentId, String status) {
        StudyGoal goal = studyGoalRepository.findById(goalId).orElseThrow();
        if (!goal.getStudent().getId().equals(studentId)) throw new RuntimeException("Not authorized");
        goal.setStatus(status);
        return toGoalResponse(studyGoalRepository.save(goal));
    }

    @Transactional
    public void deleteGoal(Long goalId, Long studentId) {
        StudyGoal goal = studyGoalRepository.findById(goalId).orElseThrow();
        if (!goal.getStudent().getId().equals(studentId)) throw new RuntimeException("Not authorized");
        studyGoalRepository.delete(goal);
    }

    // ========== EXAM SCHEDULES ==========

    public List<ExamScheduleResponse> getExams(Long studentId) {
        return examScheduleRepository.findByStudentIdOrderByExamDateAsc(studentId).stream()
                .map(this::toExamResponse).collect(Collectors.toList());
    }

    @Transactional
    public ExamScheduleResponse createExam(Long studentId, String title, Long courseId,
                                            LocalDate examDate, String weight, String notes) {
        User student = userRepository.findById(studentId).orElseThrow();
        Course course = courseId != null ? courseRepository.findById(courseId).orElse(null) : null;
        ExamSchedule exam = ExamSchedule.builder()
                .student(student).course(course).title(title)
                .examDate(examDate).weight(weight).notes(notes).build();
        return toExamResponse(examScheduleRepository.save(exam));
    }

    @Transactional
    public void deleteExam(Long examId, Long studentId) {
        ExamSchedule exam = examScheduleRepository.findById(examId).orElseThrow();
        if (!exam.getStudent().getId().equals(studentId)) throw new RuntimeException("Not authorized");
        examScheduleRepository.delete(exam);
    }

    // ========== STUDY TASKS ==========

    public List<StudyTaskResponse> getTasks(Long studentId, LocalDate startDate, LocalDate endDate) {
        if (startDate == null || endDate == null) {
            return studyTaskRepository.findByStudentIdOrderByTaskDateAscStartTimeAsc(studentId).stream()
                    .map(this::toTaskResponse).collect(Collectors.toList());
        }
        return studyTaskRepository.findByStudentIdAndTaskDateBetweenOrderByTaskDateAscStartTimeAsc(
                studentId, startDate, endDate).stream()
                .map(this::toTaskResponse).collect(Collectors.toList());
    }

    public List<StudyTaskResponse> getDailyTasks(Long studentId, LocalDate date) {
        return studyTaskRepository.findByStudentIdAndTaskDate(studentId, date).stream()
                .map(this::toTaskResponse).collect(Collectors.toList());
    }

    @Transactional
    public StudyTaskResponse createTask(Long studentId, Long courseId, Long studyGoalId,
                                         String title, String description, LocalDate taskDate,
                                         Integer durationMinutes, String category) {
        User student = userRepository.findById(studentId).orElseThrow();
        Course course = courseId != null ? courseRepository.findById(courseId).orElse(null) : null;
        StudyGoal goal = studyGoalId != null ? studyGoalRepository.findById(studyGoalId).orElse(null) : null;
        StudyTask task = StudyTask.builder()
                .student(student).course(course).studyGoal(goal).title(title)
                .description(description).taskDate(taskDate).durationMinutes(durationMinutes)
                .category(category).completed(false).build();
        return toTaskResponse(studyTaskRepository.save(task));
    }

    @Transactional
    public StudyTaskResponse toggleTaskCompletion(Long taskId, Long studentId) {
        StudyTask task = studyTaskRepository.findById(taskId).orElseThrow();
        if (!task.getStudent().getId().equals(studentId)) throw new RuntimeException("Not authorized");
        task.setCompleted(!task.getCompleted());
        return toTaskResponse(studyTaskRepository.save(task));
    }

    @Transactional
    public void deleteTask(Long taskId, Long studentId) {
        StudyTask task = studyTaskRepository.findById(taskId).orElseThrow();
        if (!task.getStudent().getId().equals(studentId)) throw new RuntimeException("Not authorized");
        studyTaskRepository.delete(task);
    }

    // ========== SCHEDULE GENERATION ==========

    @Transactional
    public List<StudyTaskResponse> generateSchedule(Long goalId, Long studentId) {
        StudyGoal goal = studyGoalRepository.findById(goalId).orElseThrow();
        if (!goal.getStudent().getId().equals(studentId)) throw new RuntimeException("Not authorized");

        studyTaskRepository.findByStudyGoalIdOrderByTaskDateAsc(goalId).forEach(t ->
                studyTaskRepository.delete(t));

        LocalDate start = goal.getStartDate();
        LocalDate end = goal.getEndDate() != null ? goal.getEndDate() : start.plusWeeks(4);
        double hoursPerWeek = goal.getTargetHoursPerWeek() != null ? goal.getTargetHoursPerWeek() : 5.0;

        long totalDays = ChronoUnit.DAYS.between(start, end) + 1;
        long totalWeeks = Math.max(1, totalDays / 7);
        double totalMinutes = hoursPerWeek * 60 * totalWeeks;

        int sessionsPerWeek = Math.max(1, (int) Math.ceil(hoursPerWeek));
        long sessionMinutes = Math.max(30, (long) (totalMinutes / (sessionsPerWeek * totalWeeks)));

        List<StudyTask> generated = new ArrayList<>();
        LocalDate current = start;
        int sessionCount = 0;
        String[] categories = {"READING", "PRACTICE", "REVIEW", "EXERCISES"};

        int interval = sessionsPerWeek >= 7 ? 1 : 7 / sessionsPerWeek;
        while (!current.isAfter(end)) {
            if (sessionCount % interval == 0) {
                String cat = categories[sessionCount % categories.length];
                String taskTitle = goal.getCourse() != null
                        ? "Study " + goal.getCourse().getTitle() + " - " + cat
                        : goal.getTitle() + " - " + cat;

                StudyTask task = StudyTask.builder()
                        .student(goal.getStudent()).course(goal.getCourse())
                        .studyGoal(goal).title(taskTitle)
                        .description("Scheduled study session for " + goal.getTitle())
                        .taskDate(current).durationMinutes((int) sessionMinutes)
                        .startTime(LocalTime.of(9 + (sessionCount % 8), 0))
                        .category(cat).completed(false).build();
                generated.add(task);
            }
            current = current.plusDays(1);
            sessionCount++;
        }

        studyTaskRepository.saveAll(generated);

        goal.setStatus("ACTIVE");
        studyGoalRepository.save(goal);

        return studyTaskRepository.findByStudyGoalIdOrderByTaskDateAsc(goalId).stream()
                .map(this::toTaskResponse).collect(Collectors.toList());
    }

    public Map<String, Object> getWeeklyPlan(Long studentId, LocalDate weekStart) {
        LocalDate weekEnd = weekStart.plusDays(6);
        List<StudyTaskResponse> tasks = getTasks(studentId, weekStart, weekEnd);
        Long totalMinutes = studyTaskRepository.getTotalMinutesBetween(studentId, weekStart, weekEnd);
        long completed = tasks.stream().filter(StudyTaskResponse::getCompleted).count();
        long total = tasks.size();

        Map<String, Object> plan = new HashMap<>();
        plan.put("weekStart", weekStart.toString());
        plan.put("weekEnd", weekEnd.toString());
        plan.put("tasks", tasks);
        plan.put("totalMinutes", totalMinutes);
        plan.put("completedTasks", completed);
        plan.put("totalTasks", total);
        return plan;
    }

    // ========== MAPPERS ==========

    private StudyGoalResponse toGoalResponse(StudyGoal g) {
        return StudyGoalResponse.builder()
                .id(g.getId())
                .courseId(g.getCourse() != null ? g.getCourse().getId() : null)
                .courseTitle(g.getCourse() != null ? g.getCourse().getTitle() : null)
                .courseColor(g.getCourse() != null ? g.getCourse().getColor() : null)
                .title(g.getTitle()).description(g.getDescription())
                .targetHoursPerWeek(g.getTargetHoursPerWeek())
                .startDate(g.getStartDate()).endDate(g.getEndDate())
                .status(g.getStatus()).createdAt(g.getCreatedAt()).build();
    }

    private ExamScheduleResponse toExamResponse(ExamSchedule e) {
        return ExamScheduleResponse.builder()
                .id(e.getId())
                .courseId(e.getCourse() != null ? e.getCourse().getId() : null)
                .courseTitle(e.getCourse() != null ? e.getCourse().getTitle() : null)
                .title(e.getTitle()).examDate(e.getExamDate()).weight(e.getWeight())
                .notes(e.getNotes()).createdAt(e.getCreatedAt()).build();
    }

    private StudyTaskResponse toTaskResponse(StudyTask t) {
        return StudyTaskResponse.builder()
                .id(t.getId())
                .courseId(t.getCourse() != null ? t.getCourse().getId() : null)
                .courseTitle(t.getCourse() != null ? t.getCourse().getTitle() : null)
                .courseColor(t.getCourse() != null ? t.getCourse().getColor() : null)
                .studyGoalId(t.getStudyGoal() != null ? t.getStudyGoal().getId() : null)
                .title(t.getTitle()).description(t.getDescription())
                .taskDate(t.getTaskDate())
                .startTime(t.getStartTime() != null ? t.getStartTime().toString() : null)
                .durationMinutes(t.getDurationMinutes()).completed(t.getCompleted())
                .category(t.getCategory()).createdAt(t.getCreatedAt()).build();
    }
}
