public class CurrentMarketSide {
    private final price.Price price;
    private final int volume;

    public CurrentMarketSide(price.Price price, int volume) {
        this.price = price;
        this.volume = volume;
    }
    public price.Price getPrice() { return price; }
    public int getVolume() { return volume; }

    @Override public String toString() {
        return String.format("%sx%d", price, volume);
    }
}
