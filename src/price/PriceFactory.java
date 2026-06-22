package price;

import java.math.BigDecimal;
import java.util.HashMap;

public class PriceFactory {
    private static final HashMap<BigDecimal, Price> CACHE = new HashMap<>();

    private static BigDecimal normalize(String s) {
        String t = s.trim().replace("$", "");
        return new BigDecimal(t).setScale(2, java.math.RoundingMode.HALF_UP);
    }

    public static synchronized Price makePrice(String s) {
        BigDecimal key = normalize(s);
        Price p = CACHE.get(key);
        if (p == null) {
            p = new Price(key);
            CACHE.put(key, p);
        }
        return p;
    }

    public static synchronized Price makePrice(long cents) {
        BigDecimal key = new BigDecimal(cents).movePointLeft(2).setScale(2, java.math.RoundingMode.HALF_UP);
        Price p = CACHE.get(key);
        if (p == null) {
            p = new Price(key);
            CACHE.put(key, p);
        }
        return p;
    }
}
