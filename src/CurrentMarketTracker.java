import price.Price;
import price.PriceFactory;

public class CurrentMarketTracker {
    private static final CurrentMarketTracker INSTANCE = new CurrentMarketTracker();
    private CurrentMarketTracker() {}
    public static CurrentMarketTracker getInstance() { return INSTANCE; }

    public void updateMarket(String symbol, Price buyPrice, int buyVol, Price sellPrice, int sellVol) {
        Price width;
        if (buyPrice == null || sellPrice == null || buyVol <= 0 || sellVol <= 0) {
            width = PriceFactory.makePrice("0.00");
        } else {
            var diff = sellPrice.asBigDecimal().subtract(buyPrice.asBigDecimal());
            if (diff.signum() < 0) diff = diff.negate();
            width = PriceFactory.makePrice(diff.toPlainString());
        }

        CurrentMarketSide buy = new CurrentMarketSide(
                buyPrice == null ? PriceFactory.makePrice("0.00") : buyPrice,
                buyVol <= 0 ? 0 : buyVol
        );

        CurrentMarketSide sell = new CurrentMarketSide(
                sellPrice == null ? PriceFactory.makePrice("0.00") : sellPrice,
                sellVol <= 0 ? 0 : sellVol
        );

        System.out.println("*********** Current Market ***********");
        System.out.printf("* %s   %s - %s [%s]%n", symbol, buy, sell, width);
        System.out.println("**************************************");

        CurrentMarketPublisher.getInstance().acceptCurrentMarket(symbol, buy, sell);
    }
}
