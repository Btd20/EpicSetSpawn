package org.epicSetSpawn.commands;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.epicSetSpawn.EpicSee;
import org.epicSetSpawn.EpicSetSpawn;
import org.epicSetSpawn.SetSpawn;
import org.epicSetSpawn.Teleport;
import org.epicSetSpawn.Utils.MessageUtil;

public class EpicCommandExecutor implements CommandExecutor {

    private final EpicSetSpawn plugin;
    public EpicCommandExecutor(EpicSetSpawn plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {

        FileConfiguration config = plugin.getConfig();

        if (args.length == 1 && args[0].equalsIgnoreCase("setspawn")) {
            if (!(sender instanceof Player player)) {
                MessageUtil.sendMessage(sender, config.getString("messages.in-game-command"));
                return true;
            }

            if (!player.hasPermission("epicsetspawn.setspawn")) {
                MessageUtil.sendMessage(player, plugin.getConfigYaml().getString("messages.no-permission"));
                return true;
            }

            new SetSpawn(plugin).setSpawn(player);
            return true;
        }

        if (!(sender instanceof Player player)) {
            MessageUtil.sendMessage(sender, config.getString("messages.player-only-command"));
            return true;
        }

        if (args.length == 1 && args[0].equalsIgnoreCase("see")) {
            if (!player.hasPermission("epicsetspawn.see")) {
                MessageUtil.sendMessage(player, config.getString("messages.no-permission"));
                return true;
            }
            EpicSee epicSee = new EpicSee(plugin);
            epicSee.showSpawnParticles(player);
            return true;
        }

        if ((args.length == 1 && args[0].equalsIgnoreCase("spawn")) || command.getName().equalsIgnoreCase("spawn")) {
            boolean needPermission = plugin.getConfig().getBoolean("need-permission", false);

            if (needPermission) {
                if (!player.hasPermission("epicsetspawn.teleport")) {
                    MessageUtil.sendMessage(player, plugin.getConfig().getString("messages.no-permission"));
                    return true;
                }
            }

            Teleport teleport = new Teleport(plugin);
            teleport.teleportToSpawn(player);
            return true;
        }

        if (args.length == 1 && args[0].equalsIgnoreCase("reload")) {

            if (!sender.hasPermission("epicsetspawn.reload")) {
                MessageUtil.sendMessage(player, plugin.getConfigYaml().getString("messages.no-permission"));
                return true;
            }

            plugin.loadConfig();
            MessageUtil.sendMessage(sender, config.getString("messages.plugin-reloaded"));
            return true;
        }


        return true;
    }
}
