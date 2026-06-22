import book.BookSide;
import price.Price;

public class Quote {
    private final String symbol;
    private final String user;
    private final QuoteSide buySide;
    private final QuoteSide sellSide;

    public Quote(String productSymbol, Price buyPrice, int buyVolume,
                 Price sellPrice, int sellVolume, String user) {
        if (productSymbol == null || productSymbol.isEmpty()) throw new IllegalArgumentException("Bad symbol");
        if (user == null || user.isEmpty()) throw new IllegalArgumentException("Bad user");
        this.symbol = productSymbol;
        this.user = user;
        this.buySide = new QuoteSide(user, productSymbol, buyPrice, buyVolume, BookSide.BUY);
        this.sellSide = new QuoteSide(user, productSymbol, sellPrice, sellVolume, BookSide.SELL);
    }

    public String getSymbol() { return symbol; }
    public String getUser() { return user; }
    public QuoteSide getQuoteSide(BookSide side) { return side == BookSide.BUY ? buySide : sellSide; }

    @Override
    public String toString() {
        return "Quote " + user + " for " + symbol + " [BUY: " + buySide.getPrice() + " x " + buySide.getOriginalVolume() +
                ", SELL: " + sellSide.getPrice() + " x " + sellSide.getOriginalVolume() + "]";
    }
}
