package org.epicSetSpawn;

import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.entity.Player;
import org.epicSetSpawn.EpicSetSpawn;
import org.epicSetSpawn.Teleport;
import org.epicSetSpawn.Utils.MessageUtil;

public class DeathSpawnListener implements Listener {

    private final EpicSetSpawn plugin;
    private final Teleport teleport;

    public DeathSpawnListener(EpicSetSpawn plugin, Teleport teleport) {
        this.plugin = plugin;
        this.teleport = teleport;
    }

    @EventHandler
    public void onRespawn(PlayerRespawnEvent event) {
        Player player = event.getPlayer();

        if (!plugin.getConfig().getBoolean("teleport.spawn-on-death", false)) return;

        // Respawn directo en el spawn
        event.setRespawnLocation(teleport.getSpawnLocation());

        // Aplicar efectos un tick después para evitar conflicto con el respawn
        plugin.getServer().getScheduler().runTask(plugin, () -> {
            teleport.applyTeleportEffects(player, teleport.getSpawnLocation());

            String msg = plugin.getConfig().getString("messages.death-spawn");
            if (msg != null && !msg.isEmpty()) {
                MessageUtil.sendMessage(player, msg);
            }
        });
    }
}
