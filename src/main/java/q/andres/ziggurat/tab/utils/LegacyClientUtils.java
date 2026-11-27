package q.andres.ziggurat.tab.utils;

import org.bukkit.ChatColor;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.IntStream;

public class LegacyClientUtils {
    public static ArrayList<String> tabEntrys = LegacyClientUtils.getTabEntrys();
    public static ArrayList<String> teamNames = LegacyClientUtils.getTeamNames();
    private static final Set<String> TAB_ENTRY_NAMES = new HashSet<>(tabEntrys);

    private static ArrayList<String> getTabEntrys() {
        ArrayList<String> list = new ArrayList<>();
        ChatColor[] colors = {ChatColor.RED, ChatColor.GREEN, ChatColor.DARK_RED, ChatColor.DARK_GREEN, ChatColor.BLUE, ChatColor.DARK_BLUE};
        IntStream.rangeClosed(1, 15).forEach(i -> {
            String entry = ChatColor.values()[i].toString();
            for (ChatColor color : colors) list.add(color + entry);
        });
        return list;
    }

    private static ArrayList<String> getTeamNames() {
        ArrayList<String> list = new ArrayList<>();
        IntStream.range(0, 80).forEach(i -> list.add((i < 10 ? "\u00010" : "\u0001") + i));
        return list;
    }

    public static boolean isTabEntry(String name) {
        return TAB_ENTRY_NAMES.contains(name);
    }
}
