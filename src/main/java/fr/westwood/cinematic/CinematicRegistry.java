package fr.westwood.cinematic;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import fr.westwood.CinematicPlugin;
import fr.westwood.utils.JsonUtils;

import java.io.File;
import java.util.Optional;

public final class CinematicRegistry {

    private CinematicRegistry() {}

    /** Renvoie le tableau "cinematics" ou empty si invalide */
    private static Optional<JsonArray> cinematicsArray() {
        JsonElement el = JsonUtils.readJson("cinematics.json", "cinematics");
        if (el == null || !el.isJsonArray()) return Optional.empty();
        return Optional.of(el.getAsJsonArray());
    }

    /** Récupère une entry (JsonObject) par index dans cinematics.json */
    public static Optional<JsonObject> findEntryByIndex(int index) {
        Optional<JsonArray> opt = cinematicsArray();
        if (opt.isEmpty()) return Optional.empty();

        JsonArray arr = opt.get();
        if (index < 0 || index >= arr.size()) return Optional.empty();

        JsonObject obj = arr.get(index).getAsJsonObject();
        return obj == null ? Optional.empty() : Optional.of(obj);
    }

    /** Récupère une entry (JsonObject) par "name" (case-insensitive) */
    public static Optional<JsonObject> findEntryByName(String name) {
        if (name == null || name.isBlank()) return Optional.empty();

        Optional<JsonArray> opt = cinematicsArray();
        if (opt.isEmpty()) return Optional.empty();

        JsonArray arr = opt.get();
        for (int i = 0; i < arr.size(); i++) {
            JsonObject obj = arr.get(i).getAsJsonObject();
            if (obj == null || !obj.has("name")) continue;

            String n = obj.get("name").getAsString();
            if (n != null && n.equalsIgnoreCase(name)) return Optional.of(obj);
        }
        return Optional.empty();
    }

    /** Charge une cinématique à partir d'une entry (qui doit contenir "path") */
    public static Optional<Cinematic> loadFromEntry(JsonObject entry) {
        if (entry == null || !entry.has("path")) return Optional.empty();

        String path = entry.get("path").getAsString();
        if (path == null || path.isBlank()) return Optional.empty();

        File file = new File(CinematicPlugin.instance.getDataFolder(), path);
        if (!file.exists()) return Optional.empty();

        Cinematic cine = Cinematic.loadFromFile(file);
        if (cine == null || !cine.isValid()) return Optional.empty();

        return Optional.of(cine);
    }

    /** Charge une cinématique via son name */
    public static Optional<Cinematic> loadByName(String name) {
        return findEntryByName(name).flatMap(CinematicRegistry::loadFromEntry);
    }

    /** Charge une cinématique via son index (pour le bouton play) */
    public static Optional<Cinematic> loadByIndex(int index) {
        return findEntryByIndex(index).flatMap(CinematicRegistry::loadFromEntry);
    }

    /** Optionnel: obtenir le name d'une cinématique par index (utile pour messages) */
    public static Optional<String> nameByIndex(int index) {
        return findEntryByIndex(index)
                .filter(o -> o.has("name"))
                .map(o -> o.get("name").getAsString());
    }
}
