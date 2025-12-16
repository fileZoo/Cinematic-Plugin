package fr.westwood.utils;

import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.bukkit.Bukkit;
import org.bukkit.inventory.meta.SkullMeta;
import org.bukkit.profile.PlayerProfile;
import org.bukkit.profile.PlayerTextures;

import net.md_5.bungee.api.ChatColor;

public class Utils {

    public static String colorize(String msg) {
        Matcher match = Pattern.compile("#[a-fA-F0-9]{6}").matcher(msg);
        while (match.find()) {
            String color = msg.substring(match.start(), match.end());
            msg = msg.replace(color, String.valueOf(ChatColor.of(color)));
            match = Pattern.compile("#[a-fA-F0-9]{6}").matcher(msg);
        }
        return ChatColor.translateAlternateColorCodes('&', msg);
    }

    public static void applyBase64Texture(SkullMeta meta, String base64Texture) {
        if (meta == null || base64Texture == null || base64Texture.isBlank())
            return;

        // 1) decode base64 -> JSON
        String json = new String(Base64.getDecoder().decode(base64Texture), StandardCharsets.UTF_8);

        // 2) extract the URL from the JSON
        // looks for: "url":"http://textures.minecraft.net/texture/XXXX"
        Pattern p = Pattern.compile("\"url\"\\s*:\\s*\"(https?://textures\\.minecraft\\.net/texture/[^\"]+)\"");
        Matcher m = p.matcher(json);
        if (!m.find())
            return;

        try {
            URL skinUrl = new URL(m.group(1));

            // 3) build a profile + set textures
            PlayerProfile profile = Bukkit.createPlayerProfile(UUID.randomUUID(), null);
            PlayerTextures textures = profile.getTextures();
            textures.setSkin(skinUrl);
            profile.setTextures(textures);

            // 4) apply to the skull meta
            // Selon version: setOwnerProfile existe (Spigot), setPlayerProfile (Paper)
            // On tente ownerProfile en priorité (API officielle)
            meta.setOwnerProfile(profile);

        } catch (Exception ignored) {
            // si URL invalide, etc.
        }
    }

}