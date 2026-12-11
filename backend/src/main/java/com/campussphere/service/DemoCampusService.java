package com.campussphere.service;

import com.campussphere.model.Announcement;
import com.campussphere.model.Course;
import com.campussphere.model.CreateAnnouncementRequest;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class DemoCampusService {
    private final List<Course> courses = List.of(
            new Course("c1", "ETE-3521", "Digital Signal Processing", "EEE", 44, "Nusrat Jahan"),
            new Course("c2", "ETE-3522", "Design of Electronic Systems", "EEE", 42, "Zihad"),
            new Course("c3", "ETE-3523", "Microprocessor & Interfacing", "EEE", 39, "Tanim Ahmed"),
            new Course("c4", "ETE-3503", "Digital Electronics", "EEE", 41, "Mim Akter")
    );
    private final CopyOnWriteArrayList<Announcement> announcements = new CopyOnWriteArrayList<>();
    private final AtomicLong ids = new AtomicLong(100);

    public DemoCampusService() {
        announcements.add(new Announcement(1, "ETE-3522", "Class Test", "CT 1 – Linear Block Codes",
                "Linear Block Codes", "CT 1", java.time.LocalDate.of(2026, 12, 15), "10:00", "11:00",
                "Chapters 6.4.3–6.4.9", "Bring your student ID.", "Published", LocalDateTime.now()));
    }

    public List<Course> getCourses() { return courses; }

    public List<Announcement> getAnnouncements() {
        return announcements.stream().sorted(Comparator.comparing(Announcement::createdAt).reversed()).toList();
    }

    public Announcement createAnnouncement(CreateAnnouncementRequest request) {
        boolean exists = courses.stream().anyMatch(c -> c.code().equalsIgnoreCase(request.courseCode()));
        if (!exists) throw new IllegalArgumentException("Unknown course code: " + request.courseCode());
        String ref = request.referenceLabel() == null ? "" : request.referenceLabel().trim();
        String topic = request.topic() == null ? "" : request.topic().trim();
        String title = switch (request.type()) {
            case "Class Test" -> (ref.isBlank() ? "Class Test" : ref) + " – " + request.courseCode();
            case "Class" -> (ref.isBlank() ? "Class" : ref) + " – " + request.courseCode();
            case "Midterm Exam", "Final Exam" -> request.type() + " – " + request.courseCode();
            case "Assignment" -> (ref.isBlank() ? "Assignment" : ref) + " – " + request.courseCode();
            case "Lab" -> (ref.isBlank() ? "Lab Session" : ref) + " – " + request.courseCode();
            case "Project" -> "Project Announcement – " + request.courseCode();
            default -> topic.isBlank() ? "General Announcement – " + request.courseCode() : topic;
        };
        Announcement created = new Announcement(ids.incrementAndGet(), request.courseCode(), request.type(), title,
                topic, ref, request.eventDate(), request.startTime(), request.endTime(), request.syllabus(),
                request.details(), "Published", LocalDateTime.now());
        announcements.add(created);
        return created;
    }
}
