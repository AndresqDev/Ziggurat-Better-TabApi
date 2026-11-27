package q.andres.ziggurat.tab.utils.playerversion.impl;

import org.bukkit.entity.Player;
import q.andres.ziggurat.tab.utils.playerversion.IPlayerVersion;
import q.andres.ziggurat.tab.utils.playerversion.PlayerVersion;

import static q.andres.ziggurat.tab.impl.packet.ProtocolLibTabImpl.pm;

public class PlayerVersionProtocolLibImpl implements IPlayerVersion {
    @Override
    public PlayerVersion getPlayerVersion(Player player) {
        return PlayerVersion.getVersionFromRaw(pm.getProtocolVersion(player));
    }

    @Override
    public int getPlayerVersionRaw(Player player) {
        return pm.getProtocolVersion(player);
    }
}

