package org.epicSetSpawn;

import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerMoveEvent;
import org.epicSetSpawn.EpicSetSpawn;
import org.epicSetSpawn.Teleport;

public class VoidListener implements Listener {

    private final EpicSetSpawn plugin;
    private final Teleport teleport;

    public VoidListener(EpicSetSpawn plugin, Teleport teleport) {
        this.plugin = plugin;
        this.teleport = teleport;
    }

    @EventHandler
    public void onVoidFall(PlayerMoveEvent event) {
        Player player = event.getPlayer();

        // Si está deshabilitado en config, no hacer nada
        if (!plugin.getConfig().getBoolean("teleport.spawn-on-void", false)) return;

        World world = player.getWorld();

        // Si el jugador baja del mínimo de Y del mundo, está en el vacío
        if (player.getLocation().getY() < world.getMinHeight()) {

            // Teletransportar usando tu propio método
            Bukkit.getScheduler().runTask(plugin, () -> teleport.teleportToSpawn(player));
        }
    }
}
