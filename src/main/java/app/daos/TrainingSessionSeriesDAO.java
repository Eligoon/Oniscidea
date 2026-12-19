package app.daos;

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
                                                    "AND s.completed = false",
                                            TrainingSession.class
                                    )
                                    .setParameter("seriesId", seriesId)
                                    .setParameter("today", LocalDate.now())
                                    .getResultList();

                    futureSessions.forEach(em::remove);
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
