package com.edumate.backend.service;

import com.edumate.backend.dto.*;
import com.edumate.backend.entity.*;
import com.edumate.backend.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ExamService {
  private final ExamRepository examRepository;
  private final ExamQuestionRepository examQuestionRepository;
  private final ExamSubmissionRepository examSubmissionRepository;
  private final ExamAnswerRepository examAnswerRepository;
  private final UserRepository userRepository;
  private final CourseRepository courseRepository;

  public ExamResponse toResponse(Exam e) {
    int count = examQuestionRepository.findByExamIdOrderByOrderIndexAsc(e.getId()).size();
    return ExamResponse.builder()
      .id(e.getId()).title(e.getTitle()).instructions(e.getInstructions())
      .courseId(e.getCourseId()).teacherId(e.getTeacherId())
      .scheduledAt(e.getScheduledAt()).duration(e.getDuration())
      .totalPoints(e.getTotalPoints()).status(e.getStatus().name())
      .questionCount(count)
      .createdAt(e.getCreatedAt()).updatedAt(e.getUpdatedAt()).build();
  }

  public ExamQuestionResponse toQuestionResponse(ExamQuestion q) {
    return ExamQuestionResponse.builder()
      .id(q.getId()).examId(q.getExamId())
      .questionText(q.getQuestionText()).options(q.getOptions())
      .correctAnswer(q.getCorrectAnswer()).points(q.getPoints())
      .orderIndex(q.getOrderIndex()).feedback(q.getFeedback())
      .createdAt(q.getCreatedAt()).build();
  }

  private ExamSubmissionResponse toSubmissionResponse(ExamSubmission s, Exam exam) {
    Integer remaining = null;
    if (s.getStatus() == SubmissionStatus.IN_PROGRESS && exam != null && exam.getDuration() != null) {
      long elapsed = ChronoUnit.SECONDS.between(s.getStartedAt(), LocalDateTime.now());
      remaining = (int) Math.max(0, exam.getDuration() * 60 - elapsed);
    }
    String studentName = null;
    if (s.getStudentId() != null) {
      studentName = userRepository.findById(s.getStudentId())
        .map(u -> u.getFirstName() + " " + u.getLastName()).orElse(null);
    }
    return ExamSubmissionResponse.builder()
      .id(s.getId()).examId(s.getExamId()).studentId(s.getStudentId())
      .startedAt(s.getStartedAt()).submittedAt(s.getSubmittedAt())
      .score(s.getScore()).status(s.getStatus().name())
      .remainingSeconds(remaining)
      .gradedAt(s.getGradedAt()).teacherNotes(s.getTeacherNotes())
      .isAutoGraded(s.getIsAutoGraded()).studentName(studentName).build();
  }

  private boolean isAnswerCorrect(String correctAnswer, String givenAnswer) {
    if (givenAnswer == null) return false;
    String trimmed = givenAnswer.trim();
    String[] acceptable = correctAnswer.split("\\|");
    return Arrays.stream(acceptable)
      .map(String::trim)
      .anyMatch(a -> a.equalsIgnoreCase(trimmed));
  }

  @Transactional
  public ExamResponse createExam(Long teacherId, CreateExamRequest req) {
    LocalDateTime scheduledAt = req.getScheduledAt() != null
      ? LocalDateTime.parse(req.getScheduledAt()) : null;
    Exam exam = Exam.builder()
      .title(req.getTitle()).instructions(req.getInstructions())
      .courseId(req.getCourseId()).teacherId(teacherId)
      .scheduledAt(scheduledAt)
      .duration(req.getDuration() != null ? req.getDuration() : 60)
      .totalPoints(req.getTotalPoints() != null ? req.getTotalPoints() : 0)
      .status(ExamStatus.DRAFT).build();
    exam = examRepository.save(exam);
    return toResponse(exam);
  }

  public List<ExamResponse> getTeacherExams(Long teacherId, Long courseId) {
    List<Exam> exams;
    if (courseId != null) {
      exams = examRepository.findByTeacherIdAndCourseIdOrderByCreatedAtDesc(teacherId, courseId);
    } else {
      exams = examRepository.findByTeacherIdOrderByCreatedAtDesc(teacherId);
    }
    return exams.stream().map(this::toResponse).collect(Collectors.toList());
  }

  public List<ExamResponse> getCourseExams(Long courseId) {
    return examRepository.findByCourseIdOrderByCreatedAtDesc(courseId)
      .stream().map(this::toResponse).collect(Collectors.toList());
  }

  public List<ExamResponse> getAvailableExams(Long courseId) {
    return examRepository.findByCourseIdAndStatusOrderByScheduledAtDesc(courseId, ExamStatus.SCHEDULED)
      .stream().map(this::toResponse).collect(Collectors.toList());
  }

  public ExamResponse getExamById(Long id) {
    Exam exam = examRepository.findById(id)
      .orElseThrow(() -> new RuntimeException("Exam not found"));
    return toResponse(exam);
  }

  @Transactional
  public ExamResponse updateExam(Long id, Long teacherId, UpdateExamRequest req) {
    Exam exam = examRepository.findById(id)
      .orElseThrow(() -> new RuntimeException("Exam not found"));
    if (!exam.getTeacherId().equals(teacherId))
      throw new RuntimeException("Not authorized");

    if (req.getTitle() != null) exam.setTitle(req.getTitle());
    if (req.getInstructions() != null) exam.setInstructions(req.getInstructions());
    if (req.getScheduledAt() != null)
      exam.setScheduledAt(LocalDateTime.parse(req.getScheduledAt()));
    if (req.getDuration() != null) exam.setDuration(req.getDuration());
    if (req.getTotalPoints() != null) exam.setTotalPoints(req.getTotalPoints());
    if (req.getStatus() != null) exam.setStatus(ExamStatus.valueOf(req.getStatus()));
    exam.setUpdatedAt(LocalDateTime.now());
    return toResponse(examRepository.save(exam));
  }

  @Transactional
  public void deleteExam(Long id, Long teacherId) {
    Exam exam = examRepository.findById(id)
      .orElseThrow(() -> new RuntimeException("Exam not found"));
    if (!exam.getTeacherId().equals(teacherId))
      throw new RuntimeException("Not authorized");
    examQuestionRepository.deleteByExamId(id);
    examRepository.delete(exam);
  }

  @Transactional
  public ExamQuestionResponse addQuestion(Long examId, Long teacherId, CreateQuestionRequest req) {
    Exam exam = examRepository.findById(examId)
      .orElseThrow(() -> new RuntimeException("Exam not found"));
    if (!exam.getTeacherId().equals(teacherId))
      throw new RuntimeException("Not authorized");

    int maxOrder = examQuestionRepository.findByExamIdOrderByOrderIndexAsc(examId).stream()
      .mapToInt(ExamQuestion::getOrderIndex).max().orElse(-1);
    ExamQuestion question = ExamQuestion.builder()
      .examId(examId).questionText(req.getQuestionText())
      .options(req.getOptions()).correctAnswer(req.getCorrectAnswer())
      .points(req.getPoints() != null ? req.getPoints() : 1)
      .orderIndex(req.getOrderIndex() != null ? req.getOrderIndex() : maxOrder + 1)
      .feedback(req.getFeedback())
      .build();
    question = examQuestionRepository.save(question);

    List<ExamQuestion> all = examQuestionRepository.findByExamIdOrderByOrderIndexAsc(examId);
    int totalPoints = all.stream().mapToInt(ExamQuestion::getPoints).sum();
    exam.setTotalPoints(totalPoints);
    exam.setUpdatedAt(LocalDateTime.now());
    examRepository.save(exam);

    return toQuestionResponse(question);
  }

  public List<ExamQuestionResponse> getQuestions(Long examId) {
    return examQuestionRepository.findByExamIdOrderByOrderIndexAsc(examId)
      .stream().map(this::toQuestionResponse).collect(Collectors.toList());
  }

  @Transactional
  public ExamQuestionResponse updateQuestion(Long examId, Long questionId, Long teacherId, CreateQuestionRequest req) {
    Exam exam = examRepository.findById(examId)
      .orElseThrow(() -> new RuntimeException("Exam not found"));
    if (!exam.getTeacherId().equals(teacherId))
      throw new RuntimeException("Not authorized");
    ExamQuestion q = examQuestionRepository.findById(questionId)
      .orElseThrow(() -> new RuntimeException("Question not found"));
    if (!q.getExamId().equals(examId))
      throw new RuntimeException("Question does not belong to this exam");

    if (req.getQuestionText() != null) q.setQuestionText(req.getQuestionText());
    if (req.getOptions() != null) q.setOptions(req.getOptions());
    if (req.getCorrectAnswer() != null) q.setCorrectAnswer(req.getCorrectAnswer());
    if (req.getPoints() != null) q.setPoints(req.getPoints());
    if (req.getOrderIndex() != null) q.setOrderIndex(req.getOrderIndex());
    if (req.getFeedback() != null) q.setFeedback(req.getFeedback());
    q = examQuestionRepository.save(q);

    List<ExamQuestion> all = examQuestionRepository.findByExamIdOrderByOrderIndexAsc(examId);
    int totalPoints = all.stream().mapToInt(ExamQuestion::getPoints).sum();
    exam.setTotalPoints(totalPoints);
    exam.setUpdatedAt(LocalDateTime.now());
    examRepository.save(exam);

    return toQuestionResponse(q);
  }

  @Transactional
  public void deleteQuestion(Long examId, Long questionId, Long teacherId) {
    Exam exam = examRepository.findById(examId)
      .orElseThrow(() -> new RuntimeException("Exam not found"));
    if (!exam.getTeacherId().equals(teacherId))
      throw new RuntimeException("Not authorized");
    ExamQuestion q = examQuestionRepository.findById(questionId)
      .orElseThrow(() -> new RuntimeException("Question not found"));
    if (!q.getExamId().equals(examId))
      throw new RuntimeException("Question does not belong to this exam");
    examQuestionRepository.delete(q);

    List<ExamQuestion> all = examQuestionRepository.findByExamIdOrderByOrderIndexAsc(examId);
    int totalPoints = all.stream().mapToInt(ExamQuestion::getPoints).sum();
    exam.setTotalPoints(totalPoints);
    exam.setUpdatedAt(LocalDateTime.now());
    examRepository.save(exam);
  }

  @Transactional
  public ExamSubmissionResponse startExam(Long examId, Long studentId) {
    Exam exam = examRepository.findById(examId)
      .orElseThrow(() -> new RuntimeException("Exam not found"));
    if (exam.getStatus() != ExamStatus.SCHEDULED)
      throw new RuntimeException("Exam is not available");

    if (examSubmissionRepository.existsByExamIdAndStudentId(examId, studentId))
      throw new RuntimeException("You already have a submission for this exam");

    if (exam.getScheduledAt() != null && LocalDateTime.now().isBefore(exam.getScheduledAt()))
      throw new RuntimeException("Exam has not started yet");

    ExamSubmission submission = ExamSubmission.builder()
      .examId(examId).studentId(studentId).status(SubmissionStatus.IN_PROGRESS).build();
    submission = examSubmissionRepository.save(submission);
    return toSubmissionResponse(submission, exam);
  }

  @Transactional
  public ExamSubmissionResponse submitExam(Long examId, Long studentId, SubmitExamRequest req) {
    Exam exam = examRepository.findById(examId)
      .orElseThrow(() -> new RuntimeException("Exam not found"));
    ExamSubmission submission = examSubmissionRepository
      .findByExamIdAndStudentId(examId, studentId)
      .orElseThrow(() -> new RuntimeException("No submission found. Start the exam first."));

    if (submission.getStatus() != SubmissionStatus.IN_PROGRESS)
      throw new RuntimeException("Exam already submitted");

    long elapsed = ChronoUnit.SECONDS.between(submission.getStartedAt(), LocalDateTime.now());
    if (elapsed > exam.getDuration() * 60L)
      throw new RuntimeException("Time is up. Exam already expired.");

    examAnswerRepository.deleteBySubmissionId(submission.getId());
    List<ExamQuestion> questions = examQuestionRepository.findByExamIdOrderByOrderIndexAsc(examId);
    int totalScore = 0;

    if (req.getAnswers() != null) {
      for (SubmitExamRequest.AnswerEntry entry : req.getAnswers()) {
        ExamQuestion question = questions.stream()
          .filter(q -> q.getId().equals(entry.getQuestionId()))
          .findFirst().orElse(null);
        if (question == null) continue;

        boolean correct = isAnswerCorrect(question.getCorrectAnswer(), entry.getAnswerText());
        int awarded = correct ? question.getPoints() : 0;
        totalScore += awarded;

        ExamAnswer answer = ExamAnswer.builder()
          .submissionId(submission.getId())
          .questionId(entry.getQuestionId())
          .answerText(entry.getAnswerText())
          .pointsAwarded(awarded)
          .build();
        examAnswerRepository.save(answer);
      }
    }

    submission.setScore(totalScore);
    submission.setSubmittedAt(LocalDateTime.now());
    submission.setStatus(SubmissionStatus.SUBMITTED);
    submission.setIsAutoGraded(true);
    submission = examSubmissionRepository.save(submission);
    return toSubmissionResponse(submission, exam);
  }

  public ExamSubmissionResponse getSubmission(Long examId, Long studentId) {
    Exam exam = examRepository.findById(examId)
      .orElseThrow(() -> new RuntimeException("Exam not found"));
    ExamSubmission submission = examSubmissionRepository
      .findByExamIdAndStudentId(examId, studentId)
      .orElseThrow(() -> new RuntimeException("No submission found"));
    return toSubmissionResponse(submission, exam);
  }

  public List<ExamSubmissionResponse> getStudentSubmissions(Long studentId) {
    return examSubmissionRepository.findByStudentIdOrderByStartedAtDesc(studentId)
      .stream().map(s -> {
        Exam exam = examRepository.findById(s.getExamId()).orElse(null);
        return toSubmissionResponse(s, exam);
      }).collect(Collectors.toList());
  }

  public List<ExamAnswerResponse> getSubmissionAnswers(Long submissionId, Long studentId) {
    ExamSubmission submission = examSubmissionRepository.findById(submissionId)
      .orElseThrow(() -> new RuntimeException("Submission not found"));
    if (!submission.getStudentId().equals(studentId))
      throw new RuntimeException("Not authorized");
    return buildAnswerResponses(submissionId);
  }

  private List<ExamAnswerResponse> buildAnswerResponses(Long submissionId) {
    ExamSubmission submission = examSubmissionRepository.findById(submissionId).orElse(null);
    return examAnswerRepository.findBySubmissionId(submissionId).stream()
      .map(a -> {
        ExamQuestion q = examQuestionRepository.findById(a.getQuestionId()).orElse(null);
        return ExamAnswerResponse.builder()
          .id(a.getId()).submissionId(a.getSubmissionId())
          .questionId(a.getQuestionId()).answerText(a.getAnswerText())
          .pointsAwarded(a.getPointsAwarded())
          .questionText(q != null ? q.getQuestionText() : null)
          .options(q != null ? q.getOptions() : null)
          .correctAnswer(q != null ? q.getCorrectAnswer() : null)
          .feedback(q != null ? q.getFeedback() : null)
          .points(q != null ? q.getPoints() : null)
          .build();
      }).collect(Collectors.toList());
  }

  public List<ExamSubmissionResponse> getExamSubmissions(Long examId, Long teacherId) {
    Exam exam = examRepository.findById(examId)
      .orElseThrow(() -> new RuntimeException("Exam not found"));
    if (!exam.getTeacherId().equals(teacherId))
      throw new RuntimeException("Not authorized");
    return examSubmissionRepository.findByExamIdOrderByStartedAtDesc(examId)
      .stream().map(s -> toSubmissionResponse(s, exam)).collect(Collectors.toList());
  }

  @Transactional
  public ExamSubmissionResponse gradeSubmission(Long submissionId, Long teacherId, GradeSubmissionRequest req) {
    ExamSubmission submission = examSubmissionRepository.findById(submissionId)
      .orElseThrow(() -> new RuntimeException("Submission not found"));
    Exam exam = examRepository.findById(submission.getExamId())
      .orElseThrow(() -> new RuntimeException("Exam not found"));
    if (!exam.getTeacherId().equals(teacherId))
      throw new RuntimeException("Not authorized");

    if (req.getQuestions() != null) {
      for (GradeSubmissionRequest.QuestionGrade qg : req.getQuestions()) {
        ExamAnswer answer = examAnswerRepository
          .findBySubmissionIdAndQuestionId(submissionId, qg.getQuestionId())
          .orElse(null);
        if (answer != null && qg.getPointsAwarded() != null) {
          answer.setPointsAwarded(qg.getPointsAwarded());
          examAnswerRepository.save(answer);
        }
      }
    }

    int totalScore = examAnswerRepository.findBySubmissionId(submissionId).stream()
      .mapToInt(a -> a.getPointsAwarded() != null ? a.getPointsAwarded() : 0).sum();
    submission.setScore(totalScore);
    submission.setIsAutoGraded(false);
    if (req.getTeacherNotes() != null) submission.setTeacherNotes(req.getTeacherNotes());
    submission = examSubmissionRepository.save(submission);
    return toSubmissionResponse(submission, exam);
  }

  @Transactional
  public List<ExamSubmissionResponse> publishGrades(Long examId, Long teacherId) {
    Exam exam = examRepository.findById(examId)
      .orElseThrow(() -> new RuntimeException("Exam not found"));
    if (!exam.getTeacherId().equals(teacherId))
      throw new RuntimeException("Not authorized");

    List<ExamSubmission> submissions = examSubmissionRepository.findByExamIdOrderByStartedAtDesc(examId);
    LocalDateTime now = LocalDateTime.now();
    for (ExamSubmission s : submissions) {
      if (s.getStatus() == SubmissionStatus.SUBMITTED || s.getStatus() == SubmissionStatus.IN_PROGRESS) {
        if (s.getStatus() == SubmissionStatus.IN_PROGRESS) {
          examAnswerRepository.deleteBySubmissionId(s.getId());
          s.setScore(0);
          s.setSubmittedAt(now);
        }
        s.setGradedAt(now);
        s.setStatus(SubmissionStatus.GRADED);
        examSubmissionRepository.save(s);
      }
    }

    exam.setStatus(ExamStatus.COMPLETED);
    exam.setUpdatedAt(now);
    examRepository.save(exam);

    return examSubmissionRepository.findByExamIdOrderByStartedAtDesc(examId)
      .stream().map(s -> toSubmissionResponse(s, exam)).collect(Collectors.toList());
  }
}
