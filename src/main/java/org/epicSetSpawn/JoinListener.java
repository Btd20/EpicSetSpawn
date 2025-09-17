package org.epicSetSpawn;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.epicSetSpawn.EpicSetSpawn;
import org.epicSetSpawn.SetSpawn;

public class JoinListener implements Listener {

    private final EpicSetSpawn plugin;
    private final SetSpawn setSpawn;

    public JoinListener(EpicSetSpawn plugin, SetSpawn setSpawn) {
        this.plugin = plugin;
        this.setSpawn = setSpawn;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        if (!plugin.getConfig().getBoolean("teleport.spawn-on-join", true)) return;

        Player player = event.getPlayer();
        try {
            String worldName = setSpawn.getSpawnYaml().getString("spawn.world");
            double x = setSpawn.getSpawnYaml().getDouble("spawn.x");
            double y = setSpawn.getSpawnYaml().getDouble("spawn.y");
            double z = setSpawn.getSpawnYaml().getDouble("spawn.z");

            Double yawDouble = setSpawn.getSpawnYaml().getDouble("spawn.yaw");
            Double pitchDouble = setSpawn.getSpawnYaml().getDouble("spawn.pitch");

            float yaw = yawDouble != null ? yawDouble.floatValue() : 0f;
            float pitch = pitchDouble != null ? pitchDouble.floatValue() : 0f;

            World world = Bukkit.getWorld(worldName);
            if (world != null) {
                Location spawnLoc = new Location(world, x, y, z, yaw, pitch);
                player.teleport(spawnLoc);
            }
        } catch (Exception e) {
            plugin.getLogger().warning("No spawn set yet. Use /epicspawn setspawn first.");
        }
    }
}
