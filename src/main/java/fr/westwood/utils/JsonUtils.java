package fr.westwood.utils;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import fr.westwood.CinematicPlugin;

import java.io.File;
import java.io.FileReader;
import java.nio.charset.StandardCharsets;

public class JsonUtils {

    private static final Gson GSON = new Gson();

    public static JsonElement readJson(String filePath, String jsonPath) {
        try {
            File file = new File(CinematicPlugin.instance.getDataFolder(), filePath);
            JsonObject root = GSON.fromJson(new FileReader(file, StandardCharsets.UTF_8), JsonObject.class);
            return resolvePath(root, jsonPath);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    private static JsonElement resolvePath(JsonElement current, String path) {
        String[] parts = path.split("\\.");

        for (String part : parts) {
            if (current == null) return null;

            // Ex: cinematics[0]
            if (part.contains("[")) {
                String key = part.substring(0, part.indexOf("["));
                int index = Integer.parseInt(part.substring(part.indexOf("[") + 1, part.indexOf("]")));

                current = current.getAsJsonObject().get(key);
                if (current == null || !current.isJsonArray()) return null;

                current = current.getAsJsonArray().get(index);
            } else {
                current = current.getAsJsonObject().get(part);
            }
        }

        return current;
    }
}
