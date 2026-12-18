package app.dtos;

import lombok.*;

import java.util.List;

@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TrainingProgramExerciseDetailsDTO {

    private Integer id;
    private Integer trainingProgramId;
    private Integer exerciseId;
    private String exerciseName;
    private String exerciseDescription;
    private Integer exerciseOrder;
    private Integer plannedSets;
    private Integer plannedReps;
    private Integer targetRir;
    private Integer restSeconds;
    private List<BodyPartDTO> bodyParts;
    private Double plannedWeight;
}
