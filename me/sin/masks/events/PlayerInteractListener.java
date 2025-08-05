package me.sin.masks.events;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;

import de.tr7zw.nbtapi.NBTItem;
import me.sin.masks.Main;
import me.sin.masks.utils.Messages;

import java.util.*;

public class PlayerInteractListener implements Listener {

    @EventHandler
    public void onClickInCauldron(PlayerInteractEvent event) {
        if (event.getAction() == Action.RIGHT_CLICK_BLOCK && event.getClickedBlock().getType() == Material.CAULDRON) {
            if (event.getPlayer().getItemInHand() == null || event.getPlayer().getItemInHand().getType() == Material.AIR) return;

            Player player = event.getPlayer();
            ItemStack item = player.getItemInHand();

            NBTItem nbt = new NBTItem(item);
            if (!nbt.hasKey("item_mask")) return;

            Messages messages = new Messages();

            if (player.getInventory().getItemInHand().getAmount() > 1) player.getInventory().getItemInHand().setAmount(player.getInventory().getItemInHand().getAmount() - 1);
            else player.getInventory().remove(item);

            player.updateInventory();
            for (String line : messages.getList("openingMessage")) player.sendMessage(line.replace("{mask}", ChatColor.stripColor(messages.get("Masks." + nbt.getString("item_mask"), "name"))));

            new BukkitRunnable() {
                @Override
                public void run() {
                    Set<String> prizes = Main.getInstance().settings.getConfigurationSection("Masks." + nbt.getString("item_mask") + ".prizes").getKeys(false);
                    String prize = (String) prizes.toArray()[new Random().nextInt(prizes.size())];

                    String prizeName = messages.get("Masks." + nbt.getString("item_mask") + ".prizes." + prize, "name");

                    List<String> prizeCommands = Main.getInstance().settings.getStringList("Masks." + nbt.getString("item_mask") + ".prizes." + prize + ".commands");
                    for (String cmd : prizeCommands) Bukkit.dispatchCommand(Bukkit.getConsoleSender(), cmd.replace("{player}", player.getName()).replace("{mask}", ChatColor.stripColor(messages.get("Masks." + nbt.getString("item_mask"), "name"))));

                    for (String line : messages.getList("maskOpenMessage")) player.sendMessage(line.replace("{prize}", prizeName).replace("{mask}", ChatColor.stripColor(messages.get("Masks." + nbt.getString("item_mask"), "name"))));
                }
            }.runTaskLater(Main.getInstance(), 20 * Main.getInstance().settings.getInt("Masks." + nbt.getString("item_mask") + ".delayToPrize"));
        }
    }

}
