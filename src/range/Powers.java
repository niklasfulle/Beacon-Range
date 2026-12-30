package range;
import java.util.Map;

public final class Powers {
    public static void add(Map<String,Integer> effects, int tier, String primary, String secondary) {
        if (tier<1 || primary==null) return;
        if (tier!=4) secondary=null;
        effects.merge(primary, primary.equals(secondary)?2:1, Math::max);
        if (secondary!=null && !primary.equals(secondary)) effects.merge(secondary,1,Math::max);
    }
}
