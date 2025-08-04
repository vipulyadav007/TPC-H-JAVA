
public class Nation {
    public final int nationKey;
    public final String name;
    public final int regionKey;

    public Nation(int nationKey, String name, int regionKey) {
        this.nationKey = nationKey;
        this.name = name;
        this.regionKey = regionKey;
    }

    @Override
    public String toString() {
        return "Nation{nationKey=" + nationKey + ", name='" + name +
               "', regionKey=" + regionKey + "}";
    }
}

