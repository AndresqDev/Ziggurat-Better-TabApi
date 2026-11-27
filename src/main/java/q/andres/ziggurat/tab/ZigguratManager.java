package q.andres.ziggurat.tab;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.plugin.java.JavaPlugin;
import q.andres.ziggurat.tab.impl.packet.ProtocolLibTabImpl;
import q.andres.ziggurat.tab.impl.tab.ZigguratClassicImpl;
import q.andres.ziggurat.tab.impl.tab.ZigguratModernImpl;
import q.andres.ziggurat.tab.utils.OthersUtility;
import q.andres.ziggurat.tab.utils.UtilityManager;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Level;

public class ZigguratManager {
    private final JavaPlugin plugin;
    private final ZigguratAdapter adapter;
    private final boolean tabType;
    private final int milliseconds;
    private final Map<UUID, ZigguratModernImpl> tablists = new ConcurrentHashMap<>();
    private final Map<UUID, ZigguratClassicImpl> classicTablists = new ConcurrentHashMap<>();
    private ZigguratThread thread;
    private IZigguratHelper implementation;
    private ZigguratListener listeners;

    public ZigguratManager(JavaPlugin plugin, ZigguratAdapter adapter, boolean tabType, int milliseconds) {
        if (plugin == null) {
            throw new IllegalArgumentException("Ziggurat can not be instantiated without a plugin instance!");
        }
        if (adapter == null) {
            throw new IllegalArgumentException("Ziggurat can not be instantiated without an adapter!");
        }
        this.plugin = plugin;
        this.adapter = adapter;
        this.tabType = tabType;
        this.milliseconds = Math.max(1, milliseconds);
        UtilityManager.init();
        this.registerImplementation();
        this.setup();
    }

    private void registerImplementation() {
        if (Bukkit.getPluginManager().getPlugin("ProtocolLib") == null) {
            throw new IllegalStateException("[Z-Tab] ProtocolLib is required to run Ziggurat");
        }
        this.implementation = new ProtocolLibTabImpl(this);
        this.plugin.getLogger().info("[Z-Tab] Registered Implementation with ProtocolLib");
    }

    private void setup() {
        this.listeners = new ZigguratListener(this);
        this.plugin.getServer().getPluginManager().registerEvents(this.listeners, this.plugin);
        for (Player player : OthersUtility.getOnlinePlayers()) {
            this.create(player);
        }
        this.thread = new ZigguratThread(this);
        this.thread.start();
    }

    void create(Player player) {
        if (this.tabType) {
            this.tablists.put(player.getUniqueId(), new ZigguratModernImpl(player, this));
        } else {
            this.classicTablists.put(player.getUniqueId(), new ZigguratClassicImpl(player, this));
        }
    }

    void remove(Player player) {
        this.tablists.remove(player.getUniqueId());
        this.classicTablists.remove(player.getUniqueId());
    }

    public void disable() {
        if (this.thread != null) {
            this.thread.shutdown();
            this.thread = null;
        }
        if (this.listeners != null) {
            HandlerList.unregisterAll(this.listeners);
            this.listeners = null;
        }
        for (ZigguratModernImpl tab : this.tablists.values()) {
            try {
                tab.cleanup();
            } catch (Exception e) {
                this.plugin.getLogger().log(Level.WARNING, "[Z-Tab] Failed to clean tab of " + tab.getPlayer().getName(), e);
            }
        }
        this.tablists.clear();
        for (ZigguratClassicImpl tab : this.classicTablists.values()) {
            try {
                tab.cleanup();
            } catch (Exception e) {
                this.plugin.getLogger().log(Level.WARNING, "[Z-Tab] Failed to clean tab of " + tab.getPlayer().getName(), e);
            }
        }
        this.classicTablists.clear();
        if (this.implementation != null) {
            this.implementation.cleanup();
            this.implementation = null;
        }
    }

    public JavaPlugin getPlugin() {
        return this.plugin;
    }

    public ZigguratAdapter getAdapter() {
        return this.adapter;
    }

    public boolean getTabType() {
        return this.tabType;
    }

    public int getMS() {
        return this.milliseconds;
    }

    public Map<UUID, ZigguratModernImpl> getTablists() {
        return this.tablists;
    }

    public Map<UUID, ZigguratClassicImpl> getTablistsClassic() {
        return this.classicTablists;
    }

    public IZigguratHelper getImplementation() {
        return this.implementation;
    }

    public boolean isHook() {
        return false;
    }
}
