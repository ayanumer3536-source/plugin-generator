package plugin.orbitalstrike.commands;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import plugin.orbitalstrike.OrbitalStrike;
import org.bukkit.ChatColor;

import java.util.ArrayList;
import java.util.List;

public class StrikeCommand implements CommandExecutor {

    private final OrbitalStrike plugin;

    public StrikeCommand(OrbitalStrike plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) return true;
        Player player = (Player) sender;

        if (!player.hasPermission("orbitalstrike.use")) {
            player.sendMessage(ChatColor.RED + "No permission!");
            return true;
        }

        openGUI(player);
        return true;
    }

    private void openGUI(Player player) {
        Inventory inv = Bukkit.createInventory(null, 27, ChatColor.RED + "Orbital Strike Control");

        ItemStack filler = new ItemStack(Material.RED_STAINED_GLASS_PANE);
        ItemMeta fillerMeta = filler.getItemMeta();
        fillerMeta.setDisplayName(" ");
        filler.setItemMeta(fillerMeta);

        for (int i = 0; i < 27; i++) inv.setItem(i, filler);

        ItemStack rod = new ItemStack(Material.FISHING_ROD);
        ItemMeta rodMeta = rod.getItemMeta();
        rodMeta.setDisplayName(ChatColor.GOLD + "Targeting Rod");
        List<String> lore = new ArrayList<>();
        lore.add(ChatColor.GRAY + "Use this to call orbital strike");
        lore.add(ChatColor.GRAY + "Max Uses: " + plugin.getConfig().getInt("max_uses"));
        rodMeta.setLore(lore);
        rod.setItemMeta(rodMeta);

        inv.setItem(13, rod);
        player.openInventory(inv);
    }
}