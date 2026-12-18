package app.controllers;

import app.dtos.SetLogDTO;
import app.services.SetLogService;
import io.javalin.http.Context;

import java.util.List;

public class SetLogController {

    private final SetLogService setLogService;

    public SetLogController(
            SetLogService setLogService
    ) {
        this.setLogService = setLogService;
    }

    public void create(Context ctx) {

        Integer authenticatedUserId =
                ctx.attribute("authenticatedUserId");

        Integer exerciseLogId =
                Integer.parseInt(
                        ctx.pathParam("id")
                );

        SetLogDTO request =
                ctx.bodyAsClass(
                        SetLogDTO.class
                );

        SetLogDTO setLog =
                setLogService.createSetLog(
                        exerciseLogId,
                        request.getSetNumber(),
                        request.getWeight(),
                        request.getReps(),
                        request.getRir(),
                        request.isCompleted(),
                        authenticatedUserId
                );

        ctx.status(201).json(setLog);
    }

    public void getById(Context ctx) {

        Integer authenticatedUserId =
                ctx.attribute("authenticatedUserId");

        Integer id =
                Integer.parseInt(
                        ctx.pathParam("id")
                );

        SetLogDTO setLog =
                setLogService.getSetLog(
                        id,
                        authenticatedUserId
                );

        ctx.json(setLog);
    }

    public void getByExerciseLog(Context ctx) {

        Integer authenticatedUserId =
                ctx.attribute("authenticatedUserId");

        Integer exerciseLogId =
                Integer.parseInt(ctx.pathParam("id"));

        List<SetLogDTO> setLogs =
                setLogService.getSetLogsForExercise(
                        exerciseLogId,
                        authenticatedUserId
                );

        ctx.json(setLogs);
    }

    public void update(Context ctx) {

        Integer authenticatedUserId =
                ctx.attribute("authenticatedUserId");

        Integer id =
                Integer.parseInt(
                        ctx.pathParam("id")
                );

        SetLogDTO request =
                ctx.bodyAsClass(
                        SetLogDTO.class
                );

        SetLogDTO updatedSetLog =
                setLogService.updateSetLog(
                        id,
                        request.getSetNumber(),
                        request.getWeight(),
                        request.getReps(),
                        request.getRir(),
                        request.isCompleted(),
                        authenticatedUserId
                );

        ctx.json(updatedSetLog);
    }

    public void delete(Context ctx) {

        Integer authenticatedUserId =
                ctx.attribute("authenticatedUserId");

        Integer id =
                Integer.parseInt(
                        ctx.pathParam("id")
                );

        setLogService.deleteSetLog(
                id,
                authenticatedUserId
        );

        ctx.status(204);
    }
}
