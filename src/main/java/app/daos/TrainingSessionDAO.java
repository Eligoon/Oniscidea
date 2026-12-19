package app.daos;

import app.entities.TrainingSession;
import app.exceptions.DatabaseException;
import app.exceptions.ResourceNotFoundException;
import app.exceptions.ValidationException;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.PersistenceException;
import jakarta.persistence.TypedQuery;

import java.time.LocalDate;
import java.util.List;

public class TrainingSessionDAO
        implements IDAO<TrainingSession, Integer> {

    private final EntityManagerFactory emf;

    public TrainingSessionDAO(EntityManagerFactory emf) {
        this.emf = emf;
    }

    @Override
    public TrainingSession create(TrainingSession session) {
        if (session == null) {
            throw new ValidationException(
                    "Training session is required"
            );
        }

        try (EntityManager em = emf.createEntityManager()) {
            em.getTransaction().begin();

            try {
                em.persist(session);
                em.getTransaction().commit();

            } catch (PersistenceException e) {
                if (em.getTransaction().isActive()) {
                    em.getTransaction().rollback();
                }

                throw new DatabaseException(
                        "Create training session failed",
                        e
                );

            } catch (RuntimeException e) {
                if (em.getTransaction().isActive()) {
                    em.getTransaction().rollback();
                }

                throw e;
            }
        }

        return session;
    }

    @Override
    public TrainingSession getById(Integer id) {
        if (id == null) {
            throw new ValidationException(
                    "Training session id is required"
            );
        }

        try (EntityManager em = emf.createEntityManager()) {
            try {
                List<TrainingSession> sessions =
                        em.createQuery(
                                        "SELECT s FROM TrainingSession s " +
                                                "LEFT JOIN FETCH s.series " +
                                                "WHERE s.id = :id " +
                                                "AND s.deletedAt IS NULL",
                                        TrainingSession.class
                                )
                                .setParameter("id", id)
                                .getResultList();

                if (!sessions.isEmpty()) {
                    return sessions.get(0);
                }

                throw new ResourceNotFoundException(
                        "Training session not found"
                );

            } catch (PersistenceException e) {
                throw new DatabaseException(
                        "Get training session failed",
                        e
                );
            }
        }
    }

    @Override
    public List<TrainingSession> getAll() {
        try (EntityManager em = emf.createEntityManager()) {
            try {
                TypedQuery<TrainingSession> query =
                        em.createQuery(
                                "SELECT s FROM TrainingSession s " +
                                        "LEFT JOIN FETCH s.series " +
                                        "WHERE s.deletedAt IS NULL",
                                TrainingSession.class
                        );

                return query.getResultList();

            } catch (PersistenceException e) {
                throw new DatabaseException(
                        "Get training sessions failed",
                        e
                );
            }
        }
    }

    public List<TrainingSession> getByDateRange(
            LocalDate from,
            LocalDate to
    ) {
        if (from == null || to == null || to.isBefore(from)) {
            throw new ValidationException(
                    "A valid training session date range is required"
            );
        }

        try (EntityManager em = emf.createEntityManager()) {
            try {
                return em.createQuery(
                                "SELECT s FROM TrainingSession s " +
                                        "LEFT JOIN FETCH s.series " +
                                        "WHERE s.deletedAt IS NULL " +
                                        "AND s.trainingDate BETWEEN :from AND :to " +
                                        "ORDER BY s.trainingDate, s.startTime",
                                TrainingSession.class
                        )
                        .setParameter("from", from)
                        .setParameter("to", to)
                        .getResultList();

            } catch (PersistenceException e) {
                throw new DatabaseException(
                        "Get training sessions by date range failed",
                        e
                );
            }
        }
    }


    @Override
    public TrainingSession update(TrainingSession session) {
        if (session == null || session.getId() == null) {
            throw new ValidationException(
                    "Training session id is required"
            );
        }

        TrainingSession updated;

        try (EntityManager em = emf.createEntityManager()) {
            em.getTransaction().begin();

            try {
                List<TrainingSession> sessions =
                        em.createQuery(
                                        "SELECT s FROM TrainingSession s " +
                                                "LEFT JOIN FETCH s.series " +
                                                "WHERE s.id = :id " +
                                                "AND s.deletedAt IS NULL",
                                        TrainingSession.class
                                )
                                .setParameter("id", session.getId())
                                .getResultList();

                if (sessions.isEmpty()) {
                    throw new ResourceNotFoundException(
                            "Training session not found"
                    );
                }

                updated = sessions.get(0);

                updated.update(
                        session.getTrainingDate(),
                        session.getStartTime(),
                        session.getEndTime(),
                        session.isCompleted(),
                        session.getNotes(),
                        session.getCalendar(),
                        session.getTrainingProgram()
                );

                em.getTransaction().commit();

            } catch (PersistenceException e) {
                if (em.getTransaction().isActive()) {
                    em.getTransaction().rollback();
                }

                throw new DatabaseException(
                        "Update training session failed",
                        e
                );

            } catch (RuntimeException e) {
                if (em.getTransaction().isActive()) {
                    em.getTransaction().rollback();
                }

                throw e;
            }
        }

        return updated;
    }


    public void softDelete(TrainingSession session) {
        if (session == null || session.getId() == null) {
            throw new ValidationException(
                    "Training session id is required"
            );
        }

        try (EntityManager em = emf.createEntityManager()) {
            em.getTransaction().begin();

            try {
                TrainingSession managed =
                        em.find(
                                TrainingSession.class,
                                session.getId()
                        );

                if (managed == null || managed.getDeletedAt() != null) {
                    throw new ResourceNotFoundException(
                            "Training session not found"
                    );
                }

                managed.markDeleted();
                em.getTransaction().commit();

            } catch (RuntimeException e) {
                if (em.getTransaction().isActive()) {
                    em.getTransaction().rollback();
                }

                if (e instanceof PersistenceException) {
                    throw new DatabaseException(
                            "Delete training session failed",
                            e
                    );
                }

                throw e;
            }
        }
    }

    @Override
    public boolean delete(Integer id) {
        if (id == null) {
            throw new ValidationException(
                    "Training session id is required"
            );
        }

        try (EntityManager em = emf.createEntityManager()) {
            em.getTransaction().begin();

            try {
                TrainingSession session =
                        em.find(
                                TrainingSession.class,
                                id
                        );

                if (session == null) {
                    throw new ResourceNotFoundException(
                            "Training session not found"
                    );
                }

                em.remove(session);
                em.getTransaction().commit();

            } catch (PersistenceException e) {
                if (em.getTransaction().isActive()) {
                    em.getTransaction().rollback();
                }

                throw new DatabaseException(
                        "Delete training session failed",
                        e
                );

            } catch (RuntimeException e) {
                if (em.getTransaction().isActive()) {
                    em.getTransaction().rollback();
                }

                throw e;
            }
        }

        return true;
    }
}
