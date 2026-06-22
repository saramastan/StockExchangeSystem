import java.util.*;

public class CurrentMarketPublisher {
    private static final CurrentMarketPublisher INSTANCE = new CurrentMarketPublisher();
    private final HashMap<String, ArrayList<CurrentMarketObserver>> filters = new HashMap<>();
    private CurrentMarketPublisher() {}
    public static CurrentMarketPublisher getInstance() { return INSTANCE; }

    public synchronized void subscribeCurrentMarket(String symbol, CurrentMarketObserver cmo) {
        filters.computeIfAbsent(symbol, k -> new ArrayList<>()).add(cmo);
    }
    public synchronized void unSubscribeCurrentMarket(String symbol, CurrentMarketObserver cmo) {
        var list = filters.get(symbol);
        if (list != null) list.remove(cmo);
    }
    public void acceptCurrentMarket(String symbol, CurrentMarketSide buy, CurrentMarketSide sell) {
        var list = filters.get(symbol);
        if (list == null) return;
        for (var obs : list) obs.updateCurrentMarket(symbol, buy, sell);
    }
}

