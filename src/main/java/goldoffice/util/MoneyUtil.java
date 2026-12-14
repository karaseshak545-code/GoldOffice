package goldoffice.util;

import goldoffice.exception.InvalidAmountException;
import goldoffice.model.BalanceType;
import java.math.BigDecimal;
import java.math.RoundingMode;

public final class MoneyUtil {

    private MoneyUtil() {
    }

    public static BigDecimal zero(BalanceType type) {
        return scale(BigDecimal.ZERO, type);
    }

    public static BigDecimal scale(BigDecimal value, BalanceType type) {
        return value.setScale(type.getScale(), RoundingMode.HALF_UP);
    }

    public static BigDecimal normalizePositive(BigDecimal raw, BalanceType type) {
        BigDecimal scaled = scale(raw, type);
        if (scaled.signum() <= 0) {
            throw new InvalidAmountException("Invalid amount, transaction rejected");
        }
        return scaled;
    }

    public static String formatAmount(BigDecimal value, BalanceType type) {
        return scale(value, type).toPlainString();
    }

    public static String formatBalance(BigDecimal value, BalanceType type) {
        String text = formatAmount(value, type);
        if (value.signum() < 0) {
            return text + " (overpaid)";
        }
        return text;
    }

    public static String formatSignedTotal(BigDecimal value, BalanceType type) {
        return formatAmount(value, type);
    }
}