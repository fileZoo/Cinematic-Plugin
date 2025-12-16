package fr.westwood.utils;

import com.google.gson.*;

import java.io.File;
import java.io.FileReader;

public class JsonUtils {

    private static final Gson GSON = new Gson();

    public static JsonElement readJson(String filePath, String jsonPath) {
        try {
            JsonObject root = GSON.fromJson(new FileReader(new File("./plugins/CinematicPlugin/" + filePath)), JsonObject.class);
            return resolvePath(root, jsonPath);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    private static JsonElement resolvePath(JsonElement current, String path) {
        String[] parts = path.split("\\.");

        for (String part : parts) {

            // Ex: cinematics[0]
            if (part.contains("[")) {
                String key = part.substring(0, part.indexOf("["));
                int index = Integer.parseInt(
                        part.substring(part.indexOf("[") + 1, part.indexOf("]"))
                );

                current = current.getAsJsonObject().get(key).getAsJsonArray().get(index);
            } else {
                current = current.getAsJsonObject().get(part);
            }

            if (current == null) return null;
        }

        return current;
    }
}
