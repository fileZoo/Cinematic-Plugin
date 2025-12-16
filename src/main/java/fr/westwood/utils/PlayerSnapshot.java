package fr.westwood.utils;

import org.bukkit.Location;
import org.bukkit.attribute.Attribute;
import org.bukkit.GameMode;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public class PlayerSnapshot {
    public final Location location;
    public final ItemStack[] contents;
    public final ItemStack[] armor;
    public final float exp;
    public final int level;
    public final double health;
    public final int food;
    public final float saturation;
    public final GameMode gameMode;

    public PlayerSnapshot(Player p) {
        this.location = p.getLocation();
        this.contents = p.getInventory().getContents().clone();
        this.armor = p.getInventory().getArmorContents().clone();
        this.exp = p.getExp();
        this.level = p.getLevel();
        this.health = p.getHealth();
        this.food = p.getFoodLevel();
        this.saturation = p.getSaturation();
        this.gameMode = p.getGameMode();
    }

    public void restore(Player p) {
        // tp avant ou après selon ton besoin
        p.teleport(location);

        p.getInventory().setContents(contents);
        p.getInventory().setArmorContents(armor);
        p.updateInventory();

        p.setExp(exp);
        p.setLevel(level);

        // santé: fais gaffe au max health
        double max = p.getAttribute(Attribute.GENERIC_MAX_HEALTH).getValue();
        p.setHealth(Math.min(health, max));

        p.setFoodLevel(food);
        p.setSaturation(saturation);

        p.setGameMode(gameMode);
    }
}
