package q.andres.ziggurat.tab.utils;

import java.util.Objects;

public class SkinTexture {
    public String SKIN_VALUE;
    public String SKIN_SIGNATURE;

    public SkinTexture(String skinValue, String skinSig) {
        this.SKIN_VALUE = skinValue;
        this.SKIN_SIGNATURE = skinSig;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof SkinTexture)) return false;
        SkinTexture other = (SkinTexture) o;
        return Objects.equals(this.SKIN_VALUE, other.SKIN_VALUE) && Objects.equals(this.SKIN_SIGNATURE, other.SKIN_SIGNATURE);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.SKIN_VALUE, this.SKIN_SIGNATURE);
    }

    public String toString() {
        return this.SKIN_SIGNATURE + this.SKIN_VALUE;
    }
}
