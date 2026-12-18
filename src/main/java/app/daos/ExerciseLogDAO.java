package app.daos;

import app.entities.ExerciseLog;
import app.exceptions.DatabaseException;
import app.exceptions.ResourceNotFoundException;
import app.exceptions.ValidationException;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.PersistenceException;
import jakarta.persistence.TypedQuery;

import java.util.List;

public class ExerciseLogDAO implements IDAO<ExerciseLog, Integer> {

    private final EntityManagerFactory emf;

    public ExerciseLogDAO(EntityManagerFactory emf) {
        this.emf = emf;
    }

    @Override
    public ExerciseLog create(ExerciseLog log) {
        if (log == null) {
            throw new ValidationException("Exercise log is required");
        }

        try (EntityManager em = emf.createEntityManager()) {
            em.getTransaction().begin();

            try {
                em.persist(log);
                em.getTransaction().commit();

            } catch (PersistenceException e) {
                if (em.getTransaction().isActive()) {
                    em.getTransaction().rollback();
                }

                throw new DatabaseException(
                        "Create exercise log failed",
                        e
                );

            } catch (RuntimeException e) {
                if (em.getTransaction().isActive()) {
                    em.getTransaction().rollback();
                }

                throw e;
            }
        }

        return log;
    }

    @Override
    public ExerciseLog getById(Integer id) {
        if (id == null) {
            throw new ValidationException(
                    "Exercise log id is required"
            );
        }

        try (EntityManager em = emf.createEntityManager()) {
            try {
                ExerciseLog log = em.find(ExerciseLog.class, id);

                if (log != null) {
                    return log;
                }

                throw new ResourceNotFoundException(
                        "Exercise log not found"
                );

            } catch (PersistenceException e) {
                throw new DatabaseException(
                        "Get exercise log failed",
                        e
                );
            }
        }
    }

    public ExerciseLog getByIdWithSets(Integer id) {
        if (id == null) {
            throw new ValidationException(
                    "Exercise log id is required"
            );
        }

        try (EntityManager em = emf.createEntityManager()) {
            try {
                TypedQuery<ExerciseLog> query =
                        em.createQuery(
                                "SELECT DISTINCT l " +
                                        "FROM ExerciseLog l " +
                                        "JOIN FETCH l.trainingSession s " +
                                        "JOIN FETCH l.exercise e " +
                                        "LEFT JOIN FETCH l.sets " +
                                        "WHERE l.id = :id",
                                ExerciseLog.class
                        );

                query.setParameter("id", id);

                List<ExerciseLog> results = query.getResultList();

                if (results.isEmpty()) {
                    throw new ResourceNotFoundException(
                            "Exercise log not found"
                    );
                }

                return results.get(0);

            } catch (PersistenceException e) {
                throw new DatabaseException(
                        "Get exercise log with sets failed",
                        e
                );
            }
        }
    }


    public List<ExerciseLog> getByTrainingSessionId(Integer trainingSessionId) {
        if (trainingSessionId == null) {
            throw new ValidationException(
                    "Training session id is required"
            );
        }

        try (EntityManager em = emf.createEntityManager()) {
            try {
                TypedQuery<ExerciseLog> query =
                        em.createQuery(
                                "SELECT DISTINCT l " +
                                        "FROM ExerciseLog l " +
                                        "JOIN FETCH l.exercise e " +
                                        "LEFT JOIN FETCH l.sets " +
                                        "WHERE l.trainingSession.id = :sessionId " +
                                        "ORDER BY l.id",
                                ExerciseLog.class
                        );

                query.setParameter("sessionId", trainingSessionId);

                return query.getResultList();

            } catch (PersistenceException e) {
                throw new DatabaseException(
                        "Get exercise logs for training session failed",
                        e
                );
            }
        }
    }


    @Override
    public List<ExerciseLog> getAll() {
        try (EntityManager em = emf.createEntityManager()) {
            try {
                TypedQuery<ExerciseLog> query =
                        em.createQuery(
                                "SELECT l FROM ExerciseLog l",
                                ExerciseLog.class
                        );

                return query.getResultList();

            } catch (PersistenceException e) {
                throw new DatabaseException(
                        "Get exercise logs failed",
                        e
                );
            }
        }
    }

    public List<ExerciseLog> getPreviousPerformances(
            Integer exerciseId,
            Integer trainingProgramId,
            Integer currentSessionId
    ) {
        if (exerciseId == null
                || trainingProgramId == null
                || currentSessionId == null) {
            throw new ValidationException(
                    "Exercise, training program and session ids are required"
            );
        }

        try (EntityManager em = emf.createEntityManager()) {
            try {
                TypedQuery<ExerciseLog> query =
                        em.createQuery(
                                "SELECT DISTINCT l " +
                                        "FROM ExerciseLog l " +
                                        "JOIN FETCH l.trainingSession s " +
                                        "LEFT JOIN FETCH l.sets " +
                                        "WHERE l.exercise.id = :exerciseId " +
                                        "AND s.trainingProgram.id = :programId " +
                                        "AND s.completed = true " +
                                        "AND s.id <> :currentSessionId " +
                                        "ORDER BY s.trainingDate DESC, s.id DESC",
                                ExerciseLog.class
                        );

                query.setParameter("exerciseId", exerciseId);
                query.setParameter("programId", trainingProgramId);
                query.setParameter("currentSessionId", currentSessionId);

                return query.getResultList();

            } catch (PersistenceException e) {
                throw new DatabaseException(
                        "Get previous exercise performances failed",
                        e
                );
            }
        }
    }

    @Override
    public ExerciseLog update(ExerciseLog log) {
        if (log == null || log.getId() == null) {
            throw new ValidationException(
                    "Exercise log id is required"
            );
        }

        ExerciseLog updated;

        try (EntityManager em = emf.createEntityManager()) {
            em.getTransaction().begin();

            try {
                ExerciseLog existing =
                        em.find(ExerciseLog.class, log.getId());

                if (existing == null) {
                    throw new ResourceNotFoundException(
                            "Exercise log not found"
                    );
                }

                updated = em.merge(log);
                em.getTransaction().commit();

            } catch (PersistenceException e) {
                if (em.getTransaction().isActive()) {
                    em.getTransaction().rollback();
                }

                throw new DatabaseException(
                        "Update exercise log failed",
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

    @Override
    public boolean delete(Integer id) {
        if (id == null) {
            throw new ValidationException(
                    "Exercise log id is required"
            );
        }

        try (EntityManager em = emf.createEntityManager()) {
            em.getTransaction().begin();

            try {
                ExerciseLog log = em.find(ExerciseLog.class, id);

                if (log == null) {
                    throw new ResourceNotFoundException(
                            "Exercise log not found"
                    );
                }

                em.remove(log);
                em.getTransaction().commit();

            } catch (PersistenceException e) {
                if (em.getTransaction().isActive()) {
                    em.getTransaction().rollback();
                }

                throw new DatabaseException(
                        "Delete exercise log failed",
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
