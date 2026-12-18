package app.services;

import app.daos.ExerciseLogDAO;
import app.daos.ProfileDAO;
import app.daos.TrainingCalendarDAO;
import app.daos.TrainingProgramExerciseDAO;
import app.dtos.RirRecommendationDTO;
import app.entities.ExerciseLog;
import app.entities.Profile;
import app.entities.SetLog;
import app.entities.TrainingCalendar;
import app.entities.TrainingProgramExercise;
import app.entities.TrainingSession;
import app.exceptions.ApiException;
import app.exceptions.ValidationException;

import java.util.List;

public class RirRecommendationService {

    private final ExerciseLogDAO exerciseLogDAO;
    private final TrainingProgramExerciseDAO trainingProgramExerciseDAO;
    private final TrainingCalendarDAO trainingCalendarDAO;
    private final ProfileDAO profileDAO;

    public RirRecommendationService(
            ExerciseLogDAO exerciseLogDAO,
            TrainingProgramExerciseDAO trainingProgramExerciseDAO,
            TrainingCalendarDAO trainingCalendarDAO,
            ProfileDAO profileDAO
    ) {
        this.exerciseLogDAO = exerciseLogDAO;
        this.trainingProgramExerciseDAO = trainingProgramExerciseDAO;
        this.trainingCalendarDAO = trainingCalendarDAO;
        this.profileDAO = profileDAO;
    }

    public RirRecommendationDTO getRecommendation(
            Integer exerciseLogId,
            Integer authenticatedUserId
    ) {
        if (authenticatedUserId == null) {
            throw new ApiException(
                    401,
                    "Authentication is required"
            );
        }

        if (exerciseLogId == null) {
            throw new ValidationException(
                    "Exercise log id is required"
            );
        }

        ExerciseLog exerciseLog =
                exerciseLogDAO.getByIdWithSets(exerciseLogId);

        TrainingSession session =
                exerciseLog.getTrainingSession();

        ensureSessionOwnership(session, authenticatedUserId);

        Integer programId =
                session.getTrainingProgram().getId();

        Integer exerciseId =
                exerciseLog.getExercise().getId();

        TrainingProgramExercise programExercise =
                trainingProgramExerciseDAO.getByProgramAndExercise(
                        programId,
                        exerciseId
                );

        Integer targetRir = programExercise.getTargetRir();

        List<SetLog> completedSets =
                exerciseLog.getSets()
                        .stream()
                        .filter(SetLog::isCompleted)
                        .toList();

        List<Integer> rirValues =
                completedSets.stream()
                        .map(SetLog::getRir)
                        .filter(rir -> rir != null)
                        .toList();

        List<Double> weightValues =
                completedSets.stream()
                        .map(SetLog::getWeight)
                        .filter(weight -> weight != null)
                        .toList();

        Double averageActualRir =
                rirValues.isEmpty()
                        ? null
                        : rirValues.stream()
                        .mapToInt(Integer::intValue)
                        .average()
                        .orElseThrow();

        Double averageWeight =
                weightValues.isEmpty()
                        ? null
                        : weightValues.stream()
                        .mapToDouble(Double::doubleValue)
                        .average()
                        .orElseThrow();

        Double recommendedWeight = null;
        Double weightAdjustment = null;
        String recommendation;

        if (targetRir == null) {
            recommendation =
                    "No target RIR configured for this exercise.";

        } else if (averageActualRir == null) {
            recommendation =
                    "No completed sets with RIR data.";

        } else if (averageWeight == null) {
            recommendation =
                    "No completed sets with weight data.";

        } else {
            if (averageActualRir >= targetRir + 2) {
                recommendedWeight = averageWeight + 2.5;
                recommendation = "Increase weight by 2.5 kg.";

            } else if (averageActualRir <= targetRir - 2) {
                recommendedWeight =
                        Math.max(1.0, averageWeight - 5.0);

                recommendation =
                        "Decrease weight by 5 kg, subject to the 1 kg minimum.";

            } else {
                recommendedWeight = averageWeight;
                recommendation = "Keep the same weight.";
            }

            weightAdjustment =
                    recommendedWeight - averageWeight;
        }

        return RirRecommendationDTO.builder()
                .exerciseLogId(exerciseLog.getId())
                .exerciseId(exerciseId)
                .exerciseName(exerciseLog.getExercise().getName())
                .targetRir(targetRir)
                .averageActualRir(averageActualRir)
                .averageWeight(averageWeight)
                .recommendedWeight(recommendedWeight)
                .weightAdjustment(weightAdjustment)
                .recommendation(recommendation)
                .build();
    }

    private void ensureSessionOwnership(
            TrainingSession session,
            Integer authenticatedUserId
    ) {
        TrainingCalendar calendar =
                trainingCalendarDAO.getById(
                        session.getCalendar().getId()
                );

        Profile profile =
                profileDAO.getById(
                        calendar.getProfile().getId()
                );

        if (!profile.getUser().getId()
                .equals(authenticatedUserId)) {
            throw new ApiException(
                    403,
                    "You do not have access to this exercise log"
            );
        }
    }
}
