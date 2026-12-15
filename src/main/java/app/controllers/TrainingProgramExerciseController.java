
package app.controllers;

import app.dtos.TrainingProgramExerciseDTO;
import app.services.TrainingProgramExerciseService;
import io.javalin.http.Context;
import java.util.List;
import app.dtos.TrainingProgramExerciseDetailsDTO;

public class TrainingProgramExerciseController {

    private final TrainingProgramExerciseService
            trainingProgramExerciseService;

    public TrainingProgramExerciseController(
            TrainingProgramExerciseService trainingProgramExerciseService
    ) {
        this.trainingProgramExerciseService =
                trainingProgramExerciseService;
    }

    public void getExercises(Context ctx) {
        Integer trainingProgramId =
                Integer.parseInt(ctx.pathParam("id"));

        Integer authenticatedUserId =
                ctx.attribute("authenticatedUserId");

        List<TrainingProgramExerciseDetailsDTO> exercises =
                trainingProgramExerciseService.getExercisesForProgram(
                        trainingProgramId,
                        authenticatedUserId
                );

        ctx.json(exercises);
    }

    public void addExercise(Context ctx) {
        Integer trainingProgramId =
                Integer.parseInt(
                        ctx.pathParam("id")
                );

        Integer authenticatedUserId =
                ctx.attribute("authenticatedUserId");

        TrainingProgramExerciseDTO request =
                ctx.bodyAsClass(
                        TrainingProgramExerciseDTO.class
                );

        TrainingProgramExerciseDTO result =
                trainingProgramExerciseService.addExercise(
                        trainingProgramId,
                        request.getExerciseId(),
                        request.getExerciseOrder(),
                        request.getPlannedSets(),
                        request.getPlannedReps(),
                        request.getRestSeconds(),
                        authenticatedUserId
                );

        ctx.status(201).json(result);
    }

    public void deleteExercise(Context ctx) {
        Integer trainingProgramId =
                Integer.parseInt(
                        ctx.pathParam("id")
                );

        Integer exerciseId =
                Integer.parseInt(
                        ctx.pathParam("exerciseId")
                );

        Integer authenticatedUserId =
                ctx.attribute("authenticatedUserId");

        trainingProgramExerciseService.deleteExercise(
                trainingProgramId,
                exerciseId,
                authenticatedUserId
        );

        ctx.status(204);
    }
}
