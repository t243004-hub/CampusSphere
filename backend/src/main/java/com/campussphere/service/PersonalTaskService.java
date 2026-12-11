package com.campussphere.service;

import java.util.List;
import java.util.Locale;
import java.util.UUID;
import com.campussphere.config.RlsContext;
import com.campussphere.model.PersonalTask;
import com.campussphere.model.TaskRequest;
import com.campussphere.model.TaskResponse;
import com.campussphere.repository.PersonalTaskRepository;
import jakarta.transaction.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class PersonalTaskService {
    private final PersonalTaskRepository tasks;
    private final RlsContext rlsContext;

    public PersonalTaskService(PersonalTaskRepository tasks, RlsContext rlsContext) {
        this.tasks = tasks;
        this.rlsContext = rlsContext;
    }

    @Transactional
    public List<TaskResponse> list(Jwt jwt) {
        UUID userId = rlsContext.userIdFromSubject(jwt.getSubject());
        rlsContext.apply(userId);
        return tasks.findAllByUserIdOrderByUpdatedAtDesc(userId).stream().map(TaskResponse::from).toList();
    }

    @Transactional
    public TaskResponse create(Jwt jwt, TaskRequest request) {
        UUID userId = rlsContext.userIdFromSubject(jwt.getSubject());
        rlsContext.apply(userId);
        PersonalTask task = tasks.save(new PersonalTask(userId, request.title().trim(),
                request.courseCode().trim().toUpperCase(), request.description(),
                request.dueDate(), normalizePriority(request.priority()), request.done()));
        return TaskResponse.from(task);
    }

    @Transactional
    public TaskResponse update(Jwt jwt, UUID taskId, TaskRequest request) {
        UUID userId = rlsContext.userIdFromSubject(jwt.getSubject());
        rlsContext.apply(userId);
        PersonalTask task = tasks.findByIdAndUserId(taskId, userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Task not found."));
        task.update(request.title().trim(), request.courseCode().trim().toUpperCase(),
                request.description(), request.dueDate(), normalizePriority(request.priority()), request.done());
        return TaskResponse.from(tasks.save(task));
    }

    @Transactional
    public void delete(Jwt jwt, UUID taskId) {
        UUID userId = rlsContext.userIdFromSubject(jwt.getSubject());
        rlsContext.apply(userId);
        PersonalTask task = tasks.findByIdAndUserId(taskId, userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Task not found."));
        tasks.delete(task);
    }

    private String normalizePriority(String priority) {
        if (priority == null) return "Medium";
        return switch (priority.trim().toLowerCase(Locale.ROOT)) {
            case "high" -> "High";
            case "low" -> "Low";
            default -> "Medium";
        };
    }
}