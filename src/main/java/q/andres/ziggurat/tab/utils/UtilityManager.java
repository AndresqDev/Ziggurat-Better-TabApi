package q.andres.ziggurat.tab.utils;

import q.andres.ziggurat.tab.utils.playerversion.PlayerVersionHandler;

public class UtilityManager {
    private static boolean initiated = false;

    public static void init() {
        if (initiated) return;

        new PlayerVersionHandler();
        initiated = true;
    }
}

