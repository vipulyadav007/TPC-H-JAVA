
public class Region {
    public final int regionKey;
    public final String name;

    public Region(int regionKey, String name) {
        this.regionKey = regionKey;
        this.name = name;
    }

    @Override
    public String toString() {
        return "Region{regionKey=" + regionKey + ", name='" + name + "'}";
    }
}

