package goldoffice;

import goldoffice.model.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

class DomainTest {

    private void add(Party party, Direction direction, String amount) {
        party.getAccount().addTransaction(BalanceType.GOLD, direction,
                new BigDecimal(amount), "");
    }

    private Customer newCustomer() {
        return new Customer(1, "Ali", "", "", new Account());
    }

    private Supplier newSupplier() {
        return new Supplier(2, "Omar", "", "", new Account());
    }

    @Test
    void customerBalanceIsDebitMinusCredit() {
        Customer customer = newCustomer();
        add(customer, Direction.DEBIT, "10");
        add(customer, Direction.CREDIT, "4");
        assertEquals(new BigDecimal("6.000"), customer.calculateBalance(BalanceType.GOLD));
    }

    @Test
    void supplierBalanceIsCreditMinusDebit() {
        Supplier supplier = newSupplier();
        add(supplier, Direction.CREDIT, "10");
        add(supplier, Direction.DEBIT, "4");
        assertEquals(new BigDecimal("6.000"), supplier.calculateBalance(BalanceType.GOLD));
    }

    @Test
    void negativeOverpaidBalanceForCustomerAndSupplier() {
        Customer customer = newCustomer();
        add(customer, Direction.CREDIT, "5");
        Supplier supplier = newSupplier();
        add(supplier, Direction.DEBIT, "5");
        assertEquals(new BigDecimal("-5.000"), customer.calculateBalance(BalanceType.GOLD));
        assertEquals(new BigDecimal("-5.000"), supplier.calculateBalance(BalanceType.GOLD));
    }

    @Test
    void idCounterNeverDecreasesAfterDelete() {
        Customer customer = newCustomer();
        add(customer, Direction.DEBIT, "1");
        add(customer, Direction.DEBIT, "2");
        add(customer, Direction.DEBIT, "3");
        customer.getAccount().deleteTransaction(3);
        assertEquals(4, customer.getAccount().getNextTransactionId());
    }

    @Test
    void editTransactionKeepsOriginalDate() {
        Account account = new Account();
        LocalDate oldDate = LocalDate.of(2026, 1, 1);
        account.restoreTransaction(new Transaction(1, oldDate, BalanceType.GOLD,
                Direction.DEBIT, new BigDecimal("5"), ""));
        account.editTransaction(1, BalanceType.GOLD, Direction.CREDIT,
                new BigDecimal("2"), "edited");
        assertEquals(oldDate, account.getTransaction(1).getDate());
    }
}