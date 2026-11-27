package q.andres.ziggurat.tab.impl.tab;

import org.bukkit.entity.Player;
import q.andres.ziggurat.tab.IZigguratHelper;
import q.andres.ziggurat.tab.ZigguratAdapter;

final class HeaderFooterCache {
    private String header = "";
    private String footer = "";

    void update(IZigguratHelper impl, ZigguratAdapter adapter, Player player) {
        String header = adapter.getHeader(player);
        String footer = adapter.getFooter(player);
        if (header == null) header = "";
        if (footer == null) footer = "";
        if (header.equals(this.header) && footer.equals(this.footer)) return;
        this.header = header;
        this.footer = footer;
        impl.updateHeaderAndFooter(player, header, footer);
    }
}
