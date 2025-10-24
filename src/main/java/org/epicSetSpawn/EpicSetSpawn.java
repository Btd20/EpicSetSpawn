package org.epicSetSpawn;

import dev.dejvokep.boostedyaml.YamlDocument;
import dev.dejvokep.boostedyaml.settings.general.GeneralSettings;
import dev.dejvokep.boostedyaml.settings.loader.LoaderSettings;
import org.bukkit.Bukkit;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.command.CommandMap;
import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.PluginManager;
import org.bukkit.plugin.java.JavaPlugin;
import org.epicSetSpawn.commands.EpicCommandExecutor;
import org.epicSetSpawn.commands.EpicTabCompleter;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

public final class EpicSetSpawn extends JavaPlugin {

    private YamlDocument configYaml;
    private SetSpawn spawn;


    @Override
    public void onEnable() {
        // Plugin startup logic
        loadConfig();
        getLogger().info("Enabling the plugin...");

        spawn = new SetSpawn(this);

        File dataFolder = new File(getDataFolder(), "data");
        if (!dataFolder.exists()) {
            if (dataFolder.mkdirs()) {
                getLogger().info("'Data' folder created successfully.");
            } else {
                getLogger().warning("Could not create folder 'data'.");
            }
        }

        EpicCommandExecutor executor = new EpicCommandExecutor(this);
        getCommand("epicspawn").setExecutor(executor);

        this.getCommand("spawn").setExecutor(new EpicCommandExecutor(this));
        this.getCommand("epicspawn").setTabCompleter(new EpicTabCompleter());

        Teleport teleport = new Teleport(this);
        getServer().getPluginManager().registerEvents(new JoinListener(this, spawn), this);
        getServer().getPluginManager().registerEvents(new VoidListener(this, teleport), this);
        getServer().getPluginManager().registerEvents(new FirstJoinListener(this, teleport), this);
        getServer().getPluginManager().registerEvents(new DeathSpawnListener(this, teleport), this);

        PluginCommand spawnCommand = getCommand("spawn");
        if (spawnCommand != null) {
            spawnCommand.setExecutor(executor); // Sobrescribimos executor
            getLogger().info("El comando /spawn ha sido sobrescrito exitosamente.");
        } else {
            getLogger().warning("No se pudo sobrescribir /spawn, asegúrate de declararlo en plugin.yml");
        }
    }

    @Override
    public void onDisable() {
        // Plugin shutdown logic
    }

    public void loadConfig() {
        try {
            configYaml = YamlDocument.create(
                    new File(getDataFolder(), "config.yml"),
                    getResource("config.yml"),
                    GeneralSettings.DEFAULT,
                    LoaderSettings.builder()
                            .setAutoUpdate(true)
                            .build()
            );
            configYaml.save();
        } catch (IOException e) {
            e.printStackTrace();
            getLogger().severe("Could not load config.yml.");
        }
    }

    public SetSpawn getSpawn() {
        return spawn;
    }

    public YamlDocument getConfigYaml() {
        return configYaml;
    }
}