
package goldoffice;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import goldoffice.exception.InvalidAmountException;
import goldoffice.exception.TransactionNotFoundException;
import goldoffice.model.BalanceType;
import goldoffice.model.Direction;
import goldoffice.model.Party;
import goldoffice.model.PartyType;
import goldoffice.model.Transaction;
import goldoffice.repository.PartyRepository;
import goldoffice.service.GoldOfficeService;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class GoldOfficeServiceTest {
private static class InMemoryPartyRepository implements PartyRepository {
        private List<Party> stored = new ArrayList<>();
        private int saveCount = 0;
        @Override
        public List<Party> loadAll() {
            return new ArrayList<>(stored);
        }
        @Override
        public void saveAll(List<Party> parties) {
            stored = new ArrayList<>(parties);
            saveCount++;
        }
    }
    private InMemoryPartyRepository repository;
    private GoldOfficeService service;
    @BeforeEach
    void setUp() {
        repository = new InMemoryPartyRepository();
        service = new GoldOfficeService(repository);
    }
       private static BigDecimal bd(String value) {
        return new BigDecimal(value);
    }
   @Test
    void addPartyForCustomerAndSupplierAssignsIncreasingIdsAndPersists() {
        Party customer = service.addParty(PartyType.CUSTOMER, "Khaled", "0100", "Cairo");
        Party supplier = service.addParty(PartyType.SUPPLIER, "Mahmoud", "0111", "Luxor");
        assertEquals(1, customer.getId());
        assertEquals(2, supplier.getId());
        assertEquals(2, repository.saveCount);
        assertEquals(2, repository.stored.size());
    }
   @Test
    void addPartyRejectsEmptyName() {
        assertThrows(IllegalArgumentException.class,
                () -> service.addParty(PartyType.CUSTOMER, "", "0100", "Cairo"));
        assertEquals(0, repository.saveCount);
        Party next = service.addParty(PartyType.CUSTOMER, "Khaled", "0100", "Cairo");
        assertEquals(1, next.getId());
    }
   @Test
    void addTransactionAppliesOppositeBalanceLogicForCustomerAndSupplier() {
        Party customer = service.addParty(PartyType.CUSTOMER, "Khaled", "0100", "Cairo");
        Party supplier = service.addParty(PartyType.SUPPLIER, "Mahmoud", "0111", "Luxor");
        service.addTransaction(customer.getId(), BalanceType.GOLD, Direction.DEBIT, bd("10"), "");
        service.addTransaction(supplier.getId(), BalanceType.GOLD, Direction.DEBIT, bd("10"), "");
        assertEquals(bd("10.000"), customer.calculateBalance(BalanceType.GOLD));
        assertEquals(bd("-10.000"), supplier.calculateBalance(BalanceType.GOLD));
    }
    @Test
    void addTransactionRejectsAmountsThatRoundToZeroOrLess() {
        Party customer = service.addParty(PartyType.CUSTOMER, "Khaled", "0100", "Cairo");
        int id = customer.getId();
        
        assertThrows(InvalidAmountException.class, () -> service.addTransaction(
        id, BalanceType.GOLD, Direction.DEBIT, bd("0.0004"), ""));
        assertThrows(InvalidAmountException.class, () -> service.addTransaction(
        id, BalanceType.GOLD, Direction.DEBIT, bd("0"), ""));
        assertThrows(InvalidAmountException.class, () -> service.addTransaction(
        id, BalanceType.GOLD, Direction.DEBIT, bd("-5"), ""));
        assertEquals(0, customer.getAccount().getTransactions().size());
    }
    @Test
    void editTransactionKeepsIdAndDateAndRecalculatesBalance() {
        Party customer = service.addParty(PartyType.CUSTOMER, "Khaled", "0100", "Cairo");
        service.addTransaction(customer.getId(), BalanceType.GOLD, Direction.DEBIT, bd("10"), "old");
        Transaction before = customer.getAccount().getTransactions().get(0);
        service.editTransaction(customer.getId(), before.getId(),
        BalanceType.GOLD, Direction.DEBIT, bd("7.5"), "new");
        Transaction after = customer.getAccount().getTransactions().get(0);
        assertEquals(before.getId(), after.getId());
        assertEquals(before.getDate(), after.getDate());
        assertEquals("new", after.getNote());
        assertEquals(bd("7.500"), customer.calculateBalance(BalanceType.GOLD));
    }
    @Test
    void deleteTransactionRemovesItRecalculatesBalanceAndNeverReusesId() {
        Party customer = service.addParty(PartyType.CUSTOMER, "Khaled", "0100", "Cairo");
        int id = customer.getId();
        service.addTransaction(id, BalanceType.GOLD, Direction.DEBIT, bd("1"), "");
        service.addTransaction(id, BalanceType.GOLD, Direction.DEBIT, bd("2"), "");
        service.addTransaction(id, BalanceType.GOLD, Direction.DEBIT, bd("3"), "");
        service.deleteTransaction(id, 3);
        assertEquals(2, customer.getAccount().getTransactions().size());
        assertEquals(bd("3.000"), customer.calculateBalance(BalanceType.GOLD));
        service.addTransaction(id, BalanceType.GOLD, Direction.DEBIT, bd("5"), "");
        List<Transaction> all = customer.getAccount().getTransactions();
        assertEquals(4, all.get(all.size() - 1).getId());
        assertEquals(bd("8.000"), customer.calculateBalance(BalanceType.GOLD));
    }
    @Test
    void editAndDeleteUnknownTransactionThrowTransactionNotFoundException() {
        Party customer = service.addParty(PartyType.CUSTOMER, "Khaled", "0100", "Cairo");
        int id = customer.getId();
        assertThrows(TransactionNotFoundException.class, () -> service.editTransaction(
        id, 99, BalanceType.GOLD, Direction.DEBIT, bd("1"), ""));
        assertThrows(TransactionNotFoundException.class,
         () -> service.deleteTransaction(id, 99));
    }
    @Test
    void calculateTotalsSumsSignedBalancesSeparatelyForCustomersAndSuppliers() {
        Party c1 = service.addParty(PartyType.CUSTOMER, "Khaled", "0100", "Cairo");
        Party c2 = service.addParty(PartyType.CUSTOMER, "Omar", "0102", "Giza");
        Party s1 = service.addParty(PartyType.SUPPLIER, "Mahmoud", "0111", "Luxor");
        service.addTransaction(c1.getId(), BalanceType.GOLD, Direction.DEBIT, bd("10"), "");
        service.addTransaction(c1.getId(), BalanceType.MAKING, Direction.DEBIT, bd("100"), "");
        service.addTransaction(c2.getId(), BalanceType.GOLD, Direction.DEBIT, bd("5"), "");
        service.addTransaction(c2.getId(), BalanceType.MAKING, Direction.DEBIT, bd("50"), "");
        service.addTransaction(s1.getId(), BalanceType.GOLD, Direction.CREDIT, bd("20"), "");
        Map<BalanceType, BigDecimal> customers = service.calculateTotals(PartyType.CUSTOMER);
        Map<BalanceType, BigDecimal> suppliers = service.calculateTotals(PartyType.SUPPLIER);
        assertEquals(bd("15.000"), customers.get(BalanceType.GOLD));
        assertEquals(bd("150.00"), customers.get(BalanceType.MAKING));
        assertEquals(bd("20.000"), suppliers.get(BalanceType.GOLD));
        assertEquals(bd("0.00"), suppliers.get(BalanceType.MAKING));
    }
    @Test
    void signedTotalsIncludeNegativeBalances() {
        Party khaled = service.addParty(PartyType.CUSTOMER, "Khaled", "0100", "Cairo");
        Party sami = service.addParty(PartyType.CUSTOMER, "Sami", "0103", "Aswan");
        service.addTransaction(khaled.getId(), BalanceType.GOLD, Direction.DEBIT, bd("750"), "");
        service.addTransaction(sami.getId(), BalanceType.GOLD, Direction.CREDIT, bd("100"), "");
        assertEquals(bd("-100.000"), sami.calculateBalance(BalanceType.GOLD));
        assertEquals(bd("650.000"),
        service.calculateTotals(PartyType.CUSTOMER).get(BalanceType.GOLD));
    }
    @Test
    void sameTransactionIdInDifferentPartiesDoNotInterfere() {
        Party a = service.addParty(PartyType.CUSTOMER, "Khaled", "0100", "Cairo");
        Party b = service.addParty(PartyType.CUSTOMER, "Omar", "0102", "Giza");
        service.addTransaction(a.getId(), BalanceType.GOLD, Direction.DEBIT, bd("10"), "");
        service.addTransaction(b.getId(), BalanceType.GOLD, Direction.DEBIT, bd("20"), "");
        assertEquals(1, a.getAccount().getTransactions().get(0).getId());
        assertEquals(1, b.getAccount().getTransactions().get(0).getId());
        service.deleteTransaction(a.getId(), 1);
        assertEquals(0, a.getAccount().getTransactions().size());
        assertEquals(1, b.getAccount().getTransactions().size());
        assertEquals(bd("20.000"), b.calculateBalance(BalanceType.GOLD));
    }
}