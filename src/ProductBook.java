import price.Price;
import book.BookSide;
import java.util.*;

public class ProductBook {
    private final String product;
    private final ProductBookSide buySide;
    private final ProductBookSide sellSide;

    public ProductBook(String product) {
        if (product == null || product.isEmpty()) throw new IllegalArgumentException("Bad symbol");
        this.product = product;
        this.buySide = new ProductBookSide(product, BookSide.BUY);
        this.sellSide = new ProductBookSide(product, BookSide.SELL);
    }

    public TradableDTO add(Tradable t) {
        if (t == null) throw new IllegalArgumentException("null tradable");
        if (!product.equals(t.getProduct())) throw new IllegalArgumentException("bad product");

        if (t.getSide() == BookSide.BUY) {
            buySide.add(t);
        } else {
            sellSide.add(t);
        }
        cross();
        updateMarket();
        return t.makeTradableDTO();
    }

    public void add(Quote q) {
        if (q == null) throw new IllegalArgumentException("null quote");
        if (!product.equals(q.getSymbol())) throw new IllegalArgumentException("bad product");

        updateMarket();

        buySide.add(q.getQuoteSide(BookSide.BUY));
        updateMarket();

        removeQuotesForUser(q.getUser(), true);
        sellSide.add(q.getQuoteSide(BookSide.SELL));
        cross();
        updateMarket();
    }

    public String cancel(BookSide side, String id) {
        if (id == null) return null;
        String result = (side == BookSide.BUY ? buySide : sellSide).cancel(id); // prints
        updateMarket();
        return result;
    }

    public List<String> removeQuotesForUser(String user) {
        return removeQuotesForUser(user, false);
    }

    public List<String> removeQuotesForUser(String user, boolean quiet) {
        if (user == null) return Collections.emptyList();
        List<String> res = new ArrayList<>();
        res.addAll(buySide.removeQuotesForUser(user, quiet));
        res.addAll(sellSide.removeQuotesForUser(user, quiet));
        updateMarket();
        return res;
    }

    public String getTopOfBookString(BookSide side) {
        ProductBookSide s = (side == BookSide.BUY ? buySide : sellSide);
        Price p = s.topOfBookPrice();
        int v = s.topOfBookVolume();
        if (p == null) return "<Empty>";
        return p + " x " + v;
    }

    private void cross() {
        while (!buySide.isEmpty() && !sellSide.isEmpty()) {
            Price bp = buySide.bestPrice();
            Price sp = sellSide.bestPrice();
            if (bp == null || sp == null) break;
            if (bp.asBigDecimal().compareTo(sp.asBigDecimal()) < 0) break;

            Tradable buy = buySide.peekTopOrder();
            Tradable sell = sellSide.peekTopOrder();
            if (buy == null || sell == null) break;

            int qty = Math.min(buy.getRemainingVolume(), sell.getRemainingVolume());

            buy.setFilledVolume(buy.getFilledVolume() + qty);
            buy.setRemainingVolume(buy.getRemainingVolume() - qty);
            sell.setFilledVolume(sell.getFilledVolume() + qty);
            sell.setRemainingVolume(sell.getRemainingVolume() - qty);

            boolean buyFull  = buy.getRemainingVolume()  == 0;
            boolean sellFull = sell.getRemainingVolume() == 0;
            String buyStatus  = buyFull ? "FULL FILL" : "PARTIAL FILL";
            String sellStatus = sellFull ? "FULL FILL" : "PARTIAL FILL";

            String buyType  = buy.isQuoteSide()  ? "quote" : "order";
            String sellType = sell.isQuoteSide() ? "quote" : "order";

            System.out.println("\t" + buyStatus + ": " + buy.getUser() + " BUY side " + buyType +
                    " for " + product + ": Price: " + buy.getPrice() +
                    ", Orig Vol: " + buy.getOriginalVolume() +
                    ", Rem Vol: " + String.format("%3d", buy.getRemainingVolume()) +
                    ", Fill Vol: " + String.format("%3d", buy.getFilledVolume()) +
                    ", Cxl'd Vol: " + String.format("%3d", buy.getCancelledVolume()) +
                    ", ID: " + buy.getId());

            System.out.println("\t" + sellStatus + ": " + sell.getUser() + " SELL side " + sellType +
                    " for " + product + ": Price: " + sell.getPrice() +
                    ", Orig Vol: " + sell.getOriginalVolume() +
                    ", Rem Vol: " + String.format("%3d", sell.getRemainingVolume()) +
                    ", Fill Vol: " + String.format("%3d", sell.getFilledVolume()) +
                    ", Cxl'd Vol: " + String.format("%3d", sell.getCancelledVolume()) +
                    ", ID: " + sell.getId());

            UserManager.getInstance().updateTradable(buy.getUser(),  new TradableDTO(buy));
            UserManager.getInstance().updateTradable(sell.getUser(), new TradableDTO(sell));

            buySide.removeTopOrderIfEmpty();
            sellSide.removeTopOrderIfEmpty();
        }
    }

    private void updateMarket() {
        Price buyP  = buySide.topOfBookPrice();
        int   buyV  = (buyP == null) ? 0 : buySide.topOfBookVolume();

        Price sellP = sellSide.topOfBookPrice();
        int   sellV = (sellP == null) ? 0 : sellSide.topOfBookVolume();

        CurrentMarketTracker.getInstance().updateMarket(product, buyP, buyV, sellP, sellV);
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("--------------------------------------------\n");
        sb.append("Product Book: ").append(product).append("\n");
        sb.append(buySide.toString());
        sb.append(sellSide.toString());
        sb.append("--------------------------------------------");
        return sb.toString();
    }
}

