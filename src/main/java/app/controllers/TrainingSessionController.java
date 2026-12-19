package app.controllers;

import app.dtos.TrainingSessionDTO;
import app.exceptions.ValidationException;
import app.services.TrainingSessionService;
import io.javalin.http.Context;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

public class TrainingSessionController {

    private final TrainingSessionService trainingSessionService;

    public TrainingSessionController(
            TrainingSessionService trainingSessionService
    ) {
        this.trainingSessionService = trainingSessionService;
    }

    public void create(Context ctx) {

        Integer authenticatedUserId =
                ctx.attribute("authenticatedUserId");

        TrainingSessionDTO request =
                ctx.bodyAsClass(TrainingSessionDTO.class);

        TrainingSessionDTO session =
                trainingSessionService.createTrainingSession(
                        request.getDate(),
                        request.getStartTime(),
                        request.getEndTime(),
                        request.getCalendarId(),
                        request.getTrainingProgramId(),
                        request.getNotes(),
                        request.isRepeatWeekly(),
                        request.getRecurrenceEndDate(),
                        authenticatedUserId
                );

        ctx.status(201).json(session);
    }

    public void getAll(Context ctx) {

        Integer authenticatedUserId =
                ctx.attribute("authenticatedUserId");

        List<TrainingSessionDTO> sessions =
                trainingSessionService.getAllTrainingSessions(
                        authenticatedUserId
                );

        ctx.json(sessions);
    }

    public void getByDateRange(Context ctx) {

        Integer authenticatedUserId =
                ctx.attribute("authenticatedUserId");

        LocalDate from = parseDate(ctx.queryParam("from"));
        LocalDate to = parseDate(ctx.queryParam("to"));

        List<TrainingSessionDTO> sessions =
                trainingSessionService.getTrainingSessionsForRange(
                        from,
                        to,
                        authenticatedUserId
                );

        ctx.json(sessions);
    }

    public void stopSeries(Context ctx) {

        Integer authenticatedUserId =
                ctx.attribute("authenticatedUserId");

        Integer seriesId =
                Integer.parseInt(ctx.pathParam("id"));

        String removeFutureParam =
                ctx.queryParam("removeFutureUncompleted");

        boolean removeFutureUncompleted = false;

        if (removeFutureParam != null) {
            if (!removeFutureParam.equalsIgnoreCase("true")
                    && !removeFutureParam.equalsIgnoreCase("false")) {
                throw new ValidationException(
                        "removeFutureUncompleted must be true or false"
                );
            }

            removeFutureUncompleted =
                    Boolean.parseBoolean(removeFutureParam);
        }

        trainingSessionService.stopTrainingSessionSeries(
                seriesId,
                removeFutureUncompleted,
                authenticatedUserId
        );

        ctx.status(204);
    }

    public void getById(Context ctx) {

        Integer authenticatedUserId =
                ctx.attribute("authenticatedUserId");

        Integer id =
                Integer.parseInt(ctx.pathParam("id"));

        TrainingSessionDTO session =
                trainingSessionService.getTrainingSession(
                        id,
                        authenticatedUserId
                );

        ctx.json(session);
    }

    public void update(Context ctx) {

        Integer authenticatedUserId =
                ctx.attribute("authenticatedUserId");

        Integer id =
                Integer.parseInt(ctx.pathParam("id"));

        TrainingSessionDTO request =
                ctx.bodyAsClass(TrainingSessionDTO.class);

        TrainingSessionDTO session =
                trainingSessionService.updateTrainingSession(
                        id,
                        request.getDate(),
                        request.getStartTime(),
                        request.getEndTime(),
                        request.getCalendarId(),
                        request.getTrainingProgramId(),
                        request.isCompleted(),
                        request.getNotes(),
                        request.getEditScope(),
                        authenticatedUserId
                );

        ctx.json(session);
    }

    public void delete(Context ctx) {

        Integer authenticatedUserId =
                ctx.attribute("authenticatedUserId");

        Integer id =
                Integer.parseInt(ctx.pathParam("id"));

        trainingSessionService.deleteTrainingSession(
                id,
                authenticatedUserId
        );

        ctx.status(204);
    }

    private LocalDate parseDate(String value) {
        if (value == null || value.isBlank()) {
            throw new ValidationException(
                    "Both from and to dates are required"
            );
        }

        try {
            return LocalDate.parse(value);
        } catch (DateTimeParseException e) {
            throw new ValidationException(
                    "Dates must use the format yyyy-MM-dd"
            );
        }
    }
}
