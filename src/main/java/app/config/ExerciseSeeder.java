package app.config;

import app.daos.BodyPartDAO;
import app.daos.ExerciseDAO;
import app.entities.BodyPart;
import app.entities.Exercise;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class ExerciseSeeder {

    private ExerciseSeeder() {
    }

    private record ExerciseDefinition(
            String name,
            String description,
            List<String> bodyParts
    ) {
    }

    public static void seed(
            ExerciseDAO exerciseDAO,
            BodyPartDAO bodyPartDAO
    ) {

        Map<String, BodyPart> bodyParts = new HashMap<>();

        for (BodyPart bodyPart : bodyPartDAO.getAll()) {
            bodyParts.put(
                    bodyPart.getName().toLowerCase(Locale.ROOT),
                    bodyPart
            );
        }

        List<ExerciseDefinition> predefined = List.of(

                new ExerciseDefinition(
                        "Bench Press",
                        "Press a barbell upward from the chest while lying on a bench, then lower it under control.",
                        List.of("Chest", "Upper-Arm", "Shoulders", "Push", "Strength")
                ),
                new ExerciseDefinition(
                        "Incline Dumbbell Press",
                        "Press dumbbells upward from an inclined bench, then lower them slowly toward the upper chest.",
                        List.of("Chest", "Shoulders", "Upper-Arm", "Push", "Strength")
                ),
                new ExerciseDefinition(
                        "Push-Up",
                        "Lower the body toward the floor with a straight torso, then push back up.",
                        List.of("Chest", "Upper-Arm", "Shoulders", "Abs", "Core", "Push")
                ),
                new ExerciseDefinition(
                        "Cable Fly",
                        "Bring cable handles together in front of the chest with slightly bent elbows.",
                        List.of("Chest", "Shoulders", "Push")
                ),

                new ExerciseDefinition(
                        "Lat Pulldown",
                        "Pull a cable bar down toward the upper chest, then return it slowly overhead.",
                        List.of("Upper-Back", "Upper-Arm", "Forearm", "Pull", "Strength")
                ),
                new ExerciseDefinition(
                        "Seated Cable Row",
                        "Pull the cable handle toward the torso while keeping the back stable, then extend the arms.",
                        List.of("Upper-Back", "Upper-Arm", "Forearm", "Pull", "Strength")
                ),
                new ExerciseDefinition(
                        "Pull-Up",
                        "Pull the body upward until the chin reaches bar height, then lower with control.",
                        List.of("Upper-Back", "Upper-Arm", "Forearm", "Hands", "Pull", "Strength")
                ),
                new ExerciseDefinition(
                        "Dumbbell Row",
                        "Pull a dumbbell toward the hip while supporting the body and keeping the back stable.",
                        List.of("Upper-Back", "Lower-back", "Upper-Arm", "Forearm", "Pull")
                ),

                new ExerciseDefinition(
                        "Military Press",
                        "Press a barbell overhead from shoulder height while standing upright, then lower it under control.",
                        List.of("Shoulders", "Upper-Arm", "Core", "Push", "Strength")
                ),
                new ExerciseDefinition(
                        "Dumbbell Shoulder Press",
                        "Press dumbbells overhead from shoulder level, then lower them slowly.",
                        List.of("Shoulders", "Upper-Arm", "Push", "Strength")
                ),
                new ExerciseDefinition(
                        "Lateral Raise",
                        "Raise dumbbells out to the sides until approximately shoulder height, then lower them.",
                        List.of("Shoulders", "Upper-Arm", "Strength")
                ),
                new ExerciseDefinition(
                        "Reverse Fly",
                        "With the torso hinged forward, move the arms outward to work the rear shoulders and upper back.",
                        List.of("Shoulders", "Upper-Back", "Strength")
                ),

                new ExerciseDefinition(
                        "Biceps Curl",
                        "Bend the elbows to raise dumbbells toward the shoulders without swinging the torso.",
                        List.of("Upper-Arm", "Forearm", "Pull", "Strength")
                ),
                new ExerciseDefinition(
                        "Hammer Curl",
                        "Raise dumbbells with the palms facing inward while keeping the elbows close to the body.",
                        List.of("Upper-Arm", "Forearm", "Pull", "Strength")
                ),
                new ExerciseDefinition(
                        "Triceps Pushdown",
                        "Push a cable handle downward until the elbows extend, keeping the upper arms close to the torso.",
                        List.of("Upper-Arm", "Push", "Strength")
                ),
                new ExerciseDefinition(
                        "Overhead Triceps Extension",
                        "Extend the elbows to raise a weight overhead while keeping the upper arms relatively still.",
                        List.of("Upper-Arm", "Shoulders", "Push", "Strength")
                ),
                new ExerciseDefinition(
                        "Wrist Curl",
                        "Move the wrists to curl a light weight upward while the forearms remain supported.",
                        List.of("Forearm", "Hands", "Strength")
                ),
                new ExerciseDefinition(
                        "Reverse Wrist Curl",
                        "Raise the backs of the hands by extending the wrists while the forearms remain supported.",
                        List.of("Forearm", "Hands", "Strength")
                ),

                new ExerciseDefinition(
                        "Barbell Squat",
                        "Bend the hips and knees to lower the body, then stand up while keeping the torso controlled.",
                        List.of("Thigh", "Leg", "Glutes", "Back-Thigh", "Hamstrings", "Core", "Strength")
                ),
                new ExerciseDefinition(
                        "Goblet Squat",
                        "Hold a weight in front of the chest, squat down with control, then stand upright.",
                        List.of("Thigh", "Leg", "Glutes", "Core", "Strength")
                ),
                new ExerciseDefinition(
                        "Leg Press",
                        "Push the platform away by extending the knees and hips, then lower it under control.",
                        List.of("Thigh", "Leg", "Glutes", "Hamstrings", "Strength")
                ),
                new ExerciseDefinition(
                        "Romanian Deadlift",
                        "Push the hips backward while lowering a weight along the legs, then extend the hips to stand.",
                        List.of("Hamstrings", "Back-Thigh", "Glutes", "Lower-back", "Forearm", "Pull", "Strength")
                ),
                new ExerciseDefinition(
                        "Leg Extension",
                        "Straighten the knees against resistance while seated, then lower the weight slowly.",
                        List.of("Thigh", "Leg", "Strength")
                ),
                new ExerciseDefinition(
                        "Seated Leg Curl",
                        "Bend the knees against resistance while seated, then return to the starting position.",
                        List.of("Hamstrings", "Back-Thigh", "Leg", "Strength")
                ),
                new ExerciseDefinition(
                        "Lying Leg Curl",
                        "Bend the knees to bring the heels toward the body against resistance, then lower slowly.",
                        List.of("Hamstrings", "Back-Thigh", "Leg", "Strength")
                ),
                new ExerciseDefinition(
                        "Standing Calf Raise",
                        "Rise onto the balls of the feet, pause briefly, then lower the heels under control.",
                        List.of("Calves", "Ankles", "Leg", "Strength")
                ),
                new ExerciseDefinition(
                        "Hip Thrust",
                        "Drive through the feet to raise the hips while keeping the upper back supported, then lower slowly.",
                        List.of("Glutes", "Hamstrings", "Back-Thigh", "Leg", "Strength")
                ),
                new ExerciseDefinition(
                        "Glute Bridge",
                        "Lie on the back with bent knees and lift the hips by contracting the glutes.",
                        List.of("Glutes", "Hamstrings", "Abs", "Core", "Leg")
                ),

                new ExerciseDefinition(
                        "Plank",
                        "Hold a straight body position supported by the forearms and toes while bracing the torso.",
                        List.of("Abs", "Core", "Shoulders", "Forearm", "Endurance")
                ),
                new ExerciseDefinition(
                        "Crunch",
                        "Lift the shoulders slightly off the floor by contracting the abdominal muscles, then lower slowly.",
                        List.of("Abs", "Core", "Strength")
                ),
                new ExerciseDefinition(
                        "Hanging Knee Raise",
                        "While hanging from a bar, raise the knees toward the torso, then lower them with control.",
                        List.of("Abs", "Core", "Forearm", "Hands", "Strength")
                ),
                new ExerciseDefinition(
                        "Russian Twist",
                        "Sit with the torso slightly reclined and rotate the upper body from side to side.",
                        List.of("Abs", "Core", "Balance")
                ),
                new ExerciseDefinition(
                        "Dead Bug",
                        "Lie on the back and alternately extend opposite arms and legs while keeping the lower back stable.",
                        List.of("Abs", "Core", "Lower-back", "Balance")
                ),
                new ExerciseDefinition(
                        "Bicycle Crunch",
                        "Alternate bringing each elbow toward the opposite knee while rotating the torso.",
                        List.of("Abs", "Core", "Endurance")
                ),
                new ExerciseDefinition(
                        "Side Plank",
                        "Hold the body in a straight line while supported on one forearm and the side of one foot.",
                        List.of("Abs", "Core", "Shoulders", "Forearm", "Balance", "Endurance")
                ),

                new ExerciseDefinition(
                        "Conventional Deadlift",
                        "Lift a barbell from the floor by extending the hips and knees while keeping the weight close to the body.",
                        List.of("Glutes", "Hamstrings", "Back-Thigh", "Thigh", "Leg", "Lower-back", "Upper-Back", "Forearm", "Hands", "Pull", "Strength")
                ),
                new ExerciseDefinition(
                        "Kettlebell Swing",
                        "Drive the hips forward to swing a kettlebell to chest height, then guide it back between the legs.",
                        List.of("Glutes", "Hamstrings", "Back-Thigh", "Abs", "Core", "Shoulders", "Endurance")
                ),
                new ExerciseDefinition(
                        "Burpee",
                        "Move from standing into a floor-supported position, return to standing, and finish with a jump if appropriate.",
                        List.of("Cardio", "Chest", "Thigh", "Leg", "Abs", "Core", "Shoulders", "Push", "Endurance")
                ),
                new ExerciseDefinition(
                        "Farmer's Carry",
                        "Walk a controlled distance while carrying weights at the sides and keeping the torso upright.",
                        List.of("Forearm", "Hands", "Shoulders", "Abs", "Core", "Endurance", "Strength")
                ),
                new ExerciseDefinition(
                        "Mountain Climber",
                        "From a high plank position, alternate driving the knees toward the chest while keeping the torso stable.",
                        List.of("Cardio", "Abs", "Core", "Shoulders", "Thigh", "Leg", "Endurance")
                )
        );

        // Load existing shared exercises.
        Map<String, Exercise> existingExercises = new HashMap<>();

        for (Exercise exercise : exerciseDAO.getPredefinedExercises()) {
            existingExercises.put(
                    exercise.getName().toLowerCase(Locale.ROOT),
                    exercise
            );
        }

        for (ExerciseDefinition definition : predefined) {

            String normalizedName =
                    definition.name().toLowerCase(Locale.ROOT);

            Exercise exercise = existingExercises.get(normalizedName);

            boolean isNew = exercise == null;

            if (isNew) {
                exercise = new Exercise(
                        definition.name(),
                        definition.description()
                );

                exercise.setOwner(null);
            }

            // Replace the existing body-part associations.
            for (BodyPart oldBodyPart
                    : new ArrayList<>(exercise.getBodyParts())) {
                exercise.removeBodyPart(oldBodyPart);
            }

            // Add the new associations.
            for (String bodyPartName : definition.bodyParts()) {

                BodyPart bodyPart = bodyParts.get(
                        bodyPartName.toLowerCase(Locale.ROOT)
                );

                if (bodyPart == null) {
                    throw new IllegalStateException(
                            "Missing body part: " + bodyPartName
                    );
                }

                exercise.addBodyPart(bodyPart);
            }

            if (isNew) {
                exerciseDAO.create(exercise);
            } else {
                exerciseDAO.update(exercise);
            }
        }
    }
}
