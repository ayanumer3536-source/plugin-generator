package plugin.orbitalstrike.manager;

import net.md_5.bungee.api.ChatMessageType;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.*;
import org.bukkit.entity.Player;
import org.bukkit.entity.TNTPrimed;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;
import plugin.orbitalstrike.OrbitalStrike;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class StrikeManager {

    private final OrbitalStrike plugin;
    private final Map<UUID, Integer> uses = new HashMap<>();
    private final Map<UUID, Long> cooldowns = new HashMap<>();

    public StrikeManager(OrbitalStrike plugin) {
        this.plugin = plugin;
    }

    public void triggerStrike(Player player, Location target) {
        UUID uuid = player.getUniqueId();
        int maxUses = plugin.getConfig().getInt("max_uses");
        int currentUses = uses.getOrDefault(uuid, 0);

        if (currentUses >= maxUses) {
            player.spigot().sendMessage(ChatMessageType.ACTION_BAR, new TextComponent(ChatColor.RED + "No uses remaining!"));
            return;
        }

        long cooldownTime = plugin.getConfig().getInt("cooldown_seconds") * 1000L;
        if (cooldowns.containsKey(uuid) && System.currentTimeMillis() - cooldowns.get(uuid) < cooldownTime) {
            player.sendMessage(ChatColor.RED + "Orbital Strike is on cooldown!");
            return;
        }

        uses.put(uuid, currentUses + 1);
        cooldowns.put(uuid, System.currentTimeMillis());
        
        int remaining = maxUses - (currentUses + 1);
        player.spigot().sendMessage(ChatMessageType.ACTION_BAR, new TextComponent(ChatColor.YELLOW + "Uses left: " + remaining));

        executeStrikeSequence(player, target);
    }

    private void executeStrikeSequence(Player player, Location target) {
        World world = target.getWorld();
        int tntCount = plugin.getConfig().getInt("tnt_count");
        int height = plugin.getConfig().getInt("tnt_height");
        boolean blockDamage = plugin.getConfig().getBoolean("disable_block_damage", false);

        // Visual Beam
        world.playSound(target, Sound.ENTITY_WITHER_SPAWN, 2f, 1f);
        world.playSound(target, Sound.ENTITY_LIGHTNING_BOLT_THUNDER, 2f, 0.5f);

        new BukkitRunnable() {
            int count = 0;
            final Vector direction = player.getLocation().getDirection().setY(0).normalize();

            @Override
            public void run() {
                if (count >= tntCount) {
                    this.cancel();
                    return;
                }

                // Spawn in a line
                Location spawnLoc = target.clone().add(direction.clone().multiply(count * 0.5));
                spawnLoc.setY(target.getY() + height);

                // Visual particles
                world.spawnParticle(Particle.REDSTONE, spawnLoc, 10, 0.2, 50, 0.2, new Particle.DustOptions(Color.RED, 2));
                
                TNTPrimed tnt = world.spawn(spawnLoc, TNTPrimed.class);
                tnt.setFuseTicks(40);
                
                if (count % 5 == 0) {
                    world.playSound(spawnLoc, Sound.ENTITY_TNT_PRIMED, 1f, 1f);
                }

                count++;
            }
        }.runTaskTimer(plugin, 0L, 1L);
    }
}