package q.andres.ziggurat.tab;

import org.bukkit.entity.Player;
import q.andres.ziggurat.tab.utils.BufferedTabObject;

import java.util.Set;

public interface ZigguratAdapter {
    Set<BufferedTabObject> getSlots(Player var1);

    String getClassicSlot(Player var1);

    String parsePlaceholders(String var1, Player player);

    String getFooter();

    String getHeader();

    default String getHeader(Player player) {
        return this.getHeader();
    }

    default String getFooter(Player player) {
        return this.getFooter();
    }
}
