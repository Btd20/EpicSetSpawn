package org.epicSetSpawn.commands;

import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class EpicTabCompleter implements TabCompleter {

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        List<String> completions = new ArrayList<>();

        if (args.length == 1) {
            if ("reload".startsWith(args[0].toLowerCase())) {
                completions.add("reload");
            }
            if ("setspawn".startsWith(args[0].toLowerCase())) {
                completions.add("setspawn");
            }
            if ("spawn".startsWith(args[0].toLowerCase())) {
                completions.add("spawn");
            }
            if ("see".startsWith(args[0].toLowerCase())) {
                completions.add("see");
            }

            return completions;
        }

        return Collections.emptyList();
    }
}
