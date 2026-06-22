import price.Price;
import book.BookSide;

public class QuoteSide implements Tradable {
    private final String user;
    private final String product;
    private final Price price;
    private final BookSide side;
    private final int originalVolume;
    private int remainingVolume;
    private int cancelledVolume;
    private int filledVolume;
    private final String id;

    public QuoteSide(String user, String product, Price price, int volume, BookSide side) {
        if (user == null || user.isEmpty()) throw new IllegalArgumentException("Bad user");
        if (product == null || product.isEmpty()) throw new IllegalArgumentException("Bad product");
        if (price == null) throw new IllegalArgumentException("Bad price");
        if (volume < 0) throw new IllegalArgumentException("Bad volume");
        if (side == null) throw new IllegalArgumentException("Bad side");
        this.user = user;
        this.product = product;
        this.price = price;
        this.side = side;
        this.originalVolume = volume;
        this.remainingVolume = volume;
        this.cancelledVolume = 0;
        this.filledVolume = 0;
        this.id = user + product + price.toString() + System.nanoTime();
    }

    @Override public boolean isQuoteSide() { return true; }
    @Override public String getUser() { return user; }
    @Override public String getProduct() { return product; }
    @Override public Price getPrice() { return price; }
    @Override public BookSide getSide() { return side; }
    @Override public int getOriginalVolume() { return originalVolume; }
    @Override public int getRemainingVolume() { return remainingVolume; }
    @Override public int getCancelledVolume() { return cancelledVolume; }
    @Override public int getFilledVolume() { return filledVolume; }
    @Override public void setRemainingVolume(int v) { remainingVolume = Math.max(v, 0); }
    @Override public void setCancelledVolume(int v) { cancelledVolume = Math.max(v, 0); }
    @Override public void setFilledVolume(int v) { filledVolume = Math.max(v, 0); }
    @Override public String getId() { return id; }
    @Override public TradableDTO makeTradableDTO() { return new TradableDTO(this); }

    @Override
    public String toString() {
        return user + " " + side + " side quote for " + product + ": " + price +
                ", Orig Vol: " + originalVolume +
                ", Rem Vol: " + remainingVolume +
                ", Fill Vol: " + filledVolume +
                ", CXL Vol: " + cancelledVolume +
                ", ID: " + id;
    }
}
