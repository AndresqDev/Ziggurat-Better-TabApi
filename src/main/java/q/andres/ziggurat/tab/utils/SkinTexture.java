package q.andres.ziggurat.tab.utils;

public class SkinTexture {
    public String SKIN_VALUE;
    public String SKIN_SIGNATURE;

    public SkinTexture(String skinValue, String skinSig) {
        this.SKIN_VALUE = skinValue;
        this.SKIN_SIGNATURE = skinSig;
    }

    public String toString() {
        return this.SKIN_SIGNATURE + this.SKIN_VALUE;
    }
}

