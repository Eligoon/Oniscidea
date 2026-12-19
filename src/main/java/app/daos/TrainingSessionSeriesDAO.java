package app.daos;

import app.entities.TrainingCalendar;
import app.entities.TrainingProgram;
import app.entities.TrainingSession;
import app.entities.TrainingSessionSeries;
import app.exceptions.DatabaseException;
import app.exceptions.ResourceNotFoundException;
import app.exceptions.ValidationException;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.LockModeType;
import jakarta.persistence.PersistenceException;
import jakarta.persistence.TypedQuery;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.time.temporal.TemporalAdjusters;
import java.util.List;

public class TrainingSessionSeriesDAO {

    private final EntityManagerFactory emf;

    public TrainingSessionSeriesDAO(EntityManagerFactory emf) {
        this.emf = emf;
    }

    public TrainingSession createWithFirstSession(
            TrainingSessionSeries series,
            TrainingSession firstSession
    ) {
        if (series == null || firstSession == null) {
            throw new ValidationException(
                    "Series and training session are required"
            );
        }

        try (EntityManager em = emf.createEntityManager()) {
            em.getTransaction().begin();

            try {
                em.persist(series);
                firstSession.setSeries(series);
                em.persist(firstSession);
                em.getTransaction().commit();

                return firstSession;

            } catch (RuntimeException e) {
                if (em.getTransaction().isActive()) {
                    em.getTransaction().rollback();
                }

                if (e instanceof PersistenceException) {
                    throw new DatabaseException(
                            "Create recurring training session failed",
                            e
                    );
                }

                throw e;
            }
        }
    }

    public TrainingSessionSeries getById(Integer id) {
        if (id == null) {
            throw new ValidationException(
                    "Training session series id is required"
            );
        }

        try (EntityManager em = emf.createEntityManager()) {
            try {
                TrainingSessionSeries series =
                        em.find(TrainingSessionSeries.class, id);

                if (series == null) {
                    throw new ResourceNotFoundException(
                            "Training session series not found"
                    );
                }

                return series;

            } catch (PersistenceException e) {
                throw new DatabaseException(
                        "Get training session series failed",
                        e
                );
            }
        }
    }

    public void generateOccurrences(
            Integer calendarId,
            LocalDate from,
            LocalDate to
    ) {
        if (calendarId == null || from == null || to == null
                || to.isBefore(from)) {
            throw new ValidationException(
                    "A valid calendar and date range are required"
            );
        }

        try (EntityManager em = emf.createEntityManager()) {
            em.getTransaction().begin();

            try {
                TypedQuery<TrainingSessionSeries> query =
                        em.createQuery(
                                "SELECT s FROM TrainingSessionSeries s " +
                                        "WHERE s.calendar.id = :calendarId " +
                                        "AND s.active = true " +
                                        "AND s.startDate <= :to " +
                                        "AND (s.endDate IS NULL OR s.endDate >= :from)",
                                TrainingSessionSeries.class
                        );

                query.setParameter("calendarId", calendarId);
                query.setParameter("from", from);
                query.setParameter("to", to);
                query.setLockMode(LockModeType.PESSIMISTIC_WRITE);

                for (TrainingSessionSeries series :
                        query.getResultList()) {

                    LocalDate first = series.getStartDate().isAfter(from)
                            ? series.getStartDate()
                            : from;

                    LocalDate occurrence = first.with(
                            TemporalAdjusters.nextOrSame(
                                    series.getStartDate().getDayOfWeek()
                            )
                    );

                    while (!occurrence.isAfter(to)
                            && (series.getEndDate() == null
                            || !occurrence.isAfter(series.getEndDate()))) {

                        Long count = em.createQuery(
                                        "SELECT COUNT(s) FROM TrainingSession s " +
                                                "WHERE s.series.id = :seriesId " +
                                                "AND s.seriesOccurrenceDate = :date",
                                        Long.class
                                )
                                .setParameter("seriesId", series.getId())
                                .setParameter("date", occurrence)
                                .getSingleResult();

                        if (count == 0) {
                            em.persist(
                                    new TrainingSession(
                                            occurrence,
                                            series.getStartTime(),
                                            series.getEndTime(),
                                            series.getCalendar(),
                                            series.getTrainingProgram(),
                                            null,
                                            series
                                    )
                            );
                        }

                        occurrence = occurrence.plusWeeks(1);
                    }
                }

                em.getTransaction().commit();

            } catch (RuntimeException e) {
                if (em.getTransaction().isActive()) {
                    em.getTransaction().rollback();
                }

                if (e instanceof PersistenceException) {
                    throw new DatabaseException(
                            "Generate recurring training sessions failed",
                            e
                    );
                }

                throw e;
            }
        }
    }

    public TrainingSession updateThisAndFuture(
            Integer sessionId,
            LocalDate newTrainingDate,
            LocalTime startTime,
            LocalTime endTime,
            String notes,
            TrainingCalendar calendar,
            TrainingProgram trainingProgram
    ) {
        if (sessionId == null || newTrainingDate == null
                || startTime == null || endTime == null
                || calendar == null || trainingProgram == null) {
            throw new ValidationException(
                    "All training session details are required"
            );
        }

        if (!endTime.isAfter(startTime)) {
            throw new ValidationException(
                    "End time must be after start time"
            );
        }

        try (EntityManager em = emf.createEntityManager()) {
            em.getTransaction().begin();

            try {
                TrainingSession selectedSession =
                        em.createQuery(
                                        "SELECT s FROM TrainingSession s " +
                                                "JOIN FETCH s.series " +
                                                "JOIN FETCH s.calendar " +
                                                "JOIN FETCH s.trainingProgram " +
                                                "WHERE s.id = :sessionId " +
                                                "AND s.deletedAt IS NULL",
                                        TrainingSession.class
                                )
                                .setParameter("sessionId", sessionId)
                                .setLockMode(LockModeType.PESSIMISTIC_WRITE)
                                .getResultStream()
                                .findFirst()
                                .orElseThrow(() ->
                                        new ResourceNotFoundException(
                                                "Training session not found"
                                        )
                                );

                TrainingSessionSeries originalSeries =
                        selectedSession.getSeries();

                if (originalSeries == null) {
                    throw new ValidationException(
                            "This training session does not belong to a recurring series"
                    );
                }

                if (selectedSession.isCompleted()) {
                    throw new ValidationException(
                            "A completed session cannot be used to update this and future sessions"
                    );
                }

                LocalDate originalOccurrenceDate =
                        selectedSession.getSeriesOccurrenceDate();

                if (originalOccurrenceDate == null) {
                    throw new ValidationException(
                            "The original occurrence date is missing"
                    );
                }

                long occurrenceDayShift = ChronoUnit.DAYS.between(
                        originalOccurrenceDate,
                        newTrainingDate
                );

                long trainingDayShift = ChronoUnit.DAYS.between(
                        selectedSession.getTrainingDate(),
                        newTrainingDate
                );

                LocalDate newEndDate =
                        originalSeries.getEndDate() == null
                                ? null
                                : originalSeries.getEndDate()
                                .plusDays(occurrenceDayShift);

                List<TrainingSession> futureSessions =
                        em.createQuery(
                                        "SELECT s FROM TrainingSession s " +
                                                "WHERE s.series.id = :seriesId " +
                                                "AND s.seriesOccurrenceDate >= :occurrenceDate",
                                        TrainingSession.class
                                )
                                .setParameter(
                                        "seriesId",
                                        originalSeries.getId()
                                )
                                .setParameter(
                                        "occurrenceDate",
                                        originalOccurrenceDate
                                )
                                .setLockMode(LockModeType.PESSIMISTIC_WRITE)
                                .getResultList();

                TrainingCalendar managedCalendar =
                        em.getReference(
                                TrainingCalendar.class,
                                calendar.getId()
                        );

                TrainingProgram managedTrainingProgram =
                        em.getReference(
                                TrainingProgram.class,
                                trainingProgram.getId()
                        );

                TrainingSessionSeries newSeries =
                        new TrainingSessionSeries(
                                newTrainingDate,
                                newEndDate,
                                startTime,
                                endTime,
                                managedCalendar,
                                managedTrainingProgram
                        );

                em.persist(newSeries);

                if (originalOccurrenceDate.isAfter(
                        originalSeries.getStartDate()
                )) {
                    originalSeries.updateSchedule(
                            originalSeries.getStartDate(),
                            originalOccurrenceDate.minusWeeks(1),
                            originalSeries.getStartTime(),
                            originalSeries.getEndTime(),
                            originalSeries.getCalendar(),
                            originalSeries.getTrainingProgram()
                    );
                } else {
                    originalSeries.stop();
                }

                for (TrainingSession session : futureSessions) {

                    LocalDate newOccurrenceDate =
                            session.getSeriesOccurrenceDate()
                                    .plusDays(occurrenceDayShift);

                    session.setSeries(newSeries);
                    session.updateSeriesOccurrenceDate(newOccurrenceDate);

                    if (!session.isCompleted()
                            && session.getDeletedAt() == null) {

                        session.updateOccurrence(
                                session.getTrainingDate()
                                        .plusDays(trainingDayShift),
                                startTime,
                                endTime,
                                session.getId().equals(sessionId)
                                        ? notes
                                        : session.getNotes(),
                                managedCalendar,
                                managedTrainingProgram
                        );
                    }
                }

                em.getTransaction().commit();

                return selectedSession;

            } catch (RuntimeException e) {
                if (em.getTransaction().isActive()) {
                    em.getTransaction().rollback();
                }

                if (e instanceof PersistenceException) {
                    throw new DatabaseException(
                            "Update recurring training sessions failed",
                            e
                    );
                }

                throw e;
            }
        }
    }

    public void stop(
            Integer seriesId,
            boolean removeFutureUncompleted
    ) {
        if (seriesId == null) {
            throw new ValidationException(
                    "Training session series id is required"
            );
        }

        try (EntityManager em = emf.createEntityManager()) {
            em.getTransaction().begin();

            try {
                TrainingSessionSeries series =
                        em.find(
                                TrainingSessionSeries.class,
                                seriesId,
                                LockModeType.PESSIMISTIC_WRITE
                        );

                if (series == null) {
                    throw new ResourceNotFoundException(
                            "Training session series not found"
                    );
                }

                series.stop();

                if (removeFutureUncompleted) {

                    List<TrainingSession> futureSessions =
                            em.createQuery(
                                            "SELECT s FROM TrainingSession s " +
                                                    "WHERE s.series.id = :seriesId " +
                                                    "AND s.trainingDate >= :today " +
                                                    "AND s.completed = false " +
                                                    "AND s.deletedAt IS NULL",
                                            TrainingSession.class
                                    )
                                    .setParameter("seriesId", seriesId)
                                    .setParameter("today", LocalDate.now())
                                    .getResultList();

                    futureSessions.forEach(
                            TrainingSession::markDeleted
                    );
                }

                em.getTransaction().commit();

            } catch (RuntimeException e) {
                if (em.getTransaction().isActive()) {
                    em.getTransaction().rollback();
                }

                if (e instanceof PersistenceException) {
                    throw new DatabaseException(
                            "Stop recurring training session series failed",
                            e
                    );
                }

                throw e;
            }
        }
    }
}
