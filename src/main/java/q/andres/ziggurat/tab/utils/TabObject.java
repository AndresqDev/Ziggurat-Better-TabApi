package q.andres.ziggurat.tab.utils;

import q.andres.ziggurat.tab.ZigguratCommons;

import java.util.List;
import java.util.Objects;

public class TabObject {
    private final String text;
    private TabColumn column;
    private String placeholder;
    private SkinTexture head;
    private int slot;
    private int ping;
    private String value;
    private String signature;

    public TabObject(TabColumn column, String text, String placeholder, int slot, int ping, List<TabObject> heads) {
        this.column = column;
        this.text = text;
        this.placeholder = placeholder;
        this.slot = slot;
        this.ping = ping;
        this.value = ZigguratCommons.defaultTexture.SKIN_VALUE;
        this.signature = ZigguratCommons.defaultTexture.SKIN_SIGNATURE;
        this.head = ZigguratCommons.defaultTexture;
        if (heads == null) return;
        for (TabObject candidate : heads) {
            if (candidate == null || !Objects.equals(candidate.getText(), this.placeholder)) continue;
            this.value = candidate.getValue();
            this.signature = candidate.getSignature();
            this.head = new SkinTexture(this.value, this.signature);
            break;
        }
    }

    public TabObject(String text, String value, String signature) {
        this.text = text;
        this.value = value;
        this.signature = signature;
    }

    public TabColumn getColumn() {
        return this.column;
    }

    public String getText() {
        return this.text;
    }

    public SkinTexture getHead() {
        return this.head;
    }

    public int getSlot() {
        return this.slot;
    }

    public int getPing() {
        return this.ping;
    }

    public String getValue() {
        return this.value;
    }

    public String getSignature() {
        return this.signature;
    }
}
