package price;

import java.math.BigDecimal;
import java.util.Objects;

public final class Price implements Comparable<Price> {
    private final BigDecimal value;

    Price(BigDecimal v) {
        this.value = v;
    }

    public BigDecimal asBigDecimal() {
        return value;
    }

    @Override
    public String toString() {
        return "$" + value.setScale(2, java.math.RoundingMode.HALF_UP).toPlainString();
    }

    @Override
    public int compareTo(Price other) {
        return this.value.compareTo(other.value);
    }

    @Override
    public int hashCode() {
        return Objects.hash(value);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Price)) return false;
        Price other = (Price) o;
        return value.compareTo(other.value) == 0;
    }
}