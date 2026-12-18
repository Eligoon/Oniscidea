package app.controllers;

import app.dtos.RirRecommendationDTO;
import app.services.RirRecommendationService;
import io.javalin.http.Context;

public class RirRecommendationController {

    private final RirRecommendationService rirRecommendationService;

    public RirRecommendationController(
            RirRecommendationService rirRecommendationService
    ) {
        this.rirRecommendationService = rirRecommendationService;
    }

    public void getRecommendation(Context ctx) {

        Integer authenticatedUserId =
                ctx.attribute("authenticatedUserId");

        Integer exerciseLogId =
                Integer.parseInt(ctx.pathParam("id"));

        RirRecommendationDTO recommendation =
                rirRecommendationService.getRecommendation(
                        exerciseLogId,
                        authenticatedUserId
                );

        ctx.json(recommendation);
    }
}
