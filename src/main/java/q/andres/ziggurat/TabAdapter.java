package q.andres.ziggurat;

import org.bukkit.entity.Player;
import q.andres.ziggurat.tab.ZigguratAdapter;
import q.andres.ziggurat.tab.utils.BufferedTabObject;
import q.andres.ziggurat.tab.utils.ObjectUtility;
import q.andres.ziggurat.tab.utils.TabColumn;
import q.andres.ziggurat.tab.utils.TabObject;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class TabAdapter implements ZigguratAdapter {
    private final List<TabObject> left = new ArrayList<>();
    private final List<TabObject> middle = new ArrayList<>();
    private final List<TabObject> right = new ArrayList<>();
    private final List<TabObject> farRight = new ArrayList<>();

    public TabAdapter() {
        List<TabObject> heads = new ArrayList<>();
        heads.add(new TabObject(
                "%CUSTOM_HEAD%",
                "ewogICJ0aW1lc3RhbXAiIDogMTY3NjE3NDk1OTA3MCwKICAicHJvZmlsZUlkIiA6ICI4YmM3MjdlYThjZjA0YWUzYTI4MDVhY2YzNjRjMmQyNCIsCiAgInByb2ZpbGVOYW1lIiA6ICJub3RpbnZlbnRpdmUiLAogICJzaWduYXR1cmVSZXF1aXJlZCIgOiB0cnVlLAogICJ0ZXh0dXJlcyIgOiB7CiAgICAiU0tJTiIgOiB7CiAgICAgICJ1cmwiIDogImh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNzJhODM4NWQ1Zjk2MWRhMmIxMWI0YWQwNDQyZTE3ODE2MWI2OGI1YTA0NTQxMDAwZDNlZGE1OTVmZGVlMGNlZCIsCiAgICAgICJtZXRhZGF0YSIgOiB7CiAgICAgICAgIm1vZGVsIiA6ICJzbGltIgogICAgICB9CiAgICB9CiAgfQp9",
                "sbYUCDUuP/eY/0b3P0vgvqI94/BzB+XJ9pX4mbDARrUjNXFuo7AK6ooHG+0K4nQ9hL/qUmMvIl6HpSOdzWZq+Gnc+wO9VIXI+ak7fbcz3IOujFly3gm54g99vKZZt02p3RcDKUAmQxMbfpPiF+tTVVIlHApL0ZZa/7DhE9P0xeFBLL/gynZZQ9hf0U/mWaUeIinw5wmklFwjMnv3SgagLSdxI31+AvBaa1NkCyXwtdGnaxNRqNtzRXTRih6ztCOguaRbo+MY98pOvPdTdN3IX7YTVc1uIUoZHJ4uVzgPH7cwTJGohkPJAYf3TaYqUVS6wwEdqdSuAULZRitb7dsS6rrFnYiblnZ62m/WGlY8DvBQ+BSXodh+4cybXuLJjZXTYbd8bByjNYmXeNNSKSOejBcc5ZVWSyZ2vixKV6YP5KWI4ilzk/GwlCWvWf2MF0QovTGNUmVld2kbaLkr72gIJiyaP5wA//AWHV/uJH+/MQb34m8W+78owbQKconD5dzW9p2v4PMRsgbT2qRC7jtIeus8rapDT0joApn0bbaT6jKglP6KRCl8/+QDewFiVqFGo8mUDVjUCsW7UXUWB9nC6R9kIy9HdVSDcYvDwlP5sVXRp5anmXwMkva8NUz2rgSn7TnincVAUbz5dFAd4tuFWgVCzQu7aUz5aklilLFtsH8="));
        this.left.add(new TabObject(TabColumn.LEFT, "%player%", "%CUSTOM_HEAD%", 1, 50, heads));
        this.middle.add(new TabObject(TabColumn.MIDDLE, "text", "%none%", 1, -1, heads));
        this.right.add(new TabObject(TabColumn.RIGHT, "text", "%none%", 1, -1, heads));
        this.farRight.add(new TabObject(TabColumn.FAR_RIGHT, "text", "%none%", 1, -1, heads));
    }


    @Override
    public Set<BufferedTabObject> getSlots(Player player) {
        return ObjectUtility.buildFromSections(this.left, this.middle, this.right, this.farRight);
    }

    @Override
    public String getClassicSlot(Player player) {
        return "%player%  -   User";
    }

    @Override
    public String parsePlaceholders(String var1, Player player) {
        return var1.replace("%player%", player.getName());
    }

    @Override
    public String getHeader() {
        return "Header";
    }

    @Override
    public String getFooter() {
        return "Footer";
    }
}
