package goldoffice.model;
import java.math.BigDecimal;
import java.util.Collection;

public interface BalanceStrategy {
    BigDecimal calculate(Collection<Transaction> transactions, BalanceType type);
}