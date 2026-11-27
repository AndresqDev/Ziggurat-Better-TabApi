package q.andres.ziggurat.tab.impl.tab;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scoreboard.Team;
import q.andres.ziggurat.tab.IZigguratHelper;
import q.andres.ziggurat.tab.ZigguratAdapter;
import q.andres.ziggurat.tab.ZigguratCommons;
import q.andres.ziggurat.tab.ZigguratManager;
import q.andres.ziggurat.tab.impl.packet.ProtocolLibTabImpl;
import q.andres.ziggurat.tab.utils.*;
import q.andres.ziggurat.tab.utils.playerversion.PlayerVersion;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class ZigguratModernImpl {
    private static final int SLOTS_PER_COLUMN = 20;

    private final Player player;
    private final Set<TabEntry> currentEntries = ConcurrentHashMap.newKeySet();
    private final TabEntry[][] entries = new TabEntry[TabColumn.values().length][SLOTS_PER_COLUMN + 1];
    private final ZigguratManager zigguratManager;
    private final ZigguratAdapter adapter;
    private final IZigguratHelper impl;
    private final HeaderFooterCache headerFooter = new HeaderFooterCache();
    private final boolean legacy;
    private Scoreboard scoreboard;
    private boolean ownsScoreboard;

    public ZigguratModernImpl(Player player, ZigguratManager zigguratManager) {
        this.player = player;
        this.zigguratManager = zigguratManager;
        this.adapter = this.zigguratManager.getAdapter();
        this.impl = this.zigguratManager.getImplementation();
        this.legacy = PlayerUtility.getPlayerVersion(player) == PlayerVersion.v1_7;
        Scoreboard current = player.getScoreboard();
        this.ownsScoreboard = !zigguratManager.isHook() && current == mainScoreboard();
        this.scoreboard = this.ownsScoreboard ? Objects.requireNonNull(Bukkit.getScoreboardManager()).getNewScoreboard() : current;
        player.setScoreboard(this.scoreboard);
        this.setup();
    }

    public static String[] splitStrings(String text) {
        String suffix;
        if (text.length() <= 16) {
            return new String[]{text, ""};
        }
        String prefix = text.substring(0, 16);
        if (prefix.charAt(15) == '§' || prefix.charAt(15) == '&') {
            prefix = prefix.substring(0, 15);
            suffix = text.substring(15);
        } else if (prefix.charAt(14) == '§' || prefix.charAt(14) == '&') {
            prefix = prefix.substring(0, 14);
            suffix = text.substring(14);
        } else {
            suffix = ChatColor.getLastColors(prefix) + text.substring(16);
        }
        if (suffix.length() > 16) {
            suffix = suffix.substring(0, 16);
        }
        return new String[]{prefix, suffix};
    }

    private static Scoreboard mainScoreboard() {
        return Objects.requireNonNull(Bukkit.getScoreboardManager()).getMainScoreboard();
    }

    private static String teamName(TabEntry tabEntry) {
        return LegacyClientUtils.teamNames.get(tabEntry.getRawSlot() - 1);
    }

    private void setup() {
        if (!this.legacy) {
            this.headerFooter.update(this.impl, this.adapter, this.player);
        }
        int possibleSlots = this.legacy ? 60 : 80;
        for (int i = 1; i <= possibleSlots; ++i) {
            TabColumn tabColumn = TabColumn.getFromSlot(this.player, i);
            if (tabColumn == null) continue;
            TabEntry tabEntry = this.impl.createFakePlayer(this, LegacyClientUtils.tabEntrys.get(i - 1), tabColumn, tabColumn.getNumb(this.player, i), i);
            this.entries[tabColumn.ordinal()][tabEntry.getSlot()] = tabEntry;
            this.currentEntries.add(tabEntry);
        }
        this.registerTeams();
    }

    private void registerTeams() {
        for (TabEntry tabEntry : this.currentEntries) {
            Team team = this.scoreboard.getTeam(teamName(tabEntry));
            if (team != null) {
                team.unregister();
            }
            team = this.scoreboard.registerNewTeam(teamName(tabEntry));
            team.addEntry(tabEntry.getId());
            if (this.legacy) {
                String[] parts = splitStrings(tabEntry.getText());
                team.setPrefix(parts[0]);
                team.setSuffix(parts[1]);
            }
        }
    }

    private void ensureScoreboard() {
        if (this.zigguratManager.isHook()) return;
        Scoreboard current = this.player.getScoreboard();
        if (current == this.scoreboard) return;
        if (current == mainScoreboard()) {
            this.player.setScoreboard(this.scoreboard);
            return;
        }
        this.scoreboard = current;
        this.ownsScoreboard = false;
        this.registerTeams();
        Team players = ZigguratCommons.getPlayersTeam(current);
        for (Player online : OthersUtility.getOnlinePlayers()) {
            if (current.getEntryTeam(online.getName()) == null) {
                players.addEntry(online.getName());
            }
        }
    }

    public void cleanup() {
        Plugin protocolLib = Bukkit.getPluginManager().getPlugin("ProtocolLib");
        boolean sendPackets = !(this.impl instanceof ProtocolLibTabImpl) || (protocolLib != null && protocolLib.isEnabled());
        for (TabEntry tabEntry : this.currentEntries) {
            Team team = this.scoreboard.getTeam(teamName(tabEntry));
            if (team != null) {
                team.unregister();
            }
            if (sendPackets) {
                this.impl.destroyFakePlayer(this, tabEntry, null);
            }
        }
        this.currentEntries.clear();
        if (this.ownsScoreboard && this.player.getScoreboard() == this.scoreboard) {
            this.player.setScoreboard(mainScoreboard());
        }
    }

    public void update() {
        this.ensureScoreboard();
        if (!this.legacy) {
            this.headerFooter.update(this.impl, this.adapter, this.player);
        }
        Set<TabEntry> untouched = new HashSet<>(this.currentEntries);
        Set<BufferedTabObject> slots = this.adapter.getSlots(this.player);
        if (slots != null) {
            for (BufferedTabObject tabObject : slots) {
                if (tabObject == null) continue;
                TabEntry tabEntry = this.getEntry(tabObject.getColumn(), tabObject.getSlot());
                if (tabEntry == null || !untouched.remove(tabEntry)) continue;
                this.updateTabEntry(tabEntry, this.adapter.parsePlaceholders(tabObject.getText(), this.player), tabObject.getSkinTexture(), tabObject.getPing());
            }
        }
        for (TabEntry tabEntry : untouched) {
            this.updateTabEntry(tabEntry, "", ZigguratCommons.defaultTexture, null);
        }
    }

    private void updateTabEntry(TabEntry tabEntry, String text, SkinTexture skinTexture, Integer ping) {
        if (!this.legacy) {
            SkinTexture texture = skinTexture == null ? ZigguratCommons.defaultTexture : skinTexture;
            if (!texture.equals(tabEntry.getTexture())) {
                this.impl.updateFakeSkin(this, tabEntry, texture);
            }
        }
        String name = text == null ? "" : text;
        if (!name.equals(tabEntry.getText())) {
            this.impl.updateFakeName(this, tabEntry, name);
        }
        int latency = ping == null ? -1 : ping;
        if (tabEntry.getLatency() != latency) {
            this.impl.updateFakeLatency(this, tabEntry, latency);
        }
    }

    public TabEntry getEntry(TabColumn column, Integer slot) {
        if (column == null || slot == null || slot < 1 || slot > SLOTS_PER_COLUMN) return null;
        return this.entries[column.ordinal()][slot];
    }

    public Player getPlayer() {
        return this.player;
    }

    public boolean isLegacy() {
        return this.legacy;
    }

    public Set<TabEntry> getCurrentEntries() {
        return this.currentEntries;
    }

    public ZigguratManager getZiggurat() {
        return this.zigguratManager;
    }
}
