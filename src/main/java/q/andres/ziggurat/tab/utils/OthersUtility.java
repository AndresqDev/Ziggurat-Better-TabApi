package q.andres.ziggurat.tab.utils;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import q.andres.ziggurat.tab.ZigguratAdapter;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class OthersUtility {
    public static List<Player> getOnlinePlayers() {
        return new ArrayList<>(Bukkit.getServer().getOnlinePlayers());
    }

    public static Set<BufferedTabObject> parseAllPlaceholders(ZigguratAdapter adapter, Set<BufferedTabObject> objects, Player player) {
        return objects.stream().peek(object -> object.setText(adapter.parsePlaceholders(object.getText(), player))).collect(Collectors.toSet());
    }
}

