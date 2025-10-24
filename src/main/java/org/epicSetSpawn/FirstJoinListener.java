package org.epicSetSpawn;

import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.entity.Player;
import org.epicSetSpawn.EpicSetSpawn;
import org.epicSetSpawn.Teleport;
import org.epicSetSpawn.Utils.MessageUtil;

public class FirstJoinListener implements Listener {

    private final EpicSetSpawn plugin;
    private final Teleport teleport;

    public FirstJoinListener(EpicSetSpawn plugin, Teleport teleport) {
        this.plugin = plugin;
        this.teleport = teleport;
    }

    @EventHandler
    public void onFirstJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();

        // Si está deshabilitado en config, no hacer nada
        if (!plugin.getConfig().getBoolean("spawn-on-first-join")) return;

        // Solo si es la primera vez del jugador
        if (!player.hasPlayedBefore()) {

            // Teletransportar al spawn
            teleport.teleportToSpawn(player);
        }
    }
}
