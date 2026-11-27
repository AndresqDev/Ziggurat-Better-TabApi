package q.andres.ziggurat.tab;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import q.andres.ziggurat.tab.impl.tab.ZigguratClassicImpl;
import q.andres.ziggurat.tab.impl.tab.ZigguratModernImpl;

public class ZigguratListener implements Listener {
    private final ZigguratManager instance;

    public ZigguratListener(ZigguratManager instance) {
        this.instance = instance;
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onJoin(PlayerJoinEvent event) {
        final Player player = event.getPlayer();

        if (this.instance.getTabType())
            this.instance.getTablists().put(player.getUniqueId(), new ZigguratModernImpl(player, this.instance));
        else
            this.instance.getTablistsClassic().put(player.getUniqueId(), new ZigguratClassicImpl(player, this.instance));
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onQuit(PlayerQuitEvent event) {
        final Player player = event.getPlayer();
        if (this.instance.getTabType())
            this.instance.getTablists().remove(player.getUniqueId());
        else
            this.instance.getTablistsClassic().remove(player.getUniqueId());
    }
}

