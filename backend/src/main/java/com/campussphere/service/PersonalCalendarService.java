package com.campussphere.service;

import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

import com.campussphere.config.RlsContext;
import com.campussphere.model.PersonalCalendarEventRequest;
import com.campussphere.model.PersonalCalendarEventResponse;
import jakarta.transaction.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class PersonalCalendarService {
    private static final Set<String> CATEGORIES = Set.of("PERSONAL", "STUDY", "EXAM", "REMINDER");

    private final JdbcTemplate jdbc;
    private final RlsContext rlsContext;

    private static final RowMapper<PersonalCalendarEventResponse> MAPPER = (rs, rowNum) ->
            new PersonalCalendarEventResponse(
                    rs.getObject("id", UUID.class),
                    rs.getString("title"),
                    rs.getString("description"),
                    rs.getObject("event_date", java.time.LocalDate.class),
                    rs.getObject("start_time", java.time.LocalTime.class),
                    rs.getObject("end_time", java.time.LocalTime.class),
                    rs.getString("location"),
                    rs.getString("category"),
                    rs.getTimestamp("created_at").toInstant(),
                    rs.getTimestamp("updated_at").toInstant()
            );

    public PersonalCalendarService(JdbcTemplate jdbc, RlsContext rlsContext) {
        this.jdbc = jdbc;
        this.rlsContext = rlsContext;
    }

    @Transactional
    public List<PersonalCalendarEventResponse> list(Jwt jwt) {
        UUID userId = authenticatedUser(jwt);
        rlsContext.apply(userId);
        return jdbc.query("""
                SELECT id, title, description, event_date, start_time, end_time,
                       location, category, created_at, updated_at
                FROM public.personal_calendar_events
                WHERE user_id = ?
                ORDER BY event_date, start_time NULLS LAST, created_at
                """, MAPPER, userId);
    }

    @Transactional
    public PersonalCalendarEventResponse create(Jwt jwt, PersonalCalendarEventRequest request) {
        UUID userId = authenticatedUser(jwt);
        rlsContext.apply(userId);
        validateTimes(request);
        UUID id = jdbc.queryForObject("""
                INSERT INTO public.personal_calendar_events
                    (user_id, title, description, event_date, start_time, end_time, location, category)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                RETURNING id
                """, (rs, rowNum) -> rs.getObject("id", UUID.class),
                userId, request.title().trim(),
                request.description() == null ? "" : request.description().trim(),
                request.eventDate(), request.startTime(), request.endTime(),
                request.location() == null ? "" : request.location().trim(),
                normalizeCategory(request.category()));
        return find(userId, id);
    }

    @Transactional
    public PersonalCalendarEventResponse update(Jwt jwt, UUID eventId,
                                                PersonalCalendarEventRequest request) {
        UUID userId = authenticatedUser(jwt);
        rlsContext.apply(userId);
        validateTimes(request);
        int changed = jdbc.update("""
                UPDATE public.personal_calendar_events
                SET title = ?, description = ?, event_date = ?, start_time = ?,
                    end_time = ?, location = ?, category = ?, updated_at = now()
                WHERE id = ? AND user_id = ?
                """,
                request.title().trim(),
                request.description() == null ? "" : request.description().trim(),
                request.eventDate(), request.startTime(), request.endTime(),
                request.location() == null ? "" : request.location().trim(),
                normalizeCategory(request.category()), eventId, userId);
        if (changed == 0) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Calendar event not found.");
        }
        return find(userId, eventId);
    }

    @Transactional
    public void delete(Jwt jwt, UUID eventId) {
        UUID userId = authenticatedUser(jwt);
        rlsContext.apply(userId);
        int changed = jdbc.update("""
                DELETE FROM public.personal_calendar_events
                WHERE id = ? AND user_id = ?
                """, eventId, userId);
        if (changed == 0) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Calendar event not found.");
        }
    }

    private PersonalCalendarEventResponse find(UUID userId, UUID eventId) {
        List<PersonalCalendarEventResponse> rows = jdbc.query("""
                SELECT id, title, description, event_date, start_time, end_time,
                       location, category, created_at, updated_at
                FROM public.personal_calendar_events
                WHERE id = ? AND user_id = ?
                """, MAPPER, eventId, userId);
        if (rows.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Calendar event not found.");
        }
        return rows.getFirst();
    }

    private void validateTimes(PersonalCalendarEventRequest request) {
        if (request.startTime() != null && request.endTime() != null
                && request.endTime().isBefore(request.startTime())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "End time must be after the start time.");
        }
    }

    private String normalizeCategory(String category) {
        String value = category == null ? "PERSONAL" : category.trim().toUpperCase(Locale.ROOT);
        if (!CATEGORIES.contains(value)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Choose Personal, Study, Exam or Reminder as the event category.");
        }
        return value;
    }

    private UUID authenticatedUser(Jwt jwt) {
        try {
            return rlsContext.userIdFromSubject(jwt.getSubject());
        } catch (IllegalArgumentException exception) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, exception.getMessage());
        }
    }
}
