package app.config;

import app.daos.BodyPartDAO;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

public class BodyPartSeeder {

    private BodyPartSeeder() {
    }

    public static void seed(BodyPartDAO bodyPartDAO) {

        Map<String, String> predefined = new LinkedHashMap<>();

        predefined.put("Ankles", "#B455E0");
        predefined.put("Calves", "#7020A0");
        predefined.put("Thigh", "#00A6FF");
        predefined.put("Back-Thigh", "#0033CC");
        predefined.put("Hamstrings", "#7B2CFF");
        predefined.put("Glutes", "#4169E1");
        predefined.put("Lower-back", "#00A84F");
        predefined.put("Upper-Back", "#D6A500");
        predefined.put("Core", "#006B35");
        predefined.put("Abs", "#65E68A");
        predefined.put("Chest", "#FFF000");
        predefined.put("Neck", "#A00000");
        predefined.put("Shoulders", "#FF3030");
        predefined.put("Upper-Arm", "#FF8C00");
        predefined.put("Forearm", "#D95700");
        predefined.put("Hands", "#FFC078");
        predefined.put("Cardio", "#FF69B4");
        predefined.put("Balance", "#929AA3");
        predefined.put("Strength", "#C49A6C");
        predefined.put("Endurance", "#795548");
        predefined.put("Stretch", "#00A896");
        predefined.put("Pull", "#263746");
        predefined.put("Push", "#FFFFFF");
        predefined.put("Leg", "#001B5E");

        // Old predefined categories that are no longer used.
        Set<String> obsolete = Set.of(
                "Head",
                "Biceps",
                "Triceps",
                "Back",
                "Obliques",
                "Forearms",
                "Quadriceps",
                "Full Body"
        );

        bodyPartDAO.synchronizePredefined(
                predefined,
                obsolete
        );
    }
}
