package me.sin.masks.utils;

import org.bukkit.ChatColor;

import me.sin.masks.Main;

import java.util.ArrayList;

public class Messages {

    public String get(String msg) {
        return ChatColor.translateAlternateColorCodes('&', Main.getInstance().settings.getString("Messages." + msg));
    }

    public String get(String location, String msg) {
        return ChatColor.translateAlternateColorCodes('&', Main.getInstance().settings.getString(location + "." + msg));
    }

    public ArrayList<String> getList(String location, String msg) {
        ArrayList<String> list = new ArrayList<>();
        for (String line : Main.getInstance().settings.getStringList(location + "." + msg)) list.add(ChatColor.translateAlternateColorCodes('&', line));
        return list;
    }

    public ArrayList<String> getList(String msg) {
        ArrayList<String> list = new ArrayList<>();
        for (String line : Main.getInstance().settings.getStringList("Messages." + msg)) list.add(ChatColor.translateAlternateColorCodes('&', line));
        return list;
    }

}
