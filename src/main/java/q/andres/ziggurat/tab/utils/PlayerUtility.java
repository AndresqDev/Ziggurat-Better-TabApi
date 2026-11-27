package q.andres.ziggurat.tab.utils;

import org.bukkit.entity.Player;
import q.andres.ziggurat.tab.utils.playerversion.PlayerVersion;
import q.andres.ziggurat.tab.utils.playerversion.PlayerVersionHandler;

public class PlayerUtility {
    public static PlayerVersion getPlayerVersion(Player player) {
        return PlayerVersionHandler.version.getPlayerVersion(player);
    }

    public static int getPlayerVersionRaw(Player player) {
        return PlayerVersionHandler.version.getPlayerVersionRaw(player);
    }
}

