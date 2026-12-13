package goldoffice;

import static org.junit.jupiter.api.Assertions.assertEquals;

import goldoffice.model.BalanceType;
import goldoffice.model.Direction;
import goldoffice.model.Party;
import goldoffice.model.PartyFactory;
import goldoffice.model.PartyType;
import goldoffice.repository.CsvPartyRepository;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class CsvPartyRepositoryTest {

    @TempDir
    Path tempDir;

    @Test
    void saveAndLoadRoundTripPreservesArabicDataBalancesAndIdCounter() {
        CsvPartyRepository repository = new CsvPartyRepository(tempDir);
        Party customer = PartyFactory.create(PartyType.CUSTOMER, 1,
                "خالد، أبو علي", "0100", "شارع النيل, القاهرة", 1);

        customer.getAccount().addTransaction(
                BalanceType.GOLD, Direction.DEBIT, new BigDecimal("10.5"), "ملاحظة عربي");
        customer.getAccount().addTransaction(
                BalanceType.MAKING, Direction.DEBIT, new BigDecimal("200"), "مصنعية");
        customer.getAccount().addTransaction(
                BalanceType.GOLD, Direction.CREDIT, new BigDecimal("3"), "");
        customer.getAccount().deleteTransaction(3);
        Party supplier = PartyFactory.create(PartyType.SUPPLIER, 2,
                "محمود", "0111", "الأقصر", 1);

        repository.saveAll(List.of(customer, supplier));
        List<Party> loaded = repository.loadAll();

        assertEquals(2, loaded.size());

        Party loadedCustomer = loaded.get(0);
        assertEquals(PartyType.CUSTOMER, loadedCustomer.getType());
        assertEquals("خالد، أبو علي", loadedCustomer.getName());
        assertEquals("شارع النيل, القاهرة", loadedCustomer.getAddress());
        assertEquals(2, loadedCustomer.getAccount().getTransactions().size());
        assertEquals("ملاحظة عربي",
                loadedCustomer.getAccount().getTransactions().get(0).getNote());
        assertEquals(customer.calculateBalance(BalanceType.GOLD),
                loadedCustomer.calculateBalance(BalanceType.GOLD));
        assertEquals(customer.calculateBalance(BalanceType.MAKING),
                loadedCustomer.calculateBalance(BalanceType.MAKING));
        assertEquals(4, loadedCustomer.getAccount().getNextTransactionId());

        Party loadedSupplier = loaded.get(1);
        assertEquals(PartyType.SUPPLIER, loadedSupplier.getType());
        assertEquals("محمود", loadedSupplier.getName());
    }
}
