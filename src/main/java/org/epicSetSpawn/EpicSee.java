package org.epicSetSpawn;

import dev.dejvokep.boostedyaml.YamlDocument;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.epicSetSpawn.Utils.MessageUtil;

public class EpicSee {

    private final EpicSetSpawn plugin;
    private FileConfiguration config;

    public EpicSee(EpicSetSpawn plugin) {
        this.plugin = plugin;
        this.config = plugin.getConfig();
    }

    /**
     * Genera partículas en la ubicación del spawn guardado en spawn.yml
     */
    public void showSpawnParticles(Player player) {
        SetSpawn setSpawn = plugin.getSpawn();
        if (setSpawn == null) return;

        // ================= Recargar spawn.yml para obtener la última ubicación =================
        setSpawn.reloadSpawnFile(); // <-- este método recarga el YamlDocument

        boolean chatEnabled = config.getBoolean("see-spawn.chat.enabled", true);
        if (chatEnabled) {
            String chatMessage = config.getString("see-spawn.chat.chat-message", "&aSpawn particles shown!");
            MessageUtil.sendMessage(player, chatMessage);
        }

        YamlDocument spawnYaml = setSpawn.getSpawnYaml();

        if (!spawnYaml.contains("spawn.world")) return;

        String world = spawnYaml.getString("spawn.world");
        double x = spawnYaml.getDouble("spawn.x");
        double y = spawnYaml.getDouble("spawn.y");
        double z = spawnYaml.getDouble("spawn.z");

        Double yawObj = spawnYaml.getDouble("spawn.yaw");
        Double pitchObj = spawnYaml.getDouble("spawn.pitch");
        float yaw = yawObj != null ? yawObj.floatValue() : 0f;
        float pitch = pitchObj != null ? pitchObj.floatValue() : 0f;

        Location spawnLocation = new Location(Bukkit.getWorld(world), x, y, z, yaw, pitch);

        // ================= Mostrar partículas =================
        boolean particlesEnabled = config.getBoolean("see-spawn.particles.enabled", true);
        if (particlesEnabled) {
            final String particleName = config.getString("see-spawn.particles.type", "HAPPY_VILLAGER");
            final String particleTypeStr = config.getString("see-spawn.particles.effect", "AURA");
            final int durationSeconds = config.getInt("see-spawn.cooldown");

            // Inicializamos con valor por defecto
            EpicParticles.ParticleType tempType = EpicParticles.ParticleType.AURA;
            try {
                tempType = EpicParticles.ParticleType.valueOf(particleTypeStr.toUpperCase());
            } catch (IllegalArgumentException ignored) {}

            final EpicParticles.ParticleType type = tempType; // final para el runnable
            final EpicParticles epicParticles = new EpicParticles(plugin);

            int totalTicks = durationSeconds * 20;

            new BukkitRunnable() {
                int ticks = 0;
                @Override
                public void run() {
                    if (ticks >= totalTicks) {
                        cancel();
                        return;
                    }
                    epicParticles.spawnParticleEffectAtLocation(spawnLocation, type, particleName);
                    ticks++;
                }
            }.runTaskTimer(plugin, 0, 1);
        }

        // ================= Mostrar Title =================
        boolean titleEnabled = config.getBoolean("see-spawn.title.enabled", true);
        if (titleEnabled) {
            String title = config.getString("see-spawn.title.title", "");
            String subtitle = config.getString("see-spawn.title.subtitle", "");
            int fadeIn = config.getInt("see-spawn.title.fade-in", 10); // ticks
            int stay = config.getInt("see-spawn.title.time", 60);      // ticks
            int fadeOut = config.getInt("see-spawn.title.fade-out", 10); // ticks

            // Colorear con & y HEX si quieres
            title = MessageUtil.color(title);
            subtitle = MessageUtil.color(subtitle);

            player.sendTitle(title, subtitle, fadeIn, stay, fadeOut);
        }

        // ================= Mostrar ActionBar =================
        boolean actionBarEnabled = config.getBoolean("see-spawn.actionbar.enabled", true);
        if (actionBarEnabled) {
            String msg = config.getString("see-spawn.actionbar.message", "&aSpawn set!");
            int duration = config.getInt("see-spawn.actionbar.time", 60); // ticks
            sendActionBar(player, msg, duration);
        }

        // ===================== Sonido =====================
        boolean soundEnabled = config.getBoolean("see-spawn.sound.enabled", true);
        if (soundEnabled) {
            String rawSoundName = config.getString("see-spawn.sound.sound", "ENTITY_PLAYER_LEVELUP");
            String soundName = formatSoundName(rawSoundName);
            float volume = (float) config.getDouble("see-spawn.sound.volume", 1.0);
            float pitchSound = (float) config.getDouble("see-spawn.sound.pitch", 1.0);

            player.playSound(player.getLocation(), soundName, volume, pitchSound);
        }
    }

    public static String formatSoundName(String input) {
        if (input == null || input.isEmpty()) return "minecraft:entity.player.levelup";
        // Convertir mayúsculas a minúsculas
        String sound = input.toLowerCase();
        // Reemplazar guiones bajos por puntos
        sound = sound.replace('_', '.');
        // Asegurarnos de que tenga namespace
        if (!sound.contains(":")) {
            sound = "minecraft:" + sound;
        }
        return sound;
    }

    public void sendActionBar(Player player, String message, int durationTicks) {
        new BukkitRunnable() {
            int ticks = 0;

            @Override
            public void run() {
                if (ticks >= durationTicks) {
                    cancel();
                    return;
                }
                player.sendActionBar(MessageUtil.color(message));
                ticks++;
            }
        }.runTaskTimer(plugin, 0, 1);
    }
}
