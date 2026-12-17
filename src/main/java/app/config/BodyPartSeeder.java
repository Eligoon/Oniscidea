
package app.config;

import app.daos.BodyPartDAO;
import app.entities.BodyPart;

import java.util.Map;

public class BodyPartSeeder {

    private BodyPartSeeder() {
    }

    public static void seed(BodyPartDAO bodyPartDAO) {

        Map<String, String> predefined = Map.ofEntries(

                // PURPLE – Feet and ankles
                Map.entry("Ankles", "#B455E0"),
                Map.entry("Calves", "#7020A0"),

                // BLUE – Legs
                Map.entry("Thigh", "#00A6FF"),
                Map.entry("Back-Thigh", "#0033CC"),
                Map.entry("Hamstrings", "#7B2CFF"),
                Map.entry("Glutes", "#4169E1"),
                Map.entry("Leg", "#001B5E"),

                // GREEN – Lower torso
                Map.entry("Lower-back", "#00A84F"),
                Map.entry("Core", "#006B35"),
                Map.entry("Abs", "#65E68A"),

                // YELLOW – Upper torso
                Map.entry("Upper-Back", "#D6A500"),
                Map.entry("Chest", "#FFF000"),

                // ORANGE – Arms and hands
                Map.entry("Upper-Arm", "#FF8C00"),
                Map.entry("Forearm", "#D95700"),
                Map.entry("Hands", "#FFC078"),

                // RED – Head and shoulders
                Map.entry("Neck", "#A00000"),
                Map.entry("Shoulders", "#FF3030"),

                // TRAINING CATEGORIES
                Map.entry("Cardio", "#FF69B4"),
                Map.entry("Balance", "#929AA3"),
                Map.entry("Strength", "#C49A6C"),
                Map.entry("Endurance", "#795548"),
                Map.entry("Stretch", "#00A896"),
                Map.entry("Pull", "#263746"),
                Map.entry("Push", "#FFFFFF")
        );

        for (Map.Entry<String, String> entry : predefined.entrySet()) {

            boolean exists = bodyPartDAO.getAll().stream()
                    .anyMatch(bodyPart ->
                            bodyPart.getName().equalsIgnoreCase(entry.getKey())
                    );

            if (!exists) {
                bodyPartDAO.create(
                        new BodyPart(entry.getKey(), entry.getValue())
                );
            }
        }
    }
}
