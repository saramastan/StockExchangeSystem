import book.BookSide;
import price.Price;
import price.PriceFactory;
import java.util.*;

public class ProductBookSide {
    private final BookSide side;
    private final String product;
    private final NavigableMap<Price, List<Tradable>> book;

    public ProductBookSide(String product, BookSide side) {
        this.product = product;
        this.side = side;
        Comparator<Price> cmp = Comparator.naturalOrder();
        if (side == BookSide.BUY) cmp = cmp.reversed();
        this.book = new TreeMap<>(cmp);
    }

    public void add(Tradable t) {
        if (t == null) return;
        if (!product.equals(t.getProduct())) return;
        if (t.getSide() != side) return;

        book.computeIfAbsent(t.getPrice(), k -> new ArrayList<>()).add(t);
        UserManager.getInstance().updateTradable(t.getUser(), new TradableDTO(t));
    }

    public String cancel(String id) {
        return cancel(id, false);
    }

    public String cancel(String id, boolean quiet) {
        for (Iterator<Map.Entry<Price, List<Tradable>>> pit = book.entrySet().iterator(); pit.hasNext();) {
            Map.Entry<Price, List<Tradable>> e = pit.next();
            Iterator<Tradable> it = e.getValue().iterator();
            while (it.hasNext()) {
                Tradable t = it.next();
                if (t.getId().equals(id)) {
                    it.remove();
                    t.setCancelledVolume(t.getRemainingVolume());
                    t.setRemainingVolume(0);
                    UserManager.getInstance().updateTradable(t.getUser(), new TradableDTO(t));
                    String msg = "\tCANCEL: " + fmt(t);
                    if (!quiet) System.out.println(msg);
                    if (e.getValue().isEmpty()) pit.remove();
                    return msg;
                }
            }
            if (e.getValue().isEmpty()) pit.remove();
        }
        return null;
    }

    public List<String> removeQuotesForUser(String user) {
        return removeQuotesForUser(user, false);
    }

    public List<String> removeQuotesForUser(String user, boolean quiet) {
        List<String> cancels = new ArrayList<>();
        for (Iterator<Map.Entry<Price, List<Tradable>>> pit = book.entrySet().iterator(); pit.hasNext();) {
            Map.Entry<Price, List<Tradable>> e = pit.next();
            Iterator<Tradable> it = e.getValue().iterator();
            while (it.hasNext()) {
                Tradable t = it.next();
                if (t.isQuoteSide() && t.getUser().equals(user)) {
                    it.remove();
                    t.setCancelledVolume(t.getRemainingVolume());
                    t.setRemainingVolume(0);
                    UserManager.getInstance().updateTradable(t.getUser(), new TradableDTO(t));
                    String msg = "\tCANCEL: " + fmt(t);
                    if (!quiet) System.out.println(msg);
                    cancels.add(msg);
                }
            }
            if (e.getValue().isEmpty()) pit.remove();
        }
        return cancels;
    }

    public Price topOfBookPrice() {
        if (book.isEmpty()) return PriceFactory.makePrice("0.00");
        return book.firstKey();
    }

    public int topOfBookVolume() {
        if (book.isEmpty()) return 0;
        int vol = 0;
        for (Tradable t : book.firstEntry().getValue()) {
            vol += t.getRemainingVolume();
        }
        return vol;
    }

    boolean isEmpty() { return book.isEmpty(); }
    Price bestPrice() { return book.isEmpty() ? null : book.firstKey(); }
    Tradable peekTopOrder() {
        if (book.isEmpty()) return null;
        List<Tradable> list = book.firstEntry().getValue();
        return list.isEmpty() ? null : list.get(0);
    }
    void removeTopOrderIfEmpty() {
        if (book.isEmpty()) return;
        List<Tradable> list = book.firstEntry().getValue();
        list.removeIf(t -> t.getRemainingVolume() <= 0);
        if (list.isEmpty()) book.pollFirstEntry();
    }

    static String fmt(Tradable t) {
        String rem = String.format("%3d", t.getRemainingVolume());
        String fill = String.format("%3d", t.getFilledVolume());
        String cxl = String.format("%3d", t.getCancelledVolume());
        return t.getUser() + " " + (t.isQuoteSide() ? (t.getSide() == BookSide.BUY ? "BUY" : "SELL") + " side quote" : (t.getSide() == BookSide.BUY ? "BUY" : "SELL") + " side order")
                + " for " + t.getProduct()
                + ": Price: " + t.getPrice()
                + ", Orig Vol: " + t.getOriginalVolume()
                + ", Rem Vol: " + rem
                + ", Fill Vol: " + fill
                + ", Cxl'd Vol: " + cxl
                + ", ID: " + t.getId();
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("Side: ").append(side).append("\n");
        if (book.isEmpty()) {
            sb.append("\t<Empty>\n");
            return sb.toString();
        }
        for (Map.Entry<Price, List<Tradable>> e : book.entrySet()) {
            sb.append("\t").append(e.getKey()).append(":\n");
            for (Tradable t : e.getValue()) {
                sb.append("\t\t").append(t.toString()).append("\n");
            }
        }
        return sb.toString();
    }
}


