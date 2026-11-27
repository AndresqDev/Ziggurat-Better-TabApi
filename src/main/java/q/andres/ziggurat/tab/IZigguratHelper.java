package q.andres.ziggurat.tab;

import q.andres.ziggurat.tab.impl.tab.ZigguratClassicImpl;
import q.andres.ziggurat.tab.impl.tab.ZigguratModernImpl;
import q.andres.ziggurat.tab.utils.SkinTexture;
import q.andres.ziggurat.tab.utils.TabColumn;
import q.andres.ziggurat.tab.utils.TabEntry;

public interface IZigguratHelper {
    TabEntry createFakePlayer(ZigguratModernImpl var1, String var2, TabColumn var3, Integer var4, Integer var5);

    void updateFakeName(ZigguratModernImpl var1, TabEntry var2, String var3);

    void updateFakeLatency(ZigguratModernImpl var1, TabEntry var2, Integer var3);

    void updateFakeSkin(ZigguratModernImpl var1, TabEntry var2, SkinTexture var3);

    void updateHeaderAndFooter(ZigguratModernImpl var1, String var2, String var3);

    void destroyFakePlayer(ZigguratModernImpl var1, TabEntry var2, String var3);

    void cleanup();

    void updateHeaderAndFooter(ZigguratClassicImpl zigguratTablist, String header, String footer);
}

