package app.dtos;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RirRecommendationDTO {

    private Integer exerciseLogId;
    private Integer exerciseId;
    private String exerciseName;

    private Integer targetRir;
    private Double averageActualRir;
    private Double averageWeight;

    private Double recommendedWeight;
    private Double weightAdjustment;

    private String recommendation;
}