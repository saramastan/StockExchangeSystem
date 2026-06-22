import book.BookSide;
import java.security.InvalidParameterException;
import java.util.HashMap;
import java.util.List;
import java.util.Random;

public class ProductManager {
    private static final ProductManager INSTANCE = new ProductManager();
    private final HashMap<String, ProductBook> books = new HashMap<>();
    private final Random rand = new Random();

    private ProductManager() {}

    public static ProductManager getInstance() {
        return INSTANCE;
    }

    private void validateSymbol(String symbol) {
        if (symbol == null) {
            throw new InvalidParameterException("symbol is null");
        }
        if (!symbol.matches("^[A-Z]{1,5}$")) {
            throw new InvalidParameterException("Invalid symbol: " + symbol);
        }
    }

    public void addProduct(String symbol) {
        validateSymbol(symbol);
        if (books.containsKey(symbol)) {
            return;
        }
        books.put(symbol, new ProductBook(symbol));
    }

    public ProductBook getProductBook(String symbol) {
        ProductBook pb = books.get(symbol);
        if (pb == null) {
            throw new InvalidParameterException("No product for symbol: " + symbol);
        }
        return pb;
    }

    public String getRandomProduct() {
        if (books.isEmpty()) {
            throw new InvalidParameterException("No products exist");
        }
        java.util.List<String> keys = new java.util.ArrayList<>(books.keySet());
        return keys.get(rand.nextInt(keys.size()));
    }

    public TradableDTO addTradable(Tradable t) {
        if (t == null) {
            throw new InvalidParameterException("Tradable is null");
        }
        ProductBook pb = getProductBook(t.getProduct());
        TradableDTO dto = pb.add(t);
        UserManager.getInstance().updateTradable(t.getUser(), new TradableDTO(t));
        return dto;
    }

    public void addQuote(Quote q) {
        if (q == null) {
            throw new InvalidParameterException("Quote is null");
        }
        ProductBook pb = getProductBook(q.getSymbol());

        pb.removeQuotesForUser(q.getUser(), true);

        Tradable buy = q.getQuoteSide(BookSide.BUY);
        Tradable sell = q.getQuoteSide(BookSide.SELL);
        if (buy != null) pb.add(buy);
        if (sell != null) pb.add(sell);
    }

    public List<String> cancelQuote(String symbol, String user) {
        if (symbol == null) {
            throw new InvalidParameterException("symbol is null");
        }
        if (user == null) {
            throw new InvalidParameterException("user is null");
        }
        ProductBook pb = getProductBook(symbol);
        return pb.removeQuotesForUser(user);
    }

    public void cancel(TradableDTO dto) {
        if (dto == null) return;
        ProductBook pb = getProductBook(dto.product());
        pb.cancel(dto.side(), dto.tradableId());
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        for (String k : books.keySet()) {
            sb.append(books.get(k).toString());
        }
        return sb.toString();
    }
}
