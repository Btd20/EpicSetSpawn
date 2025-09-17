package org.epicSetSpawn.Utils;

import org.bukkit.ChatColor;
import org.bukkit.command.CommandSender;

public class MessageUtil {

    // Envía un mensaje a un jugador/comando
    public static void sendMessage(CommandSender sender, String message) {
        if (message == null) return;
        sender.sendMessage(color(message));
    }

    // Traduce & en colores de Minecraft
    public static String color(String msg) {
        if (msg == null) return "";
        return ChatColor.translateAlternateColorCodes('&', msg);
    }
}
