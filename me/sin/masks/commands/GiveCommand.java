package me.sin.masks.commands;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import de.tr7zw.nbtapi.NBTItem;
import me.sin.masks.Main;
import me.sin.masks.utils.ItemBuilder;
import me.sin.masks.utils.Messages;
import me.sin.masks.utils.SkullUtils;

import java.util.ArrayList;

public class GiveCommand implements CommandExecutor {

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        Messages messages = new Messages();

        if (Main.getInstance().settings.get("Config.adminPermission") != null) {
            if (!sender.hasPermission(Main.getInstance().settings.getString("Config.adminPermission"))) {
                for (String line : messages.getList("notHasPermission")) sender.sendMessage(line);
                return true;
            }
        } else if (!sender.hasPermission("masks.admin")) {
            for (String line : messages.getList("notHasPermission")) sender.sendMessage(line);
            return true;
        }
        if (args.length != 4) {
            for (String line : messages.getList("argsEmpty")) sender.sendMessage(line);
            return true;
        }

        if (args[0].toLowerCase().equals("reload")) {
            Main.getInstance().loadSettings();
            sender.sendMessage("§aConfig reloaded!");
            return true;
        }

        Player target = Bukkit.getPlayer(args[1]);
        if (target == null) for (String line : messages.getList("playerNotFound")) sender.sendMessage(line);
        else {
            String mask = args[2];
            if (Main.getInstance().settings.get("Masks." + mask) == null) {
                for (String line : messages.getList("maskNotFound")) sender.sendMessage(line);
                return true;
            }

            try {
                ItemStack item;
                String name = messages.get("Masks." + mask, "name");
                ArrayList<String> lore = messages.getList("Masks." + mask, "lore");
                String id = Main.getInstance().settings.getString("Masks." + mask + ".id");
                int data = Main.getInstance().settings.getInt("Masks." + mask + ".data");
                String texture = Main.getInstance().settings.getString("Masks." + mask + ".texture");

                if (texture.startsWith("http"))
                    item = new ItemBuilder(SkullUtils.getSkull(texture)).setName(name).setLore(lore).build();
                else
                    item = new ItemBuilder(Material.getMaterial(id)).setDurability(data).setSkullOwner(texture).setName(name).setLore(lore).build();

                item.setAmount(Integer.parseInt(args[3]));
                NBTItem nbt = new NBTItem(item);
                nbt.setString("item_mask", mask);

                target.getInventory().addItem(nbt.getItem());

                for (String line : messages.getList("sentMaskMessage")) sender.sendMessage(line.replace("{player}", target.getName()).replace("{mask}", ChatColor.stripColor(name)));
                for (String line : messages.getList("receiveMessage")) target.sendMessage(line.replace("{player}", sender.getName()).replace("{mask}", ChatColor.stripColor(name)));
            } catch (NumberFormatException e) {
                e.printStackTrace();
            }
        }
        return false;
    }

}