package q.andres.ziggurat.tab.impl.packet;

import com.comphenix.protocol.PacketType;
import com.comphenix.protocol.ProtocolLibrary;
import com.comphenix.protocol.ProtocolManager;
import com.comphenix.protocol.events.ListenerPriority;
import com.comphenix.protocol.events.PacketAdapter;
import com.comphenix.protocol.events.PacketContainer;
import com.comphenix.protocol.events.PacketEvent;
import com.comphenix.protocol.utility.MinecraftVersion;
import com.comphenix.protocol.wrappers.*;
import net.md_5.bungee.api.chat.TextComponent;
import net.md_5.bungee.chat.ComponentSerializer;
import org.bukkit.entity.Player;
import org.bukkit.scoreboard.Team;
import q.andres.ziggurat.tab.IZigguratHelper;
import q.andres.ziggurat.tab.ZigguratCommons;
import q.andres.ziggurat.tab.ZigguratManager;
import q.andres.ziggurat.tab.impl.tab.ZigguratModernImpl;
import q.andres.ziggurat.tab.utils.*;

import java.lang.reflect.InvocationTargetException;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.logging.Level;
import java.util.logging.Logger;

public class ProtocolLibTabImpl implements IZigguratHelper {
    private static final int JSON_CHAT_PROTOCOL = 735;
    private static final int TEAM_REMOVE_PLAYERS = 4;
    private static final int TEAM_ADD_PLAYERS = 3;

    private final ProtocolManager protocolManager;
    private final Logger logger;
    private final int teamModeIndex;
    private PacketAdapter teamListener;
    private PacketAdapter infoListener;

    public ProtocolLibTabImpl(final ZigguratManager zigguratManager) {
        this.protocolManager = ProtocolLibrary.getProtocolManager();
        this.logger = zigguratManager.getPlugin().getLogger();
        this.teamModeIndex = this.protocolManager.getMinecraftVersion().isAtLeast(MinecraftVersion.AQUATIC_UPDATE) ? 0 : 1;
        if (!zigguratManager.getTabType()) {
            return;
        }
        this.teamListener = new PacketAdapter(zigguratManager.getPlugin(), ListenerPriority.MONITOR, PacketType.Play.Server.SCOREBOARD_TEAM) {
            @Override
            public void onPacketSending(PacketEvent event) {
                try {
                    PacketContainer packet = event.getPacket();
                    if (packet.getIntegers().read(teamModeIndex) != TEAM_REMOVE_PLAYERS) return;
                    if (ZigguratCommons.PLAYERS_TEAM.equals(packet.getStrings().read(0))) return;
                    packet.getIntegers().write(teamModeIndex, TEAM_ADD_PLAYERS);
                    packet.getStrings().write(0, ZigguratCommons.PLAYERS_TEAM);
                } catch (Exception e) {
                    logger.log(Level.WARNING, "[Z-Tab] Failed to process team packet", e);
                }
            }
        };
        this.infoListener = new PacketAdapter(zigguratManager.getPlugin(), PacketType.Play.Server.PLAYER_INFO) {
            @Override
            public void onPacketSending(PacketEvent event) {
                try {
                    PacketContainer packet = event.getPacket();
                    if (packet.getPlayerInfoAction().read(0) != EnumWrappers.PlayerInfoAction.ADD_PLAYER) return;
                    List<PlayerInfoData> data = packet.getPlayerInfoDataLists().read(0);
                    if (data == null) return;
                    Team team = null;
                    for (PlayerInfoData playerInfoData : data) {
                        if (playerInfoData == null || playerInfoData.getProfile() == null) continue;
                        String name = playerInfoData.getProfile().getName();
                        if (name == null || LegacyClientUtils.isTabEntry(name)) continue;
                        if (team == null) team = ZigguratCommons.getPlayersTeam(event.getPlayer().getScoreboard());
                        if (!team.hasEntry(name)) team.addEntry(name);
                    }
                } catch (Exception e) {
                    logger.log(Level.WARNING, "[Z-Tab] Failed to process player info packet", e);
                }
            }
        };
        this.protocolManager.addPacketListener(this.teamListener);
        this.protocolManager.addPacketListener(this.infoListener);
    }

    @Override
    public void cleanup() {
        if (this.infoListener != null) {
            this.protocolManager.removePacketListener(this.infoListener);
            this.infoListener = null;
        }
        if (this.teamListener != null) {
            this.protocolManager.removePacketListener(this.teamListener);
            this.teamListener = null;
        }
    }

    @Override
    public TabEntry createFakePlayer(ZigguratModernImpl zigguratTablist, String string, TabColumn column, Integer slot, Integer rawSlot) {
        UUID uuid = UUID.randomUUID();
        boolean legacy = zigguratTablist.isLegacy();
        WrappedGameProfile profile = new WrappedGameProfile(uuid, string);
        if (!legacy) {
            profile.getProperties().put("textures", texture(ZigguratCommons.defaultTexture));
        }
        this.sendInfo(zigguratTablist.getPlayer(), EnumWrappers.PlayerInfoAction.ADD_PLAYER, new PlayerInfoData(profile, 1, EnumWrappers.NativeGameMode.SURVIVAL, WrappedChatComponent.fromText(legacy ? string : "")));
        return new TabEntry(string, uuid, "", ZigguratCommons.defaultTexture, column, slot, rawSlot, 1);
    }

    @Override
    public void destroyFakePlayer(ZigguratModernImpl zigguratTablist, TabEntry tabEntry, String customName) {
        WrappedGameProfile profile = new WrappedGameProfile(tabEntry.getUuid(), tabEntry.getId());
        this.sendInfo(zigguratTablist.getPlayer(), EnumWrappers.PlayerInfoAction.REMOVE_PLAYER, new PlayerInfoData(profile, 1, EnumWrappers.NativeGameMode.SURVIVAL, WrappedChatComponent.fromText(zigguratTablist.isLegacy() ? tabEntry.getId() : "")));
    }

    @Override
    public void updateFakeName(ZigguratModernImpl zigguratTablist, TabEntry tabEntry, String text) {
        Player player = zigguratTablist.getPlayer();
        if (zigguratTablist.isLegacy()) {
            String[] parts = ZigguratModernImpl.splitStrings(text);
            String teamName = LegacyClientUtils.teamNames.get(tabEntry.getRawSlot() - 1);
            Team team = player.getScoreboard().getTeam(teamName);
            if (team == null) {
                team = player.getScoreboard().registerNewTeam(teamName);
                team.addEntry(tabEntry.getId());
            }
            if (!parts[0].equals(team.getPrefix())) team.setPrefix(parts[0]);
            if (!parts[1].equals(team.getSuffix())) team.setSuffix(parts[1]);
        } else {
            WrappedGameProfile profile = new WrappedGameProfile(tabEntry.getUuid(), tabEntry.getId());
            this.sendInfo(player, EnumWrappers.PlayerInfoAction.UPDATE_DISPLAY_NAME, new PlayerInfoData(profile, 1, EnumWrappers.NativeGameMode.SURVIVAL, this.component(player, text)));
        }
        tabEntry.setText(text);
    }

    @Override
    public void updateFakeLatency(ZigguratModernImpl zigguratTablist, TabEntry tabEntry, Integer latency) {
        WrappedGameProfile profile = new WrappedGameProfile(tabEntry.getUuid(), tabEntry.getId());
        this.sendInfo(zigguratTablist.getPlayer(), EnumWrappers.PlayerInfoAction.UPDATE_LATENCY, new PlayerInfoData(profile, latency, EnumWrappers.NativeGameMode.SURVIVAL, WrappedChatComponent.fromText(tabEntry.getText())));
        tabEntry.setLatency(latency);
    }

    @Override
    public void updateFakeSkin(ZigguratModernImpl zigguratTablist, TabEntry tabEntry, SkinTexture skinTexture) {
        Player player = zigguratTablist.getPlayer();
        WrappedGameProfile profile = new WrappedGameProfile(tabEntry.getUuid(), tabEntry.getId());
        profile.getProperties().put("textures", texture(skinTexture));
        PlayerInfoData playerInfoData = new PlayerInfoData(profile, tabEntry.getLatency(), EnumWrappers.NativeGameMode.SURVIVAL, this.component(player, tabEntry.getText()));
        this.sendInfo(player, EnumWrappers.PlayerInfoAction.REMOVE_PLAYER, playerInfoData);
        this.sendInfo(player, EnumWrappers.PlayerInfoAction.ADD_PLAYER, playerInfoData);
        tabEntry.setTexture(skinTexture);
    }

    @Override
    public void updateHeaderAndFooter(Player player, String header, String footer) {
        PacketContainer packet = this.protocolManager.createPacket(PacketType.Play.Server.PLAYER_LIST_HEADER_FOOTER);
        packet.getChatComponents().write(0, this.component(player, header));
        packet.getChatComponents().write(1, this.component(player, footer));
        this.send(player, packet);
    }

    private WrappedChatComponent component(Player player, String text) {
        if (PlayerUtility.getPlayerVersionRaw(player) < JSON_CHAT_PROTOCOL) {
            return WrappedChatComponent.fromText(text);
        }
        return WrappedChatComponent.fromJson(ComponentSerializer.toString(TextComponent.fromLegacyText(text)));
    }

    private static WrappedSignedProperty texture(SkinTexture skinTexture) {
        return new WrappedSignedProperty("textures", skinTexture.SKIN_VALUE, skinTexture.SKIN_SIGNATURE);
    }

    private void sendInfo(Player player, EnumWrappers.PlayerInfoAction action, PlayerInfoData playerInfoData) {
        PacketContainer packet = this.protocolManager.createPacket(PacketType.Play.Server.PLAYER_INFO);
        packet.getPlayerInfoAction().write(0, action);
        packet.getPlayerInfoDataLists().write(0, Collections.singletonList(playerInfoData));
        this.send(player, packet);
    }

    private void send(Player player, PacketContainer packet) {
        try {
            this.protocolManager.sendServerPacket(player, packet);
        } catch (InvocationTargetException e) {
            this.logger.log(Level.WARNING, "[Z-Tab] Failed to send packet to " + player.getName(), e);
        }
    }
}
