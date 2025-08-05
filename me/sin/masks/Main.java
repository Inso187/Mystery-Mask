package me.sin.masks;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import me.sin.masks.commands.GiveCommand;
import me.sin.masks.events.PlayerInteractListener;

import java.io.File;
import java.io.IOException;

public class Main extends JavaPlugin {

    private static Main instance;

    public static Main getInstance() {
        return instance;
    }

    @Override
    public void onEnable() {
        instance = this;
        loadSettings();

        getCommand("mmm").setExecutor(new GiveCommand());
        getServer().getPluginManager().registerEvents(new PlayerInteractListener(), this);

        Bukkit.getConsoleSender().sendMessage(ChatColor.YELLOW + "[Masks] " + ChatColor.WHITE + "Enabled!");
    }

    public File sett;
    public FileConfiguration settings;

    public void loadSettings() {
        sett = new File(getDataFolder(), "settings.yml");
        if (!sett.exists()) {
            sett.getParentFile().mkdirs();
            saveResource("settings.yml", false);
        }
        settings = new YamlConfiguration();
        try {
            settings.load(sett);
        } catch (InvalidConfigurationException | IOException e) {
            e.printStackTrace();
        }
    }

}
