package goldoffice.model;

import goldoffice.util.MoneyUtil;
import java.math.BigDecimal;
import java.util.Objects;

public final class MoneyAmount {

    private final BalanceType type;
    private final BigDecimal value;

    public MoneyAmount(BalanceType type, BigDecimal rawValue) {
        this.type = Objects.requireNonNull(type, "type must not be null");
        this.value = MoneyUtil.normalizePositive(rawValue, type);
    }

    public BalanceType getType() {
        return type;
    }

    public BigDecimal getValue() {
        return value;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof MoneyAmount)) {
            return false;
        }
        MoneyAmount other = (MoneyAmount) o;
        return type == other.type && value.equals(other.value);
    }

    @Override
    public int hashCode() {
        return Objects.hash(type, value);
    }

    @Override
    public String toString() {
        return type + " " + MoneyUtil.formatAmount(value, type);
    }
}