package app.services;

import app.daos.ProfileDAO;
import app.daos.TrainingCalendarDAO;
import app.daos.TrainingProgramDAO;
import app.daos.TrainingSessionDAO;
import app.daos.TrainingSessionSeriesDAO;
import app.dtos.TrainingSessionDTO;
import app.entities.Profile;
import app.entities.TrainingCalendar;
import app.entities.TrainingProgram;
import app.entities.TrainingSession;
import app.entities.TrainingSessionSeries;
import app.exceptions.ApiException;
import app.exceptions.ValidationException;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public class TrainingSessionService {

    private final TrainingSessionDAO trainingSessionDAO;
    private final TrainingCalendarDAO trainingCalendarDAO;
    private final TrainingProgramDAO trainingProgramDAO;
    private final ProfileDAO profileDAO;
    private final TrainingSessionSeriesDAO trainingSessionSeriesDAO;

    public TrainingSessionService(
            TrainingSessionDAO trainingSessionDAO,
            TrainingCalendarDAO trainingCalendarDAO,
            TrainingProgramDAO trainingProgramDAO,
            ProfileDAO profileDAO,
            TrainingSessionSeriesDAO trainingSessionSeriesDAO
    ) {
        this.trainingSessionDAO = trainingSessionDAO;
        this.trainingCalendarDAO = trainingCalendarDAO;
        this.trainingProgramDAO = trainingProgramDAO;
        this.profileDAO = profileDAO;
        this.trainingSessionSeriesDAO = trainingSessionSeriesDAO;
    }

    public TrainingSessionDTO createTrainingSession(
            LocalDate trainingDate,
            LocalTime startTime,
            LocalTime endTime,
            Integer calendarId,
            Integer trainingProgramId,
            String notes,
            boolean repeatWeekly,
            LocalDate recurrenceEndDate,
            Integer authenticatedUserId
    ) {
        requireAuthenticatedUser(authenticatedUserId);

        validateSessionDetails(
                trainingDate,
                startTime,
                endTime,
                calendarId,
                trainingProgramId
        );

        TrainingCalendar calendar =
                trainingCalendarDAO.getById(calendarId);

        TrainingProgram trainingProgram =
                trainingProgramDAO.getById(trainingProgramId);

        ensureCalendarOwnership(calendar, authenticatedUserId);
        ensureTrainingProgramOwnership(
                trainingProgram,
                authenticatedUserId
        );

        // Make sure the calendar and training program
        // belong to the same profile.
        if (!calendar.getProfile().getId()
                .equals(trainingProgram.getProfile().getId())) {
            throw new ValidationException(
                    "Calendar and training program must belong to the same profile"
            );
        }

        if (repeatWeekly && recurrenceEndDate != null
                && recurrenceEndDate.isBefore(trainingDate)) {
            throw new ValidationException(
                    "Recurrence end date cannot be before the first training date"
            );
        }

        TrainingSession session;
        TrainingSession created;

        if (repeatWeekly) {

            TrainingSessionSeries series =
                    new TrainingSessionSeries(
                            trainingDate,
                            recurrenceEndDate,
                            startTime,
                            endTime,
                            calendar,
                            trainingProgram
                    );

            session = new TrainingSession(
                    trainingDate,
                    startTime,
                    endTime,
                    calendar,
                    trainingProgram,
                    notes,
                    series
            );

            created =
                    trainingSessionSeriesDAO.createWithFirstSession(
                            series,
                            session
                    );

        } else {

            session = new TrainingSession(
                    trainingDate,
                    startTime,
                    endTime,
                    calendar,
                    trainingProgram,
                    notes
            );

            created = trainingSessionDAO.create(session);
        }

        return toDTO(created);
    }

    public TrainingSessionDTO getTrainingSession(
            Integer id,
            Integer authenticatedUserId
    ) {
        requireAuthenticatedUser(authenticatedUserId);

        if (id == null) {
            throw new ValidationException(
                    "Training session id is required"
            );
        }

        TrainingSession session =
                trainingSessionDAO.getById(id);

        ensureSessionOwnership(session, authenticatedUserId);

        return toDTO(session);
    }

    public List<TrainingSessionDTO> getAllTrainingSessions(
            Integer authenticatedUserId
    ) {
        requireAuthenticatedUser(authenticatedUserId);

        List<TrainingSession> sessions =
                trainingSessionDAO.getAll();

        return sessions.stream()
                .filter(session -> isOwnedByUser(
                        session,
                        authenticatedUserId
                ))
                .map(this::toDTO)
                .toList();
    }

    public List<TrainingSessionDTO> getTrainingSessionsForRange(
            LocalDate from,
            LocalDate to,
            Integer authenticatedUserId
    ) {
        requireAuthenticatedUser(authenticatedUserId);

        if (from == null || to == null || to.isBefore(from)) {
            throw new ValidationException(
                    "A valid date range is required"
            );
        }

        LocalDate generationFrom = from.isBefore(LocalDate.now())
                ? LocalDate.now()
                : from;

        // Generate missing occurrences only for calendars
        // owned by the authenticated user.
        if (!generationFrom.isAfter(to)) {
            for (TrainingCalendar calendar :
                    trainingCalendarDAO.getAll()) {

                if (isCalendarOwnedByUser(
                        calendar,
                        authenticatedUserId
                )) {
                    trainingSessionSeriesDAO.generateOccurrences(
                            calendar.getId(),
                            generationFrom,
                            to
                    );
                }
            }
        }

        return trainingSessionDAO.getByDateRange(from, to)
                .stream()
                .filter(session -> isOwnedByUser(
                        session,
                        authenticatedUserId
                ))
                .map(this::toDTO)
                .toList();
    }

    public void stopTrainingSessionSeries(
            Integer seriesId,
            boolean removeFutureUncompleted,
            Integer authenticatedUserId
    ) {
        requireAuthenticatedUser(authenticatedUserId);

        if (seriesId == null) {
            throw new ValidationException(
                    "Training session series id is required"
            );
        }

        TrainingSessionSeries series =
                trainingSessionSeriesDAO.getById(seriesId);

        TrainingCalendar calendar =
                trainingCalendarDAO.getById(
                        series.getCalendar().getId()
                );

        ensureCalendarOwnership(
                calendar,
                authenticatedUserId
        );

        trainingSessionSeriesDAO.stop(
                seriesId,
                removeFutureUncompleted
        );
    }

    public TrainingSessionDTO updateTrainingSession(
            Integer id,
            LocalDate trainingDate,
            LocalTime startTime,
            LocalTime endTime,
            Integer calendarId,
            Integer trainingProgramId,
            boolean completed,
            String notes,
            String editScope,
            Integer authenticatedUserId
    ) {
        requireAuthenticatedUser(authenticatedUserId);

        if (id == null) {
            throw new ValidationException(
                    "Training session id is required"
            );
        }

        validateSessionDetails(
                trainingDate,
                startTime,
                endTime,
                calendarId,
                trainingProgramId
        );

        if (editScope != null
                && !editScope.isBlank()
                && !editScope.equals("THIS")
                && !editScope.equals("THIS_AND_FUTURE")) {
            throw new ValidationException(
                    "Invalid training session edit scope"
            );
        }

        TrainingSession session =
                trainingSessionDAO.getById(id);

        ensureSessionOwnership(
                session,
                authenticatedUserId
        );

        TrainingCalendar calendar =
                trainingCalendarDAO.getById(calendarId);

        TrainingProgram trainingProgram =
                trainingProgramDAO.getById(trainingProgramId);

        ensureCalendarOwnership(
                calendar,
                authenticatedUserId
        );

        ensureTrainingProgramOwnership(
                trainingProgram,
                authenticatedUserId
        );

        if (!calendar.getProfile().getId()
                .equals(trainingProgram.getProfile().getId())) {
            throw new ValidationException(
                    "Calendar and training program must belong to the same profile"
            );
        }

        if ("THIS_AND_FUTURE".equals(editScope)) {

            if (session.getSeries() == null) {
                throw new ValidationException(
                        "This training session does not belong to a recurring series"
                );
            }

            TrainingSession updated =
                    trainingSessionSeriesDAO.updateThisAndFuture(
                            id,
                            trainingDate,
                            startTime,
                            endTime,
                            notes,
                            calendar,
                            trainingProgram
                    );

            return toDTO(updated);
        }

        session.update(
                trainingDate,
                startTime,
                endTime,
                completed,
                notes,
                calendar,
                trainingProgram
        );

        TrainingSession updated =
                trainingSessionDAO.update(session);

        return toDTO(updated);
    }

    public void deleteTrainingSession(
            Integer id,
            Integer authenticatedUserId
    ) {
        requireAuthenticatedUser(authenticatedUserId);

        if (id == null) {
            throw new ValidationException(
                    "Training session id is required"
            );
        }

        TrainingSession session =
                trainingSessionDAO.getById(id);

        ensureSessionOwnership(
                session,
                authenticatedUserId
        );

        if (session.getSeries() != null) {
            // Preserve a tombstone so that a later calendar
            // load cannot recreate this occurrence.
            trainingSessionDAO.softDelete(session);
        } else {
            trainingSessionDAO.delete(id);
        }
    }

    private void validateSessionDetails(
            LocalDate trainingDate,
            LocalTime startTime,
            LocalTime endTime,
            Integer calendarId,
            Integer trainingProgramId
    ) {
        if (trainingDate == null) {
            throw new ValidationException(
                    "Training date is required"
            );
        }

        if (startTime == null) {
            throw new ValidationException(
                    "Start time is required"
            );
        }

        if (endTime == null) {
            throw new ValidationException(
                    "End time is required"
            );
        }

        if (!endTime.isAfter(startTime)) {
            throw new ValidationException(
                    "End time must be after start time"
            );
        }

        if (calendarId == null) {
            throw new ValidationException(
                    "Calendar id is required"
            );
        }

        if (trainingProgramId == null) {
            throw new ValidationException(
                    "Training program id is required"
            );
        }
    }

    private boolean isOwnedByUser(
            TrainingSession session,
            Integer authenticatedUserId
    ) {
        TrainingCalendar calendar =
                trainingCalendarDAO.getById(
                        session.getCalendar().getId()
                );

        return isCalendarOwnedByUser(
                calendar,
                authenticatedUserId
        );
    }

    private boolean isCalendarOwnedByUser(
            TrainingCalendar calendar,
            Integer authenticatedUserId
    ) {
        Profile profile =
                profileDAO.getById(
                        calendar.getProfile().getId()
                );

        return profile.getUser().getId()
                .equals(authenticatedUserId);
    }

    private void ensureSessionOwnership(
            TrainingSession session,
            Integer authenticatedUserId
    ) {
        if (!isOwnedByUser(session, authenticatedUserId)) {
            throw new ApiException(
                    403,
                    "You do not have access to this training session"
            );
        }
    }

    private void ensureCalendarOwnership(
            TrainingCalendar calendar,
            Integer authenticatedUserId
    ) {
        if (!isCalendarOwnedByUser(
                calendar,
                authenticatedUserId
        )) {
            throw new ApiException(
                    403,
                    "You do not have access to this training calendar"
            );
        }
    }

    private void ensureTrainingProgramOwnership(
            TrainingProgram trainingProgram,
            Integer authenticatedUserId
    ) {
        Profile profile =
                profileDAO.getById(
                        trainingProgram.getProfile().getId()
                );

        if (!profile.getUser().getId()
                .equals(authenticatedUserId)) {
            throw new ApiException(
                    403,
                    "You do not have access to this training program"
            );
        }
    }

    private void requireAuthenticatedUser(
            Integer authenticatedUserId
    ) {
        if (authenticatedUserId == null) {
            throw new ApiException(
                    401,
                    "Authentication is required"
            );
        }
    }

    private TrainingSessionDTO toDTO(
            TrainingSession session
    ) {
        return new TrainingSessionDTO(
                session.getId(),
                session.getCalendar().getId(),
                session.getTrainingProgram().getId(),
                session.getTrainingDate(),
                session.getStartTime(),
                session.getEndTime(),
                session.isCompleted(),
                session.getNotes(),
                session.getSeries() != null,
                session.getSeries() == null
                        ? null
                        : session.getSeries().getEndDate(),
                session.getSeries() == null
                        ? null
                        : session.getSeries().getId()
        );
    }
}
