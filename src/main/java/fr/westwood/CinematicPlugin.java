package fr.westwood;

import java.io.File;
import java.io.FileWriter;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import org.bukkit.NamespacedKey;
import org.bukkit.plugin.java.JavaPlugin;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import fr.westwood.managers.PluginManager;
import fr.westwood.utils.PlayerSnapshot;
import fr.westwood.commands.CinematicCommand;
import fr.westwood.listeners.PlayerListener;

public class CinematicPlugin extends JavaPlugin {

    public static Map<UUID, PlayerSnapshot> cinematicModePlayers = new HashMap<>();
    public static Map<UUID, Integer> selectedCinematic = new HashMap<>();

    public static NamespacedKey CINEMATIC_ITEM_KEY;

    @Override
    public void onEnable() {
        // Initialize managers
        PluginManager.getInstance().initialize();
        CINEMATIC_ITEM_KEY = new NamespacedKey(this, "cinematic_item");

        // Register listeners
        getServer().getPluginManager().registerEvents(new PlayerListener(), this);
        getCommand("cinematic").setExecutor(new CinematicCommand());

        getLogger().info("CinematicPlugin has been enabled!");
        ensureCinematicsFile();
    }

    @Override
    public void onDisable() {
        getLogger().info("CinematicPlugin has been disabled!");
    }

    private void ensureCinematicsFile() {
        try {
            // Dossier plugin: plugins/CinematicPlugin/
            if (!getDataFolder().exists()) {
                getDataFolder().mkdirs();
            }

            File file = new File(getDataFolder(), "cinematics.json");
            if (file.exists())
                return;

            // Crée le JSON template
            JsonObject root = new JsonObject();
            JsonArray cinematics = new JsonArray();

            JsonObject intro = new JsonObject();
            intro.addProperty("name", "Intro Cinematic");
            intro.addProperty("category", "Introduction");
            intro.addProperty("description", "A cinematic introduction to the server.");
            intro.addProperty("path", "intro_cinematic.json");
            intro.add("player_list", new JsonArray());
            cinematics.add(intro);

            root.add("cinematics", cinematics);

            Gson gson = new GsonBuilder().setPrettyPrinting().create();

            try (FileWriter writer = new FileWriter(file, StandardCharsets.UTF_8)) {
                gson.toJson(root, writer);
            }

            getLogger().info("Created default cinematics.json in " + file.getPath());

        } catch (Exception e) {
            getLogger().severe("Failed to create cinematics.json: " + e.getMessage());
            e.printStackTrace();
        }

    }
}