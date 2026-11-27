package q.andres.ziggurat.tab.utils.playerversion;

import org.bukkit.Bukkit;
import org.bukkit.plugin.PluginManager;
import q.andres.ziggurat.tab.utils.playerversion.impl.PlayerVersionProtocolLibImpl;

public class PlayerVersionHandler {
    public static IPlayerVersion version;

    public PlayerVersionHandler() {
        this.setup();
    }

    private void setup() {
        PluginManager pluginManager = Bukkit.getServer().getPluginManager();
        if (pluginManager.getPlugin("ProtocolLib") != null) {
            version = new PlayerVersionProtocolLibImpl();
        }
    }
}

