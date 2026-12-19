package app;

import app.config.BodyPartSeeder;
import app.config.ExerciseSeeder;
import app.config.HibernateConfig;
import app.controllers.*;
import app.daos.*;
import app.dtos.ErrorResponseDTO;
import app.exceptions.ApiException;
import app.services.*;
import io.javalin.Javalin;
import jakarta.persistence.EntityManagerFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.fasterxml.jackson.core.JsonProcessingException;

public class Main {

    private static final Logger logger =
            LoggerFactory.getLogger(Main.class);

    public static void main(String[] args) {

        EntityManagerFactory emf =
                HibernateConfig.getEntityManagerFactory();

        // DAOs used for seeding
        BodyPartDAO bodyPartDAO = new BodyPartDAO(emf);
        ExerciseDAO exerciseDAO = new ExerciseDAO(emf);

        // Seed body parts before exercises
        BodyPartSeeder.seed(bodyPartDAO);
        ExerciseSeeder.seed(exerciseDAO, bodyPartDAO);

        // Start API after seeding
        createApp(emf).start(7070);
    }

    public static Javalin createApp(EntityManagerFactory emf) {

        // Exercise DAO
        ExerciseDAO exerciseDAO = new ExerciseDAO(emf);

        // User
        UserDAO userDAO =
                new UserDAO(emf);

        UserService userService =
                new UserService(userDAO);

        JwtService jwtService =
                new JwtService();

        JwtAuthentication jwtAuthentication =
                new JwtAuthentication(jwtService);

        UserController userController =
                new UserController(
                        userService,
                        jwtService
                );

        // Profile
        ProfileDAO profileDAO =
                new ProfileDAO(emf);

        ProfileService profileService =
                new ProfileService(
                        profileDAO,
                        userDAO
                );

        ProfileController profileController =
                new ProfileController(profileService);

        // TrainingProgram
        TrainingProgramDAO trainingProgramDAO =
                new TrainingProgramDAO(emf);

        // TrainingSession DAO
        TrainingSessionDAO trainingSessionDAO =
                new TrainingSessionDAO(emf);

        TrainingSessionSeriesDAO trainingSessionSeriesDAO =
                new TrainingSessionSeriesDAO(emf);

        TrainingProgramService trainingProgramService =
                new TrainingProgramService(
                        trainingProgramDAO,
                        profileDAO,
                        trainingSessionDAO
                );

        TrainingProgramController trainingProgramController =
                new TrainingProgramController(
                        trainingProgramService
                );

        // TrainingProgramExercise
        TrainingProgramExerciseDAO trainingProgramExerciseDAO =
                new TrainingProgramExerciseDAO(emf);

        TrainingProgramExerciseService trainingProgramExerciseService =
                new TrainingProgramExerciseService(
                        trainingProgramExerciseDAO,
                        trainingProgramDAO,
                        exerciseDAO,
                        profileDAO
                );

        TrainingProgramExerciseController trainingProgramExerciseController =
                new TrainingProgramExerciseController(
                        trainingProgramExerciseService
                );

        // Exercises
        ExerciseService exerciseService =
                new ExerciseService(exerciseDAO, userDAO);

        ExerciseController exerciseController =
                new ExerciseController(exerciseService);

        // BodyPart
        BodyPartDAO bodyPartDAO =
                new BodyPartDAO(emf);

        BodyPartService bodyPartService =
                new BodyPartService(bodyPartDAO);

        BodyPartController bodyPartController =
                new BodyPartController(bodyPartService);

        // Exercise BodyPart
        ExerciseBodyPartService exerciseBodyPartService =
                new ExerciseBodyPartService(
                        exerciseDAO,
                        bodyPartDAO
                );

        ExerciseBodyPartController exerciseBodyPartController =
                new ExerciseBodyPartController(
                        exerciseBodyPartService
                );

        // TrainingSession
        TrainingCalendarDAO trainingCalendarDAO =
                new TrainingCalendarDAO(emf);

        TrainingSessionService trainingSessionService =
                new TrainingSessionService(
                        trainingSessionDAO,
                        trainingCalendarDAO,
                        trainingProgramDAO,
                        profileDAO,
                        trainingSessionSeriesDAO
                );

        TrainingSessionController trainingSessionController =
                new TrainingSessionController(
                        trainingSessionService
                );

        // TrainingCalendar
        TrainingCalendarService trainingCalendarService =
                new TrainingCalendarService(
                        trainingCalendarDAO,
                        profileDAO
                );

        TrainingCalendarController trainingCalendarController =
                new TrainingCalendarController(
                        trainingCalendarService
                );

        // Logs
        ExerciseLogDAO exerciseLogDAO =
                new ExerciseLogDAO(emf);

        SetLogDAO setLogDAO =
                new SetLogDAO(emf);

        ExerciseLogService exerciseLogService =
                new ExerciseLogService(
                        exerciseLogDAO,
                        trainingSessionDAO,
                        exerciseDAO,
                        trainingCalendarDAO,
                        profileDAO
                );

        SetLogService setLogService =
                new SetLogService(
                        setLogDAO,
                        exerciseLogDAO,
                        trainingSessionDAO,
                        trainingCalendarDAO,
                        profileDAO
                );

        ExerciseLogController exerciseLogController =
                new ExerciseLogController(
                        exerciseLogService
                );

        SetLogController setLogController =
                new SetLogController(
                        setLogService
                );

        // RIR Recommendation
        RirRecommendationService rirRecommendationService =
                new RirRecommendationService(
                        exerciseLogDAO,
                        trainingProgramExerciseDAO,
                        trainingCalendarDAO,
                        profileDAO
                );

        RirRecommendationController rirRecommendationController =
                new RirRecommendationController(
                        rirRecommendationService
                );

        // Note
        NoteDAO noteDAO =
                new NoteDAO(emf);

        NoteService noteService =
                new NoteService(
                        noteDAO,
                        profileDAO
                );

        NoteController noteController =
                new NoteController(
                        noteService
                );

        Javalin app =
                Javalin.create(config -> {

                    // CORS configuration: allow the local React frontend
                    config.bundledPlugins.enableCors(cors -> {
                        cors.addRule(it -> {
                            it.allowHost(
                                    "http://localhost:5173",
                                    "https://oniscidea.dk"
                            );
                        });
                    });

                    // Automatically handle OPTIONS requests for configured routes
                    config.bundledPlugins.enableHttpAllowedMethodsOnRoutes();

                    // Error handling
                    config.routes.exception(
                            ApiException.class,
                            (e, ctx) -> {
                                ctx.status(e.getCode());

                                ctx.json(
                                        new ErrorResponseDTO(
                                                e.getCode(),
                                                e.getMessage()
                                        )
                                );
                            }
                    );

                    config.routes.exception(
                            JsonProcessingException.class,
                            (e, ctx) -> {
                                logger.warn(
                                        "Invalid JSON request body: {}",
                                        e.getOriginalMessage()
                                );

                                ctx.status(400);
                                ctx.json(
                                        new ErrorResponseDTO(
                                                400,
                                                "Invalid JSON request body"
                                        )
                                );
                            }
                    );

                    config.routes.exception(
                            Exception.class,
                            (e, ctx) -> {
                                logger.error(
                                        "Unhandled exception",
                                        e
                                );

                                ctx.status(500);
                                ctx.json(
                                        new ErrorResponseDTO(
                                                500,
                                                "Internal server error"
                                        )
                                );
                            }
                    );

                    // Log incoming requests
                    config.routes.before(ctx -> {
                        logger.info(
                                "Incoming request: {} {}",
                                ctx.method(),
                                ctx.path()
                        );
                    });

                    // Log outgoing responses
                    config.routes.after(ctx -> {
                        logger.info(
                                "Response: {} {} -> {}",
                                ctx.method(),
                                ctx.path(),
                                ctx.status()
                        );
                    });

                    // JWT authentication middleware
                    config.routes.before(ctx -> {
                        String path = ctx.path();
                        String method = ctx.method().toString();

                        boolean publicRoute =
                                (path.equals("/api/users")
                                        && method.equals("POST"))
                                        || (path.equals("/api/login")
                                        && method.equals("POST"))
                                        || (path.matches("/api/exercises/\\d+")
                                        && method.equals("GET"))
                                        || (path.equals("/api/body-parts")
                                        && method.equals("GET"))
                                        || (path.matches("/api/body-parts/\\d+")
                                        && method.equals("GET"));

                        if (path.startsWith("/api/")
                                && !method.equals("OPTIONS")
                                && !publicRoute) {
                            jwtAuthentication.authenticate(ctx);
                        }
                    });

                    // Home
                    config.routes.get(
                            "/",
                            ctx -> ctx.result(
                                    "Training API is running"
                            )
                    );

                    // User routes
                    config.routes.post(
                            "/api/users",
                            userController::create
                    );

                    config.routes.get(
                            "/api/users",
                            userController::getAll
                    );

                    config.routes.get(
                            "/api/users/{id}",
                            userController::getById
                    );

                    config.routes.put(
                            "/api/users/{id}",
                            userController::update
                    );

                    config.routes.delete(
                            "/api/users/{id}",
                            userController::delete
                    );

                    config.routes.post(
                            "/api/login",
                            userController::login
                    );

                    // Profile routes
                    config.routes.post(
                            "/api/profiles",
                            profileController::create
                    );

                    config.routes.get(
                            "/api/profiles",
                            profileController::getAll
                    );

                    config.routes.get(
                            "/api/profiles/{id}",
                            profileController::getById
                    );

                    config.routes.put(
                            "/api/profiles/{id}",
                            profileController::update
                    );

                    config.routes.delete(
                            "/api/profiles/{id}",
                            profileController::delete
                    );

                    // TrainingProgram routes
                    config.routes.post(
                            "/api/training-programs",
                            trainingProgramController::create
                    );

                    config.routes.get(
                            "/api/training-programs",
                            trainingProgramController::getAll
                    );

                    config.routes.get(
                            "/api/training-programs/{id}",
                            trainingProgramController::getById
                    );

                    config.routes.put(
                            "/api/training-programs/{id}",
                            trainingProgramController::update
                    );

                    config.routes.delete(
                            "/api/training-programs/{id}",
                            trainingProgramController::delete
                    );

                    // Training program exercises routes
                    config.routes.post(
                            "/api/training-programs/{id}/exercises",
                            trainingProgramExerciseController::addExercise
                    );

                    config.routes.get(
                            "/api/training-programs/{id}/exercises",
                            trainingProgramExerciseController::getExercises
                    );

                    config.routes.delete(
                            "/api/training-programs/{id}/exercises/{exerciseId}",
                            trainingProgramExerciseController::deleteExercise
                    );

                    config.routes.put(
                            "/api/training-programs/{id}/exercises/{exerciseId}/planned-weight",
                            trainingProgramExerciseController::acceptRecommendedWeight
                    );

                    // Training sessions
                    config.routes.post(
                            "/api/training-sessions",
                            trainingSessionController::create
                    );

                    config.routes.get(
                            "/api/training-sessions",
                            trainingSessionController::getAll
                    );

                    config.routes.get(
                            "/api/training-sessions/range",
                            trainingSessionController::getByDateRange
                    );

                    config.routes.post(
                            "/api/training-session-series/{id}/stop",
                            trainingSessionController::stopSeries
                    );

                    config.routes.get(
                            "/api/training-sessions/{id}",
                            trainingSessionController::getById
                    );

                    config.routes.put(
                            "/api/training-sessions/{id}",
                            trainingSessionController::update
                    );

                    config.routes.delete(
                            "/api/training-sessions/{id}",
                            trainingSessionController::delete
                    );

                    // Training calendars
                    config.routes.post(
                            "/api/calendars",
                            trainingCalendarController::create
                    );

                    config.routes.get(
                            "/api/calendars",
                            trainingCalendarController::getAll
                    );

                    config.routes.get(
                            "/api/calendars/{id}",
                            trainingCalendarController::getById
                    );

                    config.routes.put(
                            "/api/calendars/{id}",
                            trainingCalendarController::update
                    );

                    config.routes.delete(
                            "/api/calendars/{id}",
                            trainingCalendarController::delete
                    );

                    // Exercises
                    config.routes.post(
                            "/api/exercises",
                            exerciseController::create
                    );

                    config.routes.get(
                            "/api/exercises",
                            exerciseController::getAll
                    );

                    config.routes.get(
                            "/api/exercises/{id}",
                            exerciseController::getById
                    );

                    config.routes.put(
                            "/api/exercises/{id}",
                            exerciseController::update
                    );

                    config.routes.delete(
                            "/api/exercises/{id}",
                            exerciseController::delete
                    );

                    // Exercise BodyPart
                    config.routes.post(
                            "/api/exercises/{id}/body-parts/{bodyPartId}",
                            exerciseBodyPartController::addBodyPart
                    );

                    config.routes.delete(
                            "/api/exercises/{id}/body-parts/{bodyPartId}",
                            exerciseBodyPartController::removeBodyPart
                    );

                    // Exercise logs
                    config.routes.post(
                            "/api/training-sessions/{id}/logs",
                            exerciseLogController::create
                    );

                    config.routes.get(
                            "/api/exercise-logs/{id}",
                            exerciseLogController::getById
                    );

                    config.routes.get(
                            "/api/training-sessions/{id}/logs",
                            exerciseLogController::getByTrainingSession
                    );

                    // RIR recommendation
                    config.routes.get(
                            "/api/exercise-logs/{id}/rir-recommendation",
                            rirRecommendationController::getRecommendation
                    );

                    // Set logs
                    config.routes.post(
                            "/api/exercise-logs/{id}/sets",
                            setLogController::create
                    );

                    config.routes.get(
                            "/api/set-logs/{id}",
                            setLogController::getById
                    );

                    config.routes.get(
                            "/api/exercise-logs/{id}/sets",
                            setLogController::getByExerciseLog
                    );

                    config.routes.put(
                            "/api/set-logs/{id}",
                            setLogController::update
                    );

                    config.routes.delete(
                            "/api/set-logs/{id}",
                            setLogController::delete
                    );

                    // Notes
                    config.routes.post(
                            "/api/notes",
                            noteController::create
                    );

                    config.routes.get(
                            "/api/notes",
                            noteController::getAll
                    );

                    config.routes.get(
                            "/api/notes/{id}",
                            noteController::getById
                    );

                    config.routes.put(
                            "/api/notes/{id}",
                            noteController::update
                    );

                    config.routes.delete(
                            "/api/notes/{id}",
                            noteController::delete
                    );

                    // Body Parts
                    config.routes.post(
                            "/api/body-parts",
                            bodyPartController::create
                    );

                    config.routes.get(
                            "/api/body-parts",
                            bodyPartController::getAll
                    );

                    config.routes.get(
                            "/api/body-parts/{id}",
                            bodyPartController::getById
                    );

                    config.routes.put(
                            "/api/body-parts/{id}",
                            bodyPartController::update
                    );

                    config.routes.delete(
                            "/api/body-parts/{id}",
                            bodyPartController::delete
                    );

                });

        return app;
    }
}
