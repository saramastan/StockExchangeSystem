import java.security.InvalidParameterException;
import java.util.HashMap;
import java.util.Map;

public class User implements CurrentMarketObserver {

    private final String userId;
    private final HashMap<String, TradableDTO> tradables = new HashMap<>();
    private final HashMap<String, CurrentMarketSide[]> currentMarkets = new HashMap<>();

    public User(String userId) {
        this.userId = validateUserId(userId);
    }

    private String validateUserId(String v) {
        if (v == null) {
            throw new InvalidParameterException("User id cannot be null");
        }
        if (!v.matches("^[A-Z]{3}$")) {
            throw new InvalidParameterException("User id must be exactly 3 uppercase letters: " + v);
        }
        return v;
    }

    public String getUserId() {
        return userId;
    }

    public void updateTradable(TradableDTO o) {
        if (o != null) {
            tradables.put(o.tradableId(), o);
        }
    }

    @Override
    public void updateCurrentMarket(String symbol, CurrentMarketSide buySide, CurrentMarketSide sellSide) {
        currentMarkets.put(symbol, new CurrentMarketSide[]{buySide, sellSide});
    }

    public String getCurrentMarkets() {
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, CurrentMarketSide[]> e : currentMarkets.entrySet()) {
            CurrentMarketSide[] sides = e.getValue();
            sb.append(e.getKey()).append("   ")
                    .append(sides[0]).append(" - ").append(sides[1])
                    .append("\n");
        }
        return sb.toString();
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("  User Id: ").append(userId).append("\n");
        for (Map.Entry<String, TradableDTO> e : tradables.entrySet()) {
            sb.append("\t").append(e.getValue()).append("\n");
        }
        return sb.toString();
    }
}

