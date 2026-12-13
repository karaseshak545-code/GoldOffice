package goldoffice.model;

import goldoffice.exception.TransactionNotFoundException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public class Account {

    private final Map<Integer, Transaction> transactions = new TreeMap<>();
    private int nextTransactionId;

    public Account() {
        this(1);
    }

    public Account(int nextTransactionId) {
        if (nextTransactionId < 1) {
            throw new IllegalArgumentException("Next transaction ID must be at least 1");
        }
        this.nextTransactionId = nextTransactionId;
    }

    public int getNextTransactionId() {
        return nextTransactionId;
    }

    public Transaction addTransaction(BalanceType type, Direction direction,
                                      BigDecimal amount, String note) {
        Transaction tx = new Transaction(nextTransactionId, LocalDate.now(),
                type, direction, amount, note);
        transactions.put(tx.getId(), tx);
        nextTransactionId++;
        return tx;
    }

    public void restoreTransaction(Transaction tx) {
        transactions.put(tx.getId(), tx);
        if (tx.getId() >= nextTransactionId) {
            nextTransactionId = tx.getId() + 1;
        }
    }

    public Transaction getTransaction(int id) {
        Transaction tx = transactions.get(id);
        if (tx == null) {
            throw new TransactionNotFoundException(id);
        }
        return tx;
    }

    public void editTransaction(int id, BalanceType type, Direction direction,
                                BigDecimal amount, String note) {
        Transaction existing = getTransaction(id);
        transactions.put(id, existing.withEdits(type, direction, amount, note));
    }

    public void deleteTransaction(int id) {
        getTransaction(id);
        transactions.remove(id);
    }
    public List<Transaction> getTransactions() {
        return Collections.unmodifiableList(new ArrayList<>(transactions.values()));
    }
}