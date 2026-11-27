# Ziggurat+ TabApi

Packet-based tab list API for Spigot/Paper. It renders a fully custom 80-slot tab (4 columns × 20 rows) per player using fake entries, with per-slot text, ping and skin, plus header and footer. A lightweight "classic" mode that only changes each player's list name is also available.

## Features

- **Delta updates.** Every slot keeps a cache of its text, ping and skin, and only values that changed are sent. An idle tab sends no packets, however short the update interval is.
- **Skin changes in one step.** Changing a slot's skin re-adds the entry with its current text and ping, so nothing has to be resent afterwards.
- **Dedicated update thread.** Updates run on the `Ziggurat-Tab` daemon thread at an interval you set in milliseconds. If one player's tab fails, the error is logged once and the other players keep updating. `disable()` stops the thread cleanly on every Java version.
- **Per-player header and footer.** They are resent only when the content changes.
- **Coexists with other scoreboards.** Ziggurat creates its own scoreboard only for players who are on the main scoreboard. If another plugin later assigns its own scoreboard, Ziggurat moves its sorting teams into it instead of overriding it, and players already in a team there are not moved.
- **Multi-version clients.** 1.7 clients get a 60-slot layout built from team prefixes and suffixes. 1.8+ clients get 80 slots with skins. 1.16+ clients get JSON chat components, with hex colors on 1.16+ servers.
- **Small footprint.** The only runtime dependency is ProtocolLib.

## Compatibility

| | Supported |
|---|---|
| Server | Spigot / Paper and forks, **1.8.8 – 1.19.2** |
| Java | 8 or newer |
| ProtocolLib | Required (API 4.7.0). Use the build that matches your server version. |
| Clients | 1.7 and newer (through ViaVersion / ViaRewind / ProtocolSupport when the client version differs from the server) |

Servers on 1.19.3 and newer are not supported, because those versions split the player info packet into separate update and remove packets.

What each client version gets:

| Client | Slots | Skins | Header / footer | Slot text |
|---|---|---|---|---|
| 1.7 | 60 (3 × 20) | No | No | Up to 32 characters including color codes (16 prefix + 16 suffix) |
| 1.8 – 1.15 | 80 (4 × 20) | Yes | Yes | Legacy `§` colors |
| 1.16+ | 80 (4 × 20) | Yes | Yes | Legacy `§` colors; hex colors when the server is 1.16+ |

## Installation

Build and install the library into your local Maven repository:

```bash
git clone https://github.com/AndresqDev/Ziggurat-Better-TabApi.git
cd Ziggurat-Better-TabApi
mvn install
```

Add it to your plugin's `pom.xml`, and add ProtocolLib as `provided`:

```xml
<dependencies>
    <dependency>
        <groupId>q.andres</groupId>
        <artifactId>zigguratManager</artifactId>
        <version>1.2.1-STABLE</version>
    </dependency>
    <dependency>
        <groupId>com.comphenix.protocol</groupId>
        <artifactId>ProtocolLib</artifactId>
        <version>4.7.0</version>
        <scope>provided</scope>
    </dependency>
</dependencies>
```

Shade it into your plugin jar and relocate it, so it doesn't clash with other plugins that bundle it:

```xml
<plugin>
    <groupId>org.apache.maven.plugins</groupId>
    <artifactId>maven-shade-plugin</artifactId>
    <version>3.2.4</version>
    <executions>
        <execution>
            <phase>package</phase>
            <goals>
                <goal>shade</goal>
            </goals>
            <configuration>
                <relocations>
                    <relocation>
                        <pattern>q.andres.ziggurat</pattern>
                        <shadedPattern>your.plugin.libs.ziggurat</shadedPattern>
                    </relocation>
                </relocations>
            </configuration>
        </execution>
    </executions>
</plugin>
```

Declare ProtocolLib as a dependency in `plugin.yml`:

```yaml
depend: [ProtocolLib]
```

## Quick start

### 1. Implement the adapter

```java
public class MyTab implements ZigguratAdapter {

    @Override
    public Set<BufferedTabObject> getSlots(Player player) {
        Set<BufferedTabObject> slots = new HashSet<>();
        slots.add(new BufferedTabObject().column(TabColumn.LEFT).slot(1).text("§6§lMY SERVER"));
        slots.add(new BufferedTabObject().column(TabColumn.LEFT).slot(3).text("§7Name: §f%player%").ping(0));
        slots.add(new BufferedTabObject().column(TabColumn.MIDDLE).slot(1).text("§eOnline: §f" + Bukkit.getOnlinePlayers().size()));
        return slots;
    }

    @Override
    public String getClassicSlot(Player player) {
        return "§a%player%";
    }

    @Override
    public String parsePlaceholders(String text, Player player) {
        return text.replace("%player%", player.getName());
    }

    @Override
    public String getHeader() {
        return "§6§lMY SERVER";
    }

    @Override
    public String getFooter() {
        return "§7play.myserver.net";
    }
}
```

### 2. Start and stop it from your plugin

```java
public class MyPlugin extends JavaPlugin {
    private ZigguratManager tab;

    @Override
    public void onEnable() {
        this.tab = new ZigguratManager(this, new MyTab(), true, 50);
    }

    @Override
    public void onDisable() {
        if (this.tab != null) this.tab.disable();
    }
}
```

Constructor: `ZigguratManager(JavaPlugin plugin, ZigguratAdapter adapter, boolean tabType, int milliseconds)`

| Parameter | Description |
|---|---|
| `plugin` | Your plugin instance. Must not be null. |
| `adapter` | Your `ZigguratAdapter`. Must not be null. |
| `tabType` | `true` = custom 80-slot tab (modern), `false` = classic mode |
| `milliseconds` | Interval between updates (minimum 1). `50` is one server tick. |

Players who are already online when the manager is created get their tab right away; players who join later get it on join. The constructor throws `IllegalStateException` if ProtocolLib is not installed.

## Layout

The tab is addressed by column (`TabColumn`) and row (`slot`, 1–20).

```
 LEFT        MIDDLE      RIGHT       FAR_RIGHT
 slot 1      slot 1      slot 1      slot 1
 slot 2      slot 2      slot 2      slot 2
 ...         ...         ...         ...
 slot 20     slot 20     slot 20     slot 20
```

`FAR_RIGHT` is not shown to 1.7 clients. Any slot that `getSlots()` doesn't return is shown empty, and returning `null` or an empty set clears the whole tab.

## Slots

`BufferedTabObject` is a builder:

| Method | Default | Description |
|---|---|---|
| `column(TabColumn)` | `LEFT` | Column |
| `slot(int)` | `1` | Row, 1–20 |
| `text(String)` | `""` | Text. `parsePlaceholders` is applied to it before it is sent. |
| `ping(Integer)` | `-1` | Latency in ms. The client draws the signal bars from it; a negative value shows the no-connection icon. |
| `skin(SkinTexture)` | default skin | Head shown next to the entry (1.8+ clients) |

Text uses `§` color codes. Translate `&` codes yourself with `ChatColor.translateAlternateColorCodes('&', text)`. On 1.16+ servers, 1.16+ clients also get hex colors written in Bungee's legacy format (`§x§r§r§g§g§b§b`).

Each column and slot should be returned at most once. If it appears more than once, only one of the objects is used.

## Header and footer

`getHeader()` and `getFooter()` are global. To make them per player, override the `Player` variants (by default they call the global ones):

```java
@Override
public String getHeader(Player player) {
    return "§6Welcome, §f" + player.getName();
}
```

If both return `null`, Ziggurat doesn't send a header or footer. The values are re-read on every update but sent only when they change. 1.7 clients don't support header or footer.

## Skins

A `SkinTexture` holds a signed Mojang texture: the base64 `value` and its `signature`.

```java
SkinTexture skin = new SkinTexture(value, signature);
slots.add(new BufferedTabObject().column(TabColumn.LEFT).slot(1).text("Steve").skin(skin));
```

You can get both values from Mojang's session server (`https://sessionserver.mojang.com/session/minecraft/profile/<uuid>?unsigned=false`) or from a skin service such as MineSkin. `ZigguratCommons.defaultTexture` is the skin used for empty slots.

## Static layouts with `TabObject` (optional)

For layouts built once, `TabObject` and `ObjectUtility` let you declare columns as lists and pick heads by key:

```java
public class StaffTab implements ZigguratAdapter {
    private final List<TabObject> left = new ArrayList<>();
    private final List<TabObject> middle = new ArrayList<>();
    private final List<TabObject> right = new ArrayList<>();
    private final List<TabObject> farRight = new ArrayList<>();

    public StaffTab() {
        List<TabObject> heads = Arrays.asList(
                new TabObject("%OWNER%", ownerValue, ownerSignature),
                new TabObject("%ADMIN%", adminValue, adminSignature));

        left.add(new TabObject(TabColumn.LEFT, "§cOwner", "%OWNER%", 1, 0, heads));
        left.add(new TabObject(TabColumn.LEFT, "§bAdmin", "%ADMIN%", 2, 0, heads));
        left.add(new TabObject(TabColumn.LEFT, "§7%player%", "%none%", 4, 0, heads));
    }

    @Override
    public Set<BufferedTabObject> getSlots(Player player) {
        return ObjectUtility.buildFromSections(left, middle, right, farRight);
    }

    // getClassicSlot, parsePlaceholders, getHeader, getFooter ...
}
```

Arguments: column, text, head key, slot, ping, heads. If no head in the list matches the key, the default skin is used.

## Classic mode

With `tabType = false`, Ziggurat doesn't create fake entries, change scoreboards or register packet listeners. On each update it sets the player's list name to `parsePlaceholders(getClassicSlot(player), player)` if it changed, and updates the header and footer. `disable()` restores the default list names.

## Threading

All adapter methods (`getSlots`, `parsePlaceholders`, `getClassicSlot`, `getHeader`, `getFooter`) run on the `Ziggurat-Tab` thread, not on the server's main thread. Keep them fast, and read data that is safe to access from another thread, such as caches or concurrent collections.

An exception thrown while updating one player is logged once, and the other players are not affected. The error is logged again only if it happens again after that player's tab has updated successfully.

## Scoreboards

In modern mode each tab needs sorting teams on the player's scoreboard:

- If the player is on the main scoreboard, Ziggurat gives them their own scoreboard.
- If the player already has a custom scoreboard, Ziggurat adds its teams to it.
- If another plugin later assigns a different non-main scoreboard, Ziggurat moves into it. If the player is put back on the main scoreboard, Ziggurat restores its own.

Real players are placed in a dedicated sorting team, so they are listed after the 80 fake entries and stay hidden. Players who already belong to a team on an adopted scoreboard keep that team.

## Lifecycle

`disable()`:

1. Stops the update thread and waits up to one second for it to finish.
2. Unregisters the Bukkit listeners.
3. Removes the fake entries and Ziggurat's teams.
4. Moves players back to the main scoreboard, but only if Ziggurat created their scoreboard.
5. Restores list names (classic mode).
6. Removes the ProtocolLib packet listeners.

Call it from your plugin's `onDisable()`.
