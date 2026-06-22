import book.BookSide;
import price.Price;

public interface Tradable {
    String getUser();
    String getProduct();
    Price getPrice();
    BookSide getSide();
    int getOriginalVolume();
    int getRemainingVolume();
    int getCancelledVolume();
    int getFilledVolume();
    void setRemainingVolume(int v);
    void setCancelledVolume(int v);
    void setFilledVolume(int v);
    String getId();
    TradableDTO makeTradableDTO();
    default boolean isQuoteSide() { return false; }
}
