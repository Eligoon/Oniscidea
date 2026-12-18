package app.services;

import app.daos.ExerciseDAO;
import app.daos.ProfileDAO;
import app.daos.TrainingProgramDAO;
import app.daos.TrainingProgramExerciseDAO;
import app.dtos.TrainingProgramExerciseDTO;
import app.dtos.TrainingProgramExerciseDetailsDTO;
import app.dtos.BodyPartDTO;
import app.entities.Exercise;
import app.entities.Profile;
import app.entities.TrainingProgram;
import app.entities.TrainingProgramExercise;
import app.exceptions.ResourceNotFoundException;
import app.exceptions.ValidationException;
import io.javalin.http.ForbiddenResponse;

import java.util.List;

public class TrainingProgramExerciseService {

    private final TrainingProgramExerciseDAO trainingProgramExerciseDAO;
    private final TrainingProgramDAO trainingProgramDAO;
    private final ExerciseDAO exerciseDAO;
    private final ProfileDAO profileDAO;

    public TrainingProgramExerciseService(
            TrainingProgramExerciseDAO trainingProgramExerciseDAO,
            TrainingProgramDAO trainingProgramDAO,
            ExerciseDAO exerciseDAO,
            ProfileDAO profileDAO
    ) {
        this.trainingProgramExerciseDAO =
                trainingProgramExerciseDAO;

        this.trainingProgramDAO =
                trainingProgramDAO;

        this.exerciseDAO =
                exerciseDAO;

        this.profileDAO =
                profileDAO;
    }

    public TrainingProgramExerciseDTO addExercise(
            Integer trainingProgramId,
            Integer exerciseId,
            Integer exerciseOrder,
            Integer plannedSets,
            Integer plannedReps,
            Integer targetRir,
            Integer restSeconds,
            Double plannedWeight,
            Integer authenticatedUserId
    ) {
        if (trainingProgramId == null) {
            throw new ValidationException(
                    "Training program id is required"
            );
        }

        if (exerciseId == null) {
            throw new ValidationException(
                    "Exercise id is required"
            );
        }

        if (exerciseOrder == null || exerciseOrder < 1) {
            throw new ValidationException(
                    "Exercise order must be greater than 0"
            );
        }

        if (targetRir != null
                && (targetRir < 0 || targetRir > 4)) {
            throw new ValidationException(
                    "Target RIR must be between 0 and 4"
            );
        }

        if (plannedWeight != null && plannedWeight < 1.0) {
            throw new ValidationException(
                    "Planned weight must be at least 1 kg"
            );
        }

        TrainingProgram trainingProgram =
                trainingProgramDAO.getById(
                        trainingProgramId
                );

        verifyProgramOwnership(
                trainingProgram,
                authenticatedUserId
        );

        Exercise exercise =
                exerciseDAO.getById(exerciseId);

        TrainingProgramExercise trainingProgramExercise =
                new TrainingProgramExercise(
                        trainingProgram,
                        exercise,
                        exerciseOrder,
                        plannedSets,
                        plannedReps,
                        targetRir,
                        restSeconds
                );

        if (plannedWeight != null) {
            trainingProgramExercise.updatePlannedWeight(
                    plannedWeight
            );
        }

        TrainingProgramExercise created =
                trainingProgramExerciseDAO.create(
                        trainingProgramExercise
                );

        return toDTO(created);
    }

    public void deleteExercise(
            Integer trainingProgramId,
            Integer exerciseId,
            Integer authenticatedUserId
    ) {
        if (trainingProgramId == null) {
            throw new ValidationException(
                    "Training program id is required"
            );
        }

        if (exerciseId == null) {
            throw new ValidationException(
                    "Exercise id is required"
            );
        }

        TrainingProgram trainingProgram =
                trainingProgramDAO.getById(
                        trainingProgramId
                );

        verifyProgramOwnership(
                trainingProgram,
                authenticatedUserId
        );

        exerciseDAO.getById(exerciseId);

        for (TrainingProgramExercise entity :
                trainingProgramExerciseDAO.getAll()) {

            if (entity.getTrainingProgram().getId()
                    .equals(trainingProgramId)
                    && entity.getExercise().getId()
                    .equals(exerciseId)) {

                trainingProgramExerciseDAO.delete(
                        entity.getId()
                );

                return;
            }
        }

        throw new ResourceNotFoundException(
                "Exercise is not part of this training program"
        );
    }

    public List<TrainingProgramExerciseDetailsDTO> getExercisesForProgram(
            Integer trainingProgramId,
            Integer authenticatedUserId
    ) {
        if (trainingProgramId == null) {
            throw new ValidationException(
                    "Training program id is required"
            );
        }

        if (authenticatedUserId == null) {
            throw new ForbiddenResponse(
                    "You do not have access to this training program"
            );
        }

        TrainingProgram trainingProgram =
                trainingProgramDAO.getById(trainingProgramId);

        verifyProgramOwnership(
                trainingProgram,
                authenticatedUserId
        );

        return trainingProgramExerciseDAO
                .getByTrainingProgramId(trainingProgramId)
                .stream()
                .map(entity -> new TrainingProgramExerciseDetailsDTO(
                        entity.getId(),
                        entity.getTrainingProgram().getId(),
                        entity.getExercise().getId(),
                        entity.getExercise().getName(),
                        entity.getExercise().getDescription(),
                        entity.getOrderIndex(),
                        entity.getPlannedSets(),
                        entity.getPlannedReps(),
                        entity.getTargetRir(),
                        entity.getRestSeconds(),
                        entity.getExercise().getBodyParts()
                                .stream()
                                .map(bodyPart -> new BodyPartDTO(
                                        bodyPart.getId(),
                                        bodyPart.getName(),
                                        bodyPart.getColor()
                                ))
                                .toList(),
                        entity.getPlannedWeight()
                ))
                .toList();
    }

    private void verifyProgramOwnership(
            TrainingProgram trainingProgram,
            Integer authenticatedUserId
    ) {
        if (authenticatedUserId == null) {
            throw new ForbiddenResponse(
                    "You do not have access to this training program"
            );
        }

        Integer profileId =
                trainingProgram.getProfile().getId();

        Profile profile =
                profileDAO.getById(profileId);

        if (profile.getUser() == null
                || !authenticatedUserId.equals(
                profile.getUser().getId()
        )) {
            throw new ForbiddenResponse(
                    "You do not have access to this training program"
            );
        }
    }

    public TrainingProgramExerciseDTO acceptRecommendedWeight(
            Integer trainingProgramId,
            Integer exerciseId,
            Double recommendedWeight,
            Integer authenticatedUserId
    ) {
        if (trainingProgramId == null || exerciseId == null) {
            throw new ValidationException(
                    "Training program id and exercise id are required"
            );
        }

        if (recommendedWeight == null || recommendedWeight < 1.0) {
            throw new ValidationException(
                    "Recommended weight must be at least 1 kg"
            );
        }

        TrainingProgram trainingProgram =
                trainingProgramDAO.getById(trainingProgramId);

        verifyProgramOwnership(
                trainingProgram,
                authenticatedUserId
        );

        TrainingProgramExercise trainingProgramExercise =
                trainingProgramExerciseDAO.getByProgramAndExercise(
                        trainingProgramId,
                        exerciseId
                );

        trainingProgramExercise.updatePlannedWeight(
                recommendedWeight
        );

        TrainingProgramExercise updated =
                trainingProgramExerciseDAO.update(
                        trainingProgramExercise
                );

        return toDTO(updated);
    }

    private TrainingProgramExerciseDTO toDTO(
            TrainingProgramExercise entity
    ) {
        return new TrainingProgramExerciseDTO(
                entity.getId(),
                entity.getTrainingProgram().getId(),
                entity.getExercise().getId(),
                entity.getOrderIndex(),
                entity.getPlannedSets(),
                entity.getPlannedReps(),
                entity.getTargetRir(),
                entity.getRestSeconds(),
                entity.getPlannedWeight()
        );
    }
}
