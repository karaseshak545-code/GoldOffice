package goldoffice.ui;

import goldoffice.model.BalanceType;
import goldoffice.model.Direction;
import goldoffice.model.Party;
import goldoffice.model.Transaction;
import goldoffice.service.GoldOfficeService;
import goldoffice.util.MoneyUtil;
import java.math.BigDecimal;
import java.util.List;

public class TransactionFlows {

    private final GoldOfficeService service;
    private final ConsoleInput input;

    public TransactionFlows(GoldOfficeService service, ConsoleInput input) {
        this.service = service;
        this.input = input;
    }

    // ---------- Add ----------
    public void add(Party party) {
        BalanceType type = askBalanceType();
        Direction direction = askDirection();
        BigDecimal amount = askAmount();
        String note = askNote();

        service.addTransaction(party.getId(), type, direction, amount, note);
        System.out.println("Transaction added.");
    }

    // ---------- Edit ----------
    public void edit(Party party) {
        Transaction old = askTransaction(party, "Transaction ID to edit (0 to cancel): ");

        BalanceType type = askBalanceType();
        Direction direction = askDirection();
        BigDecimal amount = askAmount();
        String note = askNote();

        service.editTransaction(party.getId(), old.getId(), type, direction, amount, note);
        System.out.println("Transaction updated.");
    }

    // ---------- Delete ----------
    public void delete(Party party) {
        Transaction tx = askTransaction(party, "Transaction ID to delete (0 to cancel): ");

        if (input.readYesNo("Delete transaction " + tx.getId() + "? (Y/N): ")) {
            service.deleteTransaction(party.getId(), tx.getId());
            System.out.println("Transaction deleted.");
        } else {
            System.out.println("Cancelled.");
        }
    }

    // ---------- Helpers ----------
    private BalanceType askBalanceType() {
        int choice = input.readIntInRange("Type (1=GOLD, 2=MAKING, 0=cancel): ", 0, 2);
        if (choice == 0) {
            throw new CancelledException();
        }
        return choice == 1 ? BalanceType.GOLD : BalanceType.MAKING;
    }

    private Direction askDirection() {
        int choice = input.readIntInRange("Direction (1=DEBIT, 2=CREDIT, 0=cancel): ", 0, 2);
        if (choice == 0) {
            throw new CancelledException();
        }
        return choice == 1 ? Direction.DEBIT : Direction.CREDIT;
    }

    private BigDecimal askAmount() {
        while (true) {
            String line = input.readline("Amount (0 to cancel): ").trim();
            if (line.equals("0")) {
                throw new CancelledException();
            }
            try {
                BigDecimal value = new BigDecimal(line);
                if (value.signum() > 0) {
                    return value;
                }
            } catch (NumberFormatException e) {
                // مش رقم، هنطبع الرسالة تحت
            }
            System.out.println("Invalid amount, try again.");
        }
    }

    private String askNote() {
        return input.readline("Note (optional): ").trim();
    }

    private Transaction askTransaction(Party party, String prompt) {
        List<Transaction> transactions = party.getAccount().getTransactions();
        if (transactions.isEmpty()) {
            System.out.println("No transactions.");
            throw new CancelledException();
        }
        for (Transaction tx : transactions) {
            System.out.printf("  %d  %s  %s  %s  %s  %s%n",
                    tx.getId(), tx.getDate(), tx.getType(), tx.getDirection(),
                    MoneyUtil.formatAmount(tx.getAmount(), tx.getType()), tx.getNote());
        }
        while (true) {
            int id = input.readIntInRange(prompt, 0, Integer.MAX_VALUE);
            if (id == 0) {
                throw new CancelledException();
            }
            for (Transaction tx : transactions) {
                if (tx.getId() == id) {
                    return tx;
                }
            }
            System.out.println("Transaction not found, try again.");
        }
    }
}