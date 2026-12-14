package goldoffice;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import goldoffice.exception.InvalidAmountException;
import goldoffice.model.BalanceType;
import goldoffice.util.MoneyUtil;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class MoneyTest {

    @Test
    void halfUpRoundingForGoldAndMaking() {
        assertEquals(new BigDecimal("1.235"),
                MoneyUtil.scale(new BigDecimal("1.2345"), BalanceType.GOLD));
        assertEquals(new BigDecimal("10.13"),
                MoneyUtil.scale(new BigDecimal("10.125"), BalanceType.MAKING));
    }

    @Test
    void rejectsAmountsThatRoundToZeroOrLess() {
        assertThrows(InvalidAmountException.class,
                () -> MoneyUtil.normalizePositive(new BigDecimal("0.0004"), BalanceType.GOLD));
        assertThrows(InvalidAmountException.class,
                () -> MoneyUtil.normalizePositive(new BigDecimal("0.004"), BalanceType.MAKING));
        assertThrows(InvalidAmountException.class,
                () -> MoneyUtil.normalizePositive(new BigDecimal("0"), BalanceType.GOLD));
        assertThrows(InvalidAmountException.class,
                () -> MoneyUtil.normalizePositive(new BigDecimal("-5"), BalanceType.MAKING));
    }
}