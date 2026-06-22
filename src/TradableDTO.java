import price.Price;
import book.BookSide;

public record TradableDTO(
        String user,
        String product,
        Price price,
        int originalVolume,
        int remainingVolume,
        int cancelledVolume,
        int filledVolume,
        BookSide side,
        String tradableId
) {
    public TradableDTO(Tradable t) {
        this(
                t.getUser(),
                t.getProduct(),
                t.getPrice(),
                t.getOriginalVolume(),
                t.getRemainingVolume(),
                t.getCancelledVolume(),
                t.getFilledVolume(),
                t.getSide(),
                t.getId()
        );
    }

    @Override
    public String toString() {
        return "Product: " + product
                + ", Price: " + price
                + ", OriginalVolume: " + originalVolume
                + ", RemainingVolume: " + remainingVolume
                + ", CancelledVolume: " + cancelledVolume
                + ", FilledVolume: " + filledVolume
                + ", User: " + user
                + ", Side: " + side
                + ", Id: " + tradableId;
    }
}
