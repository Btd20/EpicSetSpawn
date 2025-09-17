package org.epicSetSpawn;

import dev.dejvokep.boostedyaml.YamlDocument;
import dev.dejvokep.boostedyaml.settings.general.GeneralSettings;
import dev.dejvokep.boostedyaml.settings.loader.LoaderSettings;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.Sound;
import org.bukkit.Registry;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.epicSetSpawn.Utils.MessageUtil;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;

public class SetSpawn {

    private final EpicSetSpawn plugin;
    private YamlDocument spawnYaml;
    private final FileConfiguration config;

    public SetSpawn(EpicSetSpawn plugin) {
        this.plugin = plugin;
        loadSpawnFile();
        this.config = plugin.getConfig();
    }

    private void loadSpawnFile() {
        try {
            spawnYaml = YamlDocument.create(
                    new File(plugin.getDataFolder(), "spawn.yml"),
                    (InputStream) null,
                    GeneralSettings.DEFAULT,
                    LoaderSettings.builder().setAutoUpdate(true).build()
            );
            spawnYaml.save();
        } catch (IOException e) {
            e.printStackTrace();
            plugin.getLogger().severe("Could not load or create spawn.yml.");
        }
    }

    public void setSpawn(Player player) {
        Location loc = player.getLocation();

        spawnYaml.set("spawn.world", loc.getWorld().getName());
        spawnYaml.set("spawn.x", loc.getX());
        spawnYaml.set("spawn.y", loc.getY());
        spawnYaml.set("spawn.z", loc.getZ());
        spawnYaml.set("spawn.yaw", loc.getYaw());
        spawnYaml.set("spawn.pitch", loc.getPitch());

        try {
            spawnYaml.save();

            boolean chatEnabled = config.getBoolean("set-spawn.chat.enabled", true);
            if (chatEnabled) {
                MessageUtil.sendMessage(player, config.getString("set-spawn.chat.chat-message"));
            }

            // ================= Mostrar partículas =================
            boolean particlesEnabled = config.getBoolean("set-spawn.particles.enabled", true);
            if (particlesEnabled) {
                String particleName = config.getString("set-spawn.particles.type", "HAPPY_VILLAGER");
                String particleTypeStr = config.getString("set-spawn.particles.effect", "AURA"); // "AURA", "SPHERE" o "SQUARE"

                EpicParticles epicParticles = new EpicParticles(plugin);

                EpicParticles.ParticleType type;
                try {
                    type = EpicParticles.ParticleType.valueOf(particleTypeStr.toUpperCase());
                } catch (IllegalArgumentException e) {
                    type = EpicParticles.ParticleType.AURA; // fallback si no coincide
                }

                epicParticles.spawnParticleEffect(player, type, particleName);
            }

            // ================= Mostrar Title =================
            boolean titleEnabled = config.getBoolean("set-spawn.title.enabled", true);
            if (titleEnabled) {
                String title = config.getString("set-spawn.title.title", "");
                String subtitle = config.getString("set-spawn.title.subtitle", "");
                int fadeIn = config.getInt("set-spawn.title.fade-in", 10); // ticks
                int stay = config.getInt("set-spawn.title.time", 60);      // ticks
                int fadeOut = config.getInt("set-spawn.title.fade-out", 10); // ticks

                // Colorear con & y HEX si quieres
                title = MessageUtil.color(title);
                subtitle = MessageUtil.color(subtitle);

                player.sendTitle(title, subtitle, fadeIn, stay, fadeOut);
            }

            // ================= Mostrar ActionBar =================
            boolean actionBarEnabled = config.getBoolean("set-spawn.actionbar.enabled", true);
            if (actionBarEnabled) {
                String msg = config.getString("set-spawn.actionbar.message", "&aSpawn set!");
                int duration = config.getInt("set-spawn.actionbar.time", 60); // ticks
                sendActionBar(player, msg, duration);
            }

            // ===================== Sonido =====================
            boolean soundEnabled = config.getBoolean("set-spawn.sound.enabled", true);
            if (soundEnabled) {
                String rawSoundName = config.getString("set-spawn.sound.sound", "ENTITY_PLAYER_LEVELUP");
                String soundName = formatSoundName(rawSoundName);
                float volume = (float) config.getDouble("set-spawn.sound.volume", 1.0);
                float pitch = (float) config.getDouble("set-spawn.sound.pitch", 1.0);

                player.playSound(player.getLocation(), soundName, volume, pitch);
            }

        } catch (IOException e) {
            e.printStackTrace();
            boolean chatEnabled = config.getBoolean("set-spawn.chat.enabled", true);
            if (chatEnabled) {
                MessageUtil.sendMessage(player, config.getString("set-spawn.chat.chat-message-error"));
            }
        }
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

    public YamlDocument getSpawnYaml() {
        return spawnYaml;
    }

    public void reloadSpawnFile() {
        try {
            spawnYaml.reload(); // BoostedYAML tiene este método
        } catch (IOException e) {
            e.printStackTrace();
            plugin.getLogger().warning("Can't reload spawn.yml.");
        }
    }

}
