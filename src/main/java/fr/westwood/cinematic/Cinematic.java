package fr.westwood.cinematic;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import fr.westwood.CinematicPlugin;
import fr.westwood.mode.ModeService;
import org.bukkit.*;
import org.bukkit.entity.*;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;

import java.io.File;
import java.io.FileReader;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class Cinematic {

    private static final Gson GSON = new GsonBuilder().create();

    private static final double MAX_BLOCKS_PER_TICK = 0.7; // anti moved-too-quickly
    private static final long TICK_PERIOD = 1L;

    private List<Keyframe> keyframes;

    private static final Map<UUID, Playback> PLAYING = new ConcurrentHashMap<>();

    private static final class Playback {
        private final UUID cameraId;
        private final BukkitTask task;

        private Playback(UUID cameraId, BukkitTask task) {
            this.cameraId = cameraId;
            this.task = task;
        }
    }

    public static boolean isPlaying(Player p) {
        return p != null && PLAYING.containsKey(p.getUniqueId());
    }

    public boolean isValid() {
        return keyframes != null && !keyframes.isEmpty() && keyframes.get(0) != null
                && keyframes.get(0).getLocation() != null;
    }

    public static Cinematic loadFromFile(File file) {
        try (FileReader reader = new FileReader(file, StandardCharsets.UTF_8)) {
            return GSON.fromJson(reader, Cinematic.class);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public boolean play(Player player) {
        if (player == null || !isValid())
            return false;
        return startForOnePlayer(player);
    }

    public static void stop(Player p) {
        if (p == null)
            return;

        Playback pb = PLAYING.remove(p.getUniqueId());
        if (pb == null)
            return;

        try {
            p.setSpectatorTarget(null);
        } catch (Exception ignored) {
        }

        if (pb.task != null)
            pb.task.cancel();

        Entity e = Bukkit.getEntity(pb.cameraId);
        if (e != null)
            e.remove();
    }

    private boolean startForOnePlayer(Player p) {
        stop(p);

        Location start = toLoc(keyframes.get(0).getLocation());
        if (start == null)
            return false;

        ArmorStand cam = spawnCamera(start);

        // On met spectateur + tp tout de suite
        p.setGameMode(GameMode.SPECTATOR);
        p.teleport(start);

        // On démarre vraiment au tick suivant (beaucoup plus stable)
        new BukkitRunnable() {
            @Override
            public void run() {
                if (!p.isOnline() || !cam.isValid() || cam.isDead()) {
                    if (cam.isValid())
                        cam.remove();
                    return;
                }

                try {
                    p.setSpectatorTarget(cam);
                } catch (Exception ex) {
                    // IMPORTANT : rollback propre
                    cam.remove();
                    ModeService.finishPlayback(p);
                    return;
                }

                if (keyframes.size() == 1) {
                    finish(p, cam);
                    return;
                }

                BukkitTask task = new PlaybackTask(Cinematic.this, p, cam)
                        .runTaskTimer(CinematicPlugin.instance, 0L, TICK_PERIOD);

                PLAYING.put(p.getUniqueId(), new Playback(cam.getUniqueId(), task));
            }
        }.runTask(CinematicPlugin.instance);

        return true;
    }

    private static final class PlaybackTask extends BukkitRunnable {

        private final Cinematic cine;
        private final Player player;
        private final ArmorStand cam;

        private int kfIndex = 0;
        private int t = 0;
        private int dEff = 0;

        private PlaybackTask(Cinematic cine, Player player, ArmorStand cam) {
            this.cine = cine;
            this.player = player;
            this.cam = cam;
        }

        @Override
        public void run() {
            if (!player.isOnline() || !cam.isValid() || cam.isDead()) {
                cleanupOffline(player.getUniqueId(), cam);
                cancel();
                return;
            }

            Keyframe a = cine.keyframes.get(kfIndex);
            Keyframe b = cine.keyframes.get(kfIndex + 1);

            Location la = toLoc(a.getLocation());
            Location lb = toLoc(b.getLocation());

            if (la == null || lb == null) {
                finish(player, cam);
                cancel();
                return;
            }

            String ease = (b.getEase() == null ? "linear" : b.getEase());
            int d = Math.max(0, b.getDuration());

            if (t == 0)
                dEff = computeEffectiveDurationTicks(la, lb, d);

            if (dEff == 0) {
                teleportCameraAndPlayer(lb);
                nextOrFinish();
                return;
            }

            double u = Math.min(1.0, (double) t / (double) dEff);

            if (ease.equalsIgnoreCase("hold")) {
                if (t >= dEff)
                    teleportCameraAndPlayer(lb);
                else
                    cam.teleport(la);
            } else {
                double eased = applyEase(u, ease);
                Location cur = lerpLocation(la, lb, eased);
                teleportCameraAndPlayer(cur);
            }

            t++;

            if (t > dEff) {
                teleportCameraAndPlayer(lb);
                nextOrFinish();
            }
        }

        private void teleportCameraAndPlayer(Location loc) {
            cam.teleport(loc);
            // “béton” contre moved-too-quickly
            player.teleport(cam.getLocation());
        }

        private void nextOrFinish() {
            kfIndex++;
            t = 0;

            if (kfIndex >= cine.keyframes.size() - 1) {
                finish(player, cam);
                cancel();
            }
        }

        private static void cleanupOffline(UUID playerId, ArmorStand cam) {
            Playback pb = PLAYING.remove(playerId);
            if (pb != null && pb.task != null)
                pb.task.cancel();
            if (cam != null && cam.isValid())
                cam.remove();
        }
    }

    private static void finish(Player p, ArmorStand cam) {
        if (p == null)
            return;

        UUID id = p.getUniqueId();

        try {
            p.setSpectatorTarget(null);
        } catch (Exception ignored) {
        }
        if (cam != null && cam.isValid())
            cam.remove();

        Playback pb = PLAYING.remove(id);
        if (pb != null && pb.task != null)
            pb.task.cancel();

        // retour au bon mode via ModeService
        ModeService.finishPlayback(p);
    }

    private static int computeEffectiveDurationTicks(Location a, Location b, int desiredTicks) {
        double dist = a.distance(b);
        int minTicks = (int) Math.ceil(dist / MAX_BLOCKS_PER_TICK);
        return Math.max(desiredTicks, minTicks);
    }

    private static ArmorStand spawnCamera(Location loc) {
        ArmorStand cam = (ArmorStand) loc.getWorld().spawnEntity(loc, EntityType.ARMOR_STAND);
        cam.setInvisible(true);
        cam.setInvulnerable(true);
        cam.setMarker(true);
        cam.setGravity(false);
        cam.setSilent(true);
        cam.setCollidable(false);
        cam.setRemoveWhenFarAway(false);
        return cam;
    }

    private static Location toLoc(KeyframeLocation kf) {
        if (kf == null)
            return null;
        World w = Bukkit.getWorld(kf.getWorld());
        if (w == null)
            return null;

        Location loc = new Location(w, kf.getX(), kf.getY(), kf.getZ());
        loc.setYaw(kf.getYaw());
        loc.setPitch(kf.getPitch());
        return loc;
    }

    private static double applyEase(double u, String ease) {
        ease = (ease == null ? "linear" : ease);

        return switch (ease) {
            case "easeIn" -> u * u;
            case "easeOut" -> {
                double t = 1 - u;
                yield 1 - (t * t);
            }
            case "easeInOut" -> {
                if (u < 0.5)
                    yield 2 * u * u;
                double t = (-2 * u + 2);
                yield 1 - (t * t) / 2.0;
            }
            default -> u; // linear
        };
    }

    private static Location lerpLocation(Location a, Location b, double t) {
        Location out = a.clone();

        out.setX(a.getX() + (b.getX() - a.getX()) * t);
        out.setY(a.getY() + (b.getY() - a.getY()) * t);
        out.setZ(a.getZ() + (b.getZ() - a.getZ()) * t);

        out.setYaw(lerpAngle(a.getYaw(), b.getYaw(), (float) t));
        out.setPitch((float) (a.getPitch() + (b.getPitch() - a.getPitch()) * t));

        return out;
    }

    private static float lerpAngle(float a, float b, float t) {
        float delta = wrapDegrees(b - a);
        return a + delta * t;
    }

    private static float wrapDegrees(float deg) {
        deg %= 360.0f;
        if (deg >= 180.0f)
            deg -= 360.0f;
        if (deg < -180.0f)
            deg += 360.0f;
        return deg;
    }
}
