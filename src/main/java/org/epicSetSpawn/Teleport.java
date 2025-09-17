package org.epicSetSpawn;

import org.bukkit.*;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.epicSetSpawn.Utils.MessageUtil;

import java.util.*;

public class Teleport {

    private final EpicSetSpawn plugin;
    private final FileConfiguration config;
    private final Map<UUID, Long> cooldowns = new HashMap<>();

    public Teleport(EpicSetSpawn plugin) {
        this.plugin = plugin;
        this.config = plugin.getConfig();
    }

    public void teleportToSpawn(Player player) {
        UUID uuid = player.getUniqueId();

        Location spawn = getSpawnLocation();
        if (spawn == null) {
            MessageUtil.sendMessage(player, config.getString("messages.spawn-not-set"));
            return;
        }

        // ======= Comprobamos bypass =======
        if (player.hasPermission("epicsetspawn.bypass.cooldown")) {
            // Teletransporte inmediato sin delay ni cooldown
            player.teleport(spawn);
            applyTeleportEffects(player, spawn); // extraer todo tu código de efectos (chat, title, actionbar, sonido, partículas)
            return;
        }

        int teleportDelay = plugin.getConfig().getInt("teleport.cooldown", 5); // tiempo en segundos

        // ======= Cooldown normal =======
        if (cooldowns.containsKey(uuid)) {
            long lastUse = cooldowns.get(uuid);
            long now = System.currentTimeMillis();
            long diff = (now - lastUse) / 1000;
            if (diff < teleportDelay) {
                long remaining = teleportDelay - diff;
                MessageUtil.sendMessage(player, "&cYou must wait " + remaining + " seconds to teleport again!");
                return;
            }
        }
        cooldowns.put(uuid, System.currentTimeMillis());

        // Guardamos la ubicación inicial del jugador
        Location initialLocation = player.getLocation();
        String msg = "&aTeleportation will start in %timer% seconds. Do not move!";
        msg = msg.replace("%timer%", String.valueOf(teleportDelay));
        MessageUtil.sendMessage(player, msg);

        boolean titleEnabled = plugin.getConfig().getBoolean("teleport.cooldown-title.enabled", true);
        String titleColor = plugin.getConfig().getString("teleport.cooldown-title.color", "GREEN");
        boolean titleBold = plugin.getConfig().getBoolean("teleport.cooldown-title.bold", true);
        String subtitle = plugin.getConfig().getString("teleport.cooldown-title.subtitle", "&7Don't move!");

        // Programamos el teletransporte con retraso y Title de cuenta atrás
        new BukkitRunnable() {
            int secondsPassed = 0;

            @Override
            public void run() {
                if (!player.isOnline()) {
                    cancel();
                    return;
                }

                // Cancelar si se mueve
                if (!player.getLocation().getBlock().equals(initialLocation.getBlock())) {
                    MessageUtil.sendMessage(player, config.getString("teleport.chat.chat-message-canceled"));
                    cancel();
                    return;
                }

                // Mostrar Title de cuenta regresiva
                if (titleEnabled) {
                    ChatColor color;
                    try {
                        color = ChatColor.valueOf(titleColor.toUpperCase());
                    } catch (IllegalArgumentException e) {
                        color = ChatColor.GREEN; // valor por defecto si el color es inválido
                    }

                    // Aplicar bold si está activado
                    String timeTitle = color.toString() + (titleBold ? ChatColor.BOLD : "") + (teleportDelay - secondsPassed);
                    player.sendTitle(timeTitle, MessageUtil.color(subtitle), 0, 20, 0); // 1 segundo = 20 ticks
                }

                boolean actionbarEnabled = plugin.getConfig().getBoolean("teleport.cooldown-actionbar.enabled", true);
                String actionbarColor = plugin.getConfig().getString("teleport.cooldown-actionbar.color", "GREEN");
                boolean actionbarBold = plugin.getConfig().getBoolean("teleport.cooldown-actionbar.bold", true);
                String leftText = plugin.getConfig().getString("teleport.cooldown-actionbar.left-text", "&7Teleporting in ");
                String rightText = plugin.getConfig().getString("teleport.cooldown-actionbar.right-text", " &7seconds");

                // ActionBar Cooldown
                if (actionbarEnabled) {
                    ChatColor color;
                    try {
                        color = ChatColor.valueOf(actionbarColor.toUpperCase());
                    } catch (IllegalArgumentException e) {
                        color = ChatColor.GREEN; // valor por defecto
                    }

                    // Construimos el texto completo de la actionbar
                    String number = color.toString() + (actionbarBold ? ChatColor.BOLD : "") + (teleportDelay - secondsPassed);
                    String actionbarText = MessageUtil.color(leftText) + number + MessageUtil.color(rightText);
                    player.sendActionBar(actionbarText);
                }



                secondsPassed++;
                if (secondsPassed >= teleportDelay) {
                    // =================== Teleport ===================
                    player.teleport(spawn);

                    // =================== Chat ===================
                    if (plugin.getConfig().getBoolean("teleport.chat.enabled", true)) {
                        String msg = plugin.getConfig().getString("teleport.chat.chat-message", "&aTeleported to spawn!");
                        MessageUtil.sendMessage(player, msg);
                    }

                    // =================== Title ===================
                    if (plugin.getConfig().getBoolean("teleport.title.enabled", true)) {
                        String title = plugin.getConfig().getString("teleport.title.title", "&aSpawn");
                        String titleSubtitle = plugin.getConfig().getString("teleport.title.subtitle", "&7Welcome!");
                        int time = plugin.getConfig().getInt("teleport.title.time", 60);
                        player.sendTitle(MessageUtil.color(title), MessageUtil.color(titleSubtitle), 0, time, 0);
                    }

                    // =================== ActionBar ===================
                    if (plugin.getConfig().getBoolean("teleport.actionbar.enabled", true)) {
                        String message = plugin.getConfig().getString("teleport.actionbar.message", "&aWelcome!");
                        int time = plugin.getConfig().getInt("teleport.actionbar.time", 60);

                        new BukkitRunnable() {
                            int ticks = 0;
                            @Override
                            public void run() {
                                if (ticks >= time) cancel();
                                player.sendActionBar(MessageUtil.color(message));
                                ticks++;
                            }
                        }.runTaskTimer(plugin, 0, 1);
                    }

                    // =================== Sound ===================
                    boolean soundEnabled = config.getBoolean("set-spawn.sound.enabled", true);
                    if (soundEnabled) {
                        String rawSoundName = config.getString("set-spawn.sound.sound", "ENTITY_PLAYER_LEVELUP");
                        String soundName = formatSoundName(rawSoundName);
                        float volume = (float) config.getDouble("set-spawn.sound.volume", 1.0);
                        float pitch = (float) config.getDouble("set-spawn.sound.pitch", 1.0);

                        player.playSound(player.getLocation(), soundName, volume, pitch);
                    }

                    // =================== Particles ===================
                    if (plugin.getConfig().getBoolean("teleport.particles.enabled", true)) {
                        String particleName = plugin.getConfig().getString("teleport.particles.type", "VILLAGER_HAPPY");
                        String particleEffect = plugin.getConfig().getString("teleport.particles.effect", "AURA");

                        EpicParticles epicParticles = new EpicParticles(plugin);

                        EpicParticles.ParticleType type;
                        try {
                            type = EpicParticles.ParticleType.valueOf(particleEffect.toUpperCase());
                        } catch (IllegalArgumentException e) {
                            type = EpicParticles.ParticleType.AURA;
                        }

                        epicParticles.spawnParticleEffect(player, type, particleName);
                    }

                    cancel();
                }
            }
        }.runTaskTimer(plugin, 0, 20); // 20 ticks = 1 segundo
    }

    private Location getSpawnLocation() {
        SetSpawn setSpawn = plugin.getSpawn(); // Obtener la instancia correcta

        if (!setSpawn.getSpawnYaml().contains("spawn.world")) return null;

        String world = setSpawn.getSpawnYaml().getString("spawn.world");
        double x = setSpawn.getSpawnYaml().getDouble("spawn.x");
        double y = setSpawn.getSpawnYaml().getDouble("spawn.y");
        double z = setSpawn.getSpawnYaml().getDouble("spawn.z");

        // Obtener Double y luego convertir a float
        Double yawDouble = setSpawn.getSpawnYaml().getDouble("spawn.yaw");
        Double pitchDouble = setSpawn.getSpawnYaml().getDouble("spawn.pitch");

        float yaw = yawDouble != null ? yawDouble.floatValue() : 0f;
        float pitch = pitchDouble != null ? pitchDouble.floatValue() : 0f;

        return new Location(Bukkit.getWorld(world), x, y, z, yaw, pitch);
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

    private void applyTeleportEffects(Player player, Location spawn) {

        // =================== Chat ===================
        if (plugin.getConfig().getBoolean("teleport.chat.enabled", true)) {
            String msg = plugin.getConfig().getString("teleport.chat.chat-message", "&aTeleported to spawn!");
            MessageUtil.sendMessage(player, msg);
        }

        // =================== Title ===================
        if (plugin.getConfig().getBoolean("teleport.title.enabled", true)) {
            String title = plugin.getConfig().getString("teleport.title.title", "&aSpawn");
            String subtitle = plugin.getConfig().getString("teleport.title.subtitle", "&7Welcome!");
            int time = plugin.getConfig().getInt("teleport.title.time", 60);
            player.sendTitle(MessageUtil.color(title), MessageUtil.color(subtitle), 0, time, 0);
        }

        // =================== ActionBar ===================
        if (plugin.getConfig().getBoolean("teleport.actionbar.enabled", true)) {
            String message = plugin.getConfig().getString("teleport.actionbar.message", "&aWelcome!");
            int time = plugin.getConfig().getInt("teleport.actionbar.time", 60);

            new BukkitRunnable() {
                int ticks = 0;
                @Override
                public void run() {
                    if (ticks >= time) cancel();
                    player.sendActionBar(MessageUtil.color(message));
                    ticks++;
                }
            }.runTaskTimer(plugin, 0, 1);
        }

        // =================== Sound ===================
        boolean soundEnabled = config.getBoolean("set-spawn.sound.enabled", true);
        if (soundEnabled) {
            String rawSoundName = config.getString("set-spawn.sound.sound", "ENTITY_PLAYER_LEVELUP");
            String soundName = formatSoundName(rawSoundName);
            float volume = (float) config.getDouble("set-spawn.sound.volume", 1.0);
            float pitch = (float) config.getDouble("set-spawn.sound.pitch", 1.0);

            player.playSound(player.getLocation(), soundName, volume, pitch);
        }

        // =================== Particles ===================
        if (plugin.getConfig().getBoolean("teleport.particles.enabled", true)) {
            String particleName = plugin.getConfig().getString("teleport.particles.type", "VILLAGER_HAPPY");
            String particleEffect = plugin.getConfig().getString("teleport.particles.effect", "AURA");

            EpicParticles epicParticles = new EpicParticles(plugin);

            EpicParticles.ParticleType type;
            try {
                type = EpicParticles.ParticleType.valueOf(particleEffect.toUpperCase());
            } catch (IllegalArgumentException e) {
                type = EpicParticles.ParticleType.AURA;
            }

            epicParticles.spawnParticleEffect(player, type, particleName);
        }
    }

}
