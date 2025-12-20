package fr.westwood;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import fr.westwood.commands.CinematicCommand;
import fr.westwood.listeners.PlayerListener;
import fr.westwood.listeners.WorldGuardListener;

import org.bukkit.NamespacedKey;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.FileWriter;
import java.nio.charset.StandardCharsets;

public class CinematicPlugin extends JavaPlugin {

    public static CinematicPlugin instance;
    public static NamespacedKey CINEMATIC_ITEM_KEY;

    @Override
    public void onEnable() {
        instance = this;
        CINEMATIC_ITEM_KEY = new NamespacedKey(this, "cinematic_item");

        getServer().getPluginManager().registerEvents(new PlayerListener(), this);
        getServer().getPluginManager().registerEvents(new WorldGuardListener(), this);
        getCommand("cinematic").setExecutor(new CinematicCommand());

        ensureCinematicsFile();
        getLogger().info("CinematicPlugin enabled!");
    }

    @Override
    public void onDisable() {
        getLogger().info("CinematicPlugin disabled!");
    }

    private void ensureCinematicsFile() {
        try {
            if (!getDataFolder().exists()) getDataFolder().mkdirs();

            File file = new File(getDataFolder(), "cinematics.json");
            if (file.exists()) return;

            JsonObject root = new JsonObject();
            JsonArray cinematics = new JsonArray();

            JsonObject intro = new JsonObject();
            intro.addProperty("name", "Intro Cinematic");
            intro.addProperty("category", "Introduction");
            intro.addProperty("description", "A cinematic introduction to the server.");
            intro.addProperty("path", "cine/intro_cinematic.json");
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
