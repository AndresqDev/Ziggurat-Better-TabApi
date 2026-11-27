package q.andres.ziggurat.tab;

import org.bukkit.entity.Player;
import q.andres.ziggurat.tab.impl.tab.ZigguratClassicImpl;
import q.andres.ziggurat.tab.impl.tab.ZigguratModernImpl;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import java.util.logging.Level;

public class ZigguratThread extends Thread {
    private final ZigguratManager zigguratManager;
    private final Set<UUID> failing = new HashSet<>();
    private volatile boolean running = true;

    public ZigguratThread(ZigguratManager zigguratManager) {
        super("Ziggurat-Tab");
        this.zigguratManager = zigguratManager;
        this.setDaemon(true);
    }

    @Override
    public void run() {
        while (this.running) {
            if (this.zigguratManager.getTabType()) {
                for (ZigguratModernImpl tab : this.zigguratManager.getTablists().values()) {
                    try {
                        tab.update();
                        this.recovered(tab.getPlayer());
                    } catch (Exception e) {
                        this.report(tab.getPlayer(), e);
                    }
                }
            } else {
                for (ZigguratClassicImpl tab : this.zigguratManager.getTablistsClassic().values()) {
                    try {
                        tab.update();
                        this.recovered(tab.getPlayer());
                    } catch (Exception e) {
                        this.report(tab.getPlayer(), e);
                    }
                }
            }
            try {
                Thread.sleep(this.zigguratManager.getMS());
            } catch (InterruptedException e) {
                return;
            }
        }
    }

    public void shutdown() {
        this.running = false;
        this.interrupt();
        try {
            this.join(1000L);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private void recovered(Player player) {
        if (!this.failing.isEmpty()) this.failing.remove(player.getUniqueId());
    }

    private void report(Player player, Exception e) {
        if (!this.failing.add(player.getUniqueId())) return;
        this.zigguratManager.getPlugin().getLogger().log(Level.WARNING, "[Z-Tab] Failed to update tab of " + player.getName(), e);
    }
}
