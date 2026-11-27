package q.andres.ziggurat.tab.utils.playerversion.impl;

import com.comphenix.protocol.ProtocolLibrary;
import org.bukkit.entity.Player;
import q.andres.ziggurat.tab.utils.playerversion.IPlayerVersion;
import q.andres.ziggurat.tab.utils.playerversion.PlayerVersion;

public class PlayerVersionProtocolLibImpl implements IPlayerVersion {
    @Override
    public PlayerVersion getPlayerVersion(Player player) {
        return PlayerVersion.getVersionFromRaw(this.getPlayerVersionRaw(player));
    }

    @Override
    public int getPlayerVersionRaw(Player player) {
        return ProtocolLibrary.getProtocolManager().getProtocolVersion(player);
    }
}
