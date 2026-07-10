package com.edumate.backend.service;

import com.edumate.backend.dto.*;
import com.edumate.backend.entity.*;
import com.edumate.backend.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class LiveSessionService {
  private final LiveSessionRepository sessionRepository;
  private final SessionAttendanceRepository attendanceRepository;
  private final UserRepository userRepository;

  public LiveSessionResponse toResponse(LiveSession s) {
    int count = attendanceRepository.countBySessionIdAndJoinedAtIsNotNull(s.getId());
    return LiveSessionResponse.builder()
      .id(s.getId()).title(s.getTitle()).description(s.getDescription())
      .courseId(s.getCourseId()).teacherId(s.getTeacherId())
      .meetingUrl(s.getMeetingUrl())
      .streamUrl(s.getStreamUrl()).streamKey(s.getStreamKey())
      .playbackUrl(s.getPlaybackUrl())
      .recordingUrl(s.getRecordingUrl())
      .scheduledAt(s.getScheduledAt()).duration(s.getDuration())
      .status(s.getStatus().name()).startedAt(s.getStartedAt())
      .endedAt(s.getEndedAt()).attendeeCount(count)
      .createdAt(s.getCreatedAt()).build();
  }

  public SessionAttendanceResponse toAttendanceResponse(SessionAttendance a) {
    String name = userRepository.findById(a.getStudentId())
      .map(u -> u.getFirstName() + " " + u.getLastName()).orElse(null);
    return SessionAttendanceResponse.builder()
      .id(a.getId()).sessionId(a.getSessionId()).studentId(a.getStudentId())
      .studentName(name).joinedAt(a.getJoinedAt()).leftAt(a.getLeftAt())
      .duration(a.getDuration()).status(a.getStatus().name()).build();
  }

  private LocalDateTime parseDateTime(String s) {
    if (s == null) return null;
    String cleaned = s.trim();
    try {
      return LocalDateTime.parse(cleaned, DateTimeFormatter.ISO_LOCAL_DATE_TIME);
    } catch (DateTimeParseException e) {
      try {
        return LocalDateTime.parse(cleaned.replace("Z", ""), DateTimeFormatter.ISO_LOCAL_DATE_TIME);
      } catch (DateTimeParseException e2) {
        return Instant.parse(cleaned).atZone(ZoneId.systemDefault()).toLocalDateTime();
      }
    }
  }

  @Transactional
  public LiveSessionResponse create(Long teacherId, CreateLiveSessionRequest req) {
    LocalDateTime scheduledAt = parseDateTime(req.getScheduledAt());
    LiveSession session = LiveSession.builder()
      .title(req.getTitle()).description(req.getDescription())
      .courseId(req.getCourseId()).teacherId(teacherId)
      .meetingUrl(req.getMeetingUrl())
      .streamUrl(req.getStreamUrl()).streamKey(req.getStreamKey())
      .playbackUrl(req.getPlaybackUrl()).scheduledAt(scheduledAt)
      .duration(req.getDuration() != null ? req.getDuration() : 60)
      .status(LiveSessionStatus.SCHEDULED).build();
    return toResponse(sessionRepository.save(session));
  }

  public List<LiveSessionResponse> getTeacherSessions(Long teacherId, Long courseId) {
    List<LiveSession> list;
    if (courseId != null)
      list = sessionRepository.findByTeacherIdAndCourseIdOrderByScheduledAtDesc(teacherId, courseId);
    else
      list = sessionRepository.findByTeacherIdOrderByScheduledAtDesc(teacherId);
    return list.stream().map(this::toResponse).collect(Collectors.toList());
  }

  public List<LiveSessionResponse> getCourseSessions(Long courseId) {
    return sessionRepository.findByCourseIdOrderByScheduledAtDesc(courseId)
      .stream().map(this::toResponse).collect(Collectors.toList());
  }

  public List<LiveSessionResponse> getUpcomingSessions(Long courseId) {
    return sessionRepository.findByCourseIdAndStatusOrderByScheduledAtDesc(courseId, LiveSessionStatus.SCHEDULED)
      .stream().map(this::toResponse).collect(Collectors.toList());
  }

  public LiveSessionResponse getById(Long id) {
    return toResponse(sessionRepository.findById(id)
      .orElseThrow(() -> new RuntimeException("Session not found")));
  }

  @Transactional
  public LiveSessionResponse update(Long id, Long teacherId, UpdateLiveSessionRequest req) {
    LiveSession s = sessionRepository.findById(id)
      .orElseThrow(() -> new RuntimeException("Session not found"));
    if (!s.getTeacherId().equals(teacherId)) throw new RuntimeException("Not authorized");
    if (req.getTitle() != null) s.setTitle(req.getTitle());
    if (req.getDescription() != null) s.setDescription(req.getDescription());
    if (req.getMeetingUrl() != null) s.setMeetingUrl(req.getMeetingUrl());
    if (req.getStreamUrl() != null) s.setStreamUrl(req.getStreamUrl());
    if (req.getStreamKey() != null) s.setStreamKey(req.getStreamKey());
    if (req.getPlaybackUrl() != null) s.setPlaybackUrl(req.getPlaybackUrl());
    if (req.getRecordingUrl() != null) s.setRecordingUrl(req.getRecordingUrl());
    if (req.getScheduledAt() != null) s.setScheduledAt(parseDateTime(req.getScheduledAt()));
    if (req.getDuration() != null) s.setDuration(req.getDuration());
    if (req.getStatus() != null) s.setStatus(LiveSessionStatus.valueOf(req.getStatus()));
    s.setUpdatedAt(LocalDateTime.now());
    return toResponse(sessionRepository.save(s));
  }

  @Transactional
  public void delete(Long id, Long teacherId) {
    LiveSession s = sessionRepository.findById(id)
      .orElseThrow(() -> new RuntimeException("Session not found"));
    if (!s.getTeacherId().equals(teacherId)) throw new RuntimeException("Not authorized");
    sessionRepository.delete(s);
  }

  @Transactional
  public LiveSessionResponse startSession(Long id, Long teacherId) {
    LiveSession s = sessionRepository.findById(id)
      .orElseThrow(() -> new RuntimeException("Session not found"));
    if (!s.getTeacherId().equals(teacherId)) throw new RuntimeException("Not authorized");
    s.setStatus(LiveSessionStatus.LIVE);
    s.setStartedAt(LocalDateTime.now());
    return toResponse(sessionRepository.save(s));
  }

  @Transactional
  public LiveSessionResponse endSession(Long id, Long teacherId) {
    LiveSession s = sessionRepository.findById(id)
      .orElseThrow(() -> new RuntimeException("Session not found"));
    if (!s.getTeacherId().equals(teacherId)) throw new RuntimeException("Not authorized");
    s.setStatus(LiveSessionStatus.ENDED);
    s.setEndedAt(LocalDateTime.now());
    return toResponse(sessionRepository.save(s));
  }

  @Transactional
  public SessionAttendanceResponse joinSession(Long sessionId, Long studentId) {
    LiveSession s = sessionRepository.findById(sessionId)
      .orElseThrow(() -> new RuntimeException("Session not found"));

    SessionAttendance attendance = attendanceRepository
      .findBySessionIdAndStudentId(sessionId, studentId)
      .orElse(SessionAttendance.builder()
        .sessionId(sessionId).studentId(studentId).build());

    attendance.setJoinedAt(LocalDateTime.now());
    attendance.setStatus(AttendanceStatus.PRESENT);
    attendance = attendanceRepository.save(attendance);
    return toAttendanceResponse(attendance);
  }

  @Transactional
  public SessionAttendanceResponse leaveSession(Long sessionId, Long studentId) {
    SessionAttendance attendance = attendanceRepository
      .findBySessionIdAndStudentId(sessionId, studentId)
      .orElseThrow(() -> new RuntimeException("Attendance record not found"));

    LocalDateTime now = LocalDateTime.now();
    attendance.setLeftAt(now);
    if (attendance.getJoinedAt() != null) {
      int minutes = (int) Duration.between(attendance.getJoinedAt(), now).toMinutes();
      attendance.setDuration(Math.max(0, minutes));
    }

    LiveSession s = sessionRepository.findById(sessionId).orElse(null);
    if (s != null && s.getScheduledAt() != null && attendance.getJoinedAt() != null) {
      boolean late = attendance.getJoinedAt().isAfter(s.getScheduledAt().plusMinutes(5));
      attendance.setStatus(late ? AttendanceStatus.LATE : AttendanceStatus.PRESENT);
    }

    attendance = attendanceRepository.save(attendance);
    return toAttendanceResponse(attendance);
  }

  public List<SessionAttendanceResponse> getAttendance(Long sessionId, Long teacherId) {
    LiveSession s = sessionRepository.findById(sessionId)
      .orElseThrow(() -> new RuntimeException("Session not found"));
    if (!s.getTeacherId().equals(teacherId)) throw new RuntimeException("Not authorized");
    return attendanceRepository.findBySessionIdOrderByJoinedAtAsc(sessionId)
      .stream().map(this::toAttendanceResponse).collect(Collectors.toList());
  }

  public SessionAttendanceResponse getMyAttendance(Long sessionId, Long studentId) {
    SessionAttendance a = attendanceRepository
      .findBySessionIdAndStudentId(sessionId, studentId)
      .orElse(null);
    return a != null ? toAttendanceResponse(a) : null;
  }
}
