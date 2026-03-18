package plugin.orbitalstrike;

import org.bukkit.plugin.java.JavaPlugin;
import plugin.orbitalstrike.commands.StrikeCommand;
import plugin.orbitalstrike.listeners.StrikeListener;
import plugin.orbitalstrike.manager.StrikeManager;

public class OrbitalStrike extends JavaPlugin {

    private static OrbitalStrike instance;
    private StrikeManager strikeManager;

    @Override
    public void onEnable() {
        instance = this;
        saveDefaultConfig();

        this.strikeManager = new StrikeManager(this);

        getCommand("orbitalstrike").setExecutor(new StrikeCommand(this));
        getServer().getPluginManager().registerEvents(new StrikeListener(this), this);

        getLogger().info("OrbitalStrike System Enabled!");
    }

    public static OrbitalStrike getInstance() {
        return instance;
    }

    public StrikeManager getStrikeManager() {
        return strikeManager;
    }
}