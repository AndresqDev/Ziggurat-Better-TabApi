package q.andres.ziggurat.tab.impl.tab;

import org.bukkit.entity.Player;
import q.andres.ziggurat.tab.ZigguratAdapter;
import q.andres.ziggurat.tab.ZigguratManager;
import q.andres.ziggurat.tab.utils.PlayerUtility;
import q.andres.ziggurat.tab.utils.playerversion.PlayerVersion;

import java.util.Objects;

public class ZigguratClassicImpl {
    private final Player player;
    private final ZigguratManager zigguratManager;
    private final ZigguratAdapter adapter;
    private final HeaderFooterCache headerFooter = new HeaderFooterCache();
    private final boolean legacy;
    private String listName;

    public ZigguratClassicImpl(Player player, ZigguratManager zigguratManager) {
        this.player = player;
        this.zigguratManager = zigguratManager;
        this.adapter = this.zigguratManager.getAdapter();
        this.legacy = PlayerUtility.getPlayerVersion(player) == PlayerVersion.v1_7;
        this.update();
    }

    public void update() {
        if (!this.legacy) {
            this.headerFooter.update(this.zigguratManager.getImplementation(), this.adapter, this.player);
        }
        String name = this.adapter.parsePlaceholders(this.adapter.getClassicSlot(this.player), this.player);
        if (Objects.equals(name, this.listName)) return;
        this.listName = name;
        this.player.setPlayerListName(name);
    }

    public void cleanup() {
        this.player.setPlayerListName(null);
    }

    public Player getPlayer() {
        return this.player;
    }
}
