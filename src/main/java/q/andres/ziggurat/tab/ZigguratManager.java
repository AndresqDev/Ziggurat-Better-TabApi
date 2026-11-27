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

public class ZigguratManager {
    private final JavaPlugin plugin;
    private final ZigguratAdapter adapter;
    private final boolean tabType;
    private final int miliseconds;
    private final Map<UUID, ZigguratModernImpl> tablists;
    private final Map<UUID, ZigguratClassicImpl> classicTablists;
    private ZigguratThread thread;
    private IZigguratHelper implementation;
    private ZigguratListener listeners;

    public ZigguratManager(JavaPlugin plugin, ZigguratAdapter adapter, boolean tabType, int miliseconds) {
        if (plugin == null) {
            throw new RuntimeException("Ziggurat can not be instantiated without a plugin instance!");
        }
        this.plugin = plugin;
        this.adapter = adapter;
        this.tabType = tabType;
        this.miliseconds = miliseconds;
        this.tablists = new ConcurrentHashMap<>();
        this.classicTablists = new ConcurrentHashMap<>();
        UtilityManager.init();
        this.registerImplementation();
        this.setup();
    }

    private void registerImplementation() {
        if (Bukkit.getPluginManager().getPlugin("ProtocolLib") != null) {
            this.implementation = new ProtocolLibTabImpl(this);
            this.plugin.getLogger().info("[Z-Tab] Registered Implementation with ProtocolLib");
            return;
        }
        this.plugin.getLogger().info("[Z-Tab] Unable to register Ziggurat with a proper implementation");
    }

    @SuppressWarnings("deprecation")
    private void setup() {
        this.listeners = new ZigguratListener(this);
        this.plugin.getServer().getPluginManager().registerEvents(this.listeners, this.plugin);
        if (this.thread != null) {
            this.thread.stop();
            this.thread = null;
        }
        for (Player player : OthersUtility.getOnlinePlayers()) {
            if (this.getTablists().containsKey(player.getUniqueId())) continue;
            this.getTablists().put(player.getUniqueId(), new ZigguratModernImpl(player, this));
        }
        this.thread = new ZigguratThread(this);
    }

    @SuppressWarnings("deprecation")
    public void disable() {
        if (this.thread != null) {
            this.thread.stop();
            this.thread = null;
        }
        if (this.listeners != null) {
            HandlerList.unregisterAll(this.listeners);
            this.listeners = null;
        }
        for (UUID uuid : this.getTablists().keySet()) {
            this.getTablists().get(uuid).cleanup();
        }
        this.getTablists().clear();
        this.implementation = null;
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
        return this.miliseconds;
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

