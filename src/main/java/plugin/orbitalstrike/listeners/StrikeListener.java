package plugin.orbitalstrike.listeners;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.FishHook;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerFishEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import plugin.orbitalstrike.OrbitalStrike;

public class StrikeListener implements Listener {

    private final OrbitalStrike plugin;

    public StrikeListener(OrbitalStrike plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (event.getView().getTitle().contains("Orbital Strike Control")) {
            event.setCancelled(true);
            if (event.getCurrentItem() == null || event.getCurrentItem().getType() != Material.FISHING_ROD) return;

            Player player = (Player) event.getWhoClicked();
            ItemStack rod = new ItemStack(Material.FISHING_ROD);
            ItemMeta meta = rod.getItemMeta();
            meta.setDisplayName(ChatColor.RED + "" + ChatColor.BOLD + "Targeting Rod");
            meta.setUnbreakable(true);
            rod.setItemMeta(meta);

            player.getInventory().addItem(rod);
            player.closeInventory();
            player.sendMessage(ChatColor.GREEN + "Targeting Rod Received!");
        }
    }

    @EventHandler
    public void onFish(PlayerFishEvent event) {
        Player player = event.getPlayer();
        ItemStack item = player.getInventory().getItemInMainHand();

        if (item.getType() == Material.FISHING_ROD && item.hasItemMeta() && 
            item.getItemMeta().getDisplayName().contains("Targeting Rod")) {

            if (event.getState() == PlayerFishEvent.State.REEL_IN || 
                event.getState() == PlayerFishEvent.State.IN_GROUND) {
                
                FishHook hook = event.getHook();
                if (event.getState() == PlayerFishEvent.State.REEL_IN) {
                    plugin.getStrikeManager().triggerStrike(player, hook.getLocation());
                }
            }
        }
    }
}