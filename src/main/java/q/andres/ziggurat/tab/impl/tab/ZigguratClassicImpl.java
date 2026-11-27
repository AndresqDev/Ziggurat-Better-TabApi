package q.andres.ziggurat.tab.impl.tab;

import org.bukkit.entity.Player;
import q.andres.ziggurat.tab.ZigguratAdapter;
import q.andres.ziggurat.tab.ZigguratManager;
import q.andres.ziggurat.tab.utils.PlayerUtility;
import q.andres.ziggurat.tab.utils.playerversion.PlayerVersion;

public class ZigguratClassicImpl {
    private final Player player;
    private final ZigguratManager zigguratManager;
    private final ZigguratAdapter adapter;

    public ZigguratClassicImpl(Player player, ZigguratManager zigguratManager) {
        this.player = player;
        this.zigguratManager = zigguratManager;
        this.adapter = this.zigguratManager.getAdapter();
        this.setup();
    }

    private void setup() {
        if (PlayerUtility.getPlayerVersion(this.player) != PlayerVersion.v1_7 && (this.zigguratManager.getAdapter().getHeader() != null || this.zigguratManager.getAdapter().getFooter() != null)) {
            String header = this.zigguratManager.getAdapter().getHeader() == null ? "" : this.zigguratManager.getAdapter().getHeader();
            String footer = this.zigguratManager.getAdapter().getFooter() == null ? "" : this.zigguratManager.getAdapter().getFooter();
            this.zigguratManager.getImplementation().updateHeaderAndFooter(this, header, footer);
        }
        this.update();
    }

    public void update() {
        this.player.setPlayerListName(this.adapter.parsePlaceholders(this.adapter.getClassicSlot(this.player), this.player));
    }

    public Player getPlayer() {
        return this.player;
    }
}
