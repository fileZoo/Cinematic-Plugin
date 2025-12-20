package fr.westwood.utils;

import com.google.gson.*;
import fr.westwood.CinematicPlugin;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.nio.charset.StandardCharsets;
import java.util.UUID;

public final class CinematicsFile {

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private CinematicsFile() {
    }

    public static File file() {
        return new File(CinematicPlugin.instance.getDataFolder(), "cinematics.json");
    }

    public static JsonObject loadRoot() {
        try (FileReader reader = new FileReader(file(), StandardCharsets.UTF_8)) {
            JsonObject root = GSON.fromJson(reader, JsonObject.class);
            return root == null ? new JsonObject() : root;
        } catch (Exception e) {
            e.printStackTrace();
            return new JsonObject();
        }
    }

    public static void saveRoot(JsonObject root) {
        try (FileWriter writer = new FileWriter(file(), StandardCharsets.UTF_8)) {
            GSON.toJson(root, writer);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static boolean isInPlayerList(JsonObject entry, UUID uuid) {
        if (entry == null || uuid == null)
            return false;
        if (!entry.has("player_list") || !entry.get("player_list").isJsonArray())
            return false;

        String id = uuid.toString();
        for (JsonElement e : entry.getAsJsonArray("player_list")) {
            if (e != null && e.isJsonPrimitive() && id.equalsIgnoreCase(e.getAsString()))
                return true;
        }
        return false;
    }

    public static boolean addToPlayerListByIndex(int index, UUID uuid) {
        if (uuid == null)
            return false;

        JsonObject root = loadRoot();
        if (!root.has("cinematics") || !root.get("cinematics").isJsonArray())
            return false;

        JsonArray arr = root.getAsJsonArray("cinematics");
        if (index < 0 || index >= arr.size())
            return false;

        JsonObject obj = arr.get(index).getAsJsonObject();
        if (obj == null)
            return false;

        JsonArray list;
        if (obj.has("player_list") && obj.get("player_list").isJsonArray()) {
            list = obj.getAsJsonArray("player_list");
        } else {
            list = new JsonArray();
            obj.add("player_list", list);
        }

        String id = uuid.toString();
        for (JsonElement e : list) {
            if (e != null && e.isJsonPrimitive() && id.equalsIgnoreCase(e.getAsString())) {
                return false; // déjà dedans
            }
        }

        list.add(id);
        saveRoot(root);
        return true;
    }

    public static String getString(JsonObject obj, String key) {
        if (obj == null || key == null)
            return null;
        if (!obj.has(key))
            return null;
        JsonElement el = obj.get(key);
        if (el == null || !el.isJsonPrimitive())
            return null;
        return el.getAsString();
    }

    public static JsonObject entryByIndex(int index) {
        JsonObject root = loadRoot();
        if (!root.has("cinematics") || !root.get("cinematics").isJsonArray())
            return null;

        JsonArray arr = root.getAsJsonArray("cinematics");
        if (index < 0 || index >= arr.size())
            return null;

        JsonElement el = arr.get(index);
        return el != null && el.isJsonObject() ? el.getAsJsonObject() : null;
    }

}
