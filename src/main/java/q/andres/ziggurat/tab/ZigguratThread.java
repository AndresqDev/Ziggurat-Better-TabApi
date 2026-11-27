package q.andres.ziggurat.tab;

import q.andres.ziggurat.tab.impl.tab.ZigguratClassicImpl;
import q.andres.ziggurat.tab.impl.tab.ZigguratModernImpl;

public class ZigguratThread extends Thread {
    private final ZigguratManager zigguratManager;

    public ZigguratThread(ZigguratManager zigguratManager) {
        this.zigguratManager = zigguratManager;
        this.start();
    }

    @SuppressWarnings("all")
    @Override
    public void run() {
        while (true) {
            try {
                if (this.zigguratManager.getTabType())
                    this.zigguratManager.getTablists().values().forEach(ZigguratModernImpl::update);
                else this.zigguratManager.getTablistsClassic().values().forEach(ZigguratClassicImpl::update);
                ZigguratThread.sleep(this.zigguratManager.getMS());
                continue;
            } catch (InterruptedException e) {
                e.printStackTrace();
                continue;
            }
        }
    }
}

