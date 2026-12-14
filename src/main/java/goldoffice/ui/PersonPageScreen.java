package goldoffice.ui;

import goldoffice.model.BalanceType;
import goldoffice.model.Party;
import goldoffice.model.Transaction;
import goldoffice.service.GoldOfficeService;
import goldoffice.util.MoneyUtil;
import java.util.List;

public class PersonPageScreen {

    private final GoldOfficeService service;
    private final ConsoleInput input;
    private final TransactionFlows flows;

    public PersonPageScreen(GoldOfficeService service, ConsoleInput input, TransactionFlows flows) {
        this.service = service;
        this.input = input;
        this.flows = flows;
    }

    public void show(int partyId) {
        while (true) {
            Party party = service.getParty(partyId);
            printPage(party);

            int choice = input.readIntInRange("Choose: ", 0, 3);
            if (choice == 0) {
                return;
            }
            try {
                switch (choice) {
                    case 1 -> flows.add(party);
                    case 2 -> flows.edit(party);
                    case 3 -> flows.delete(party);
                    default -> {
                    }
                }
            } catch (CancelledException e) {
                System.out.println("Cancelled.");
            }
        }
    }

    private void printPage(Party party) {
        System.out.println();
        System.out.println("=== " + party.getName() + " ===");
        System.out.println("Phone:   " + party.getPhone());
        System.out.println("Address: " + party.getAddress());

        String gold = MoneyUtil.formatBalance(
                party.calculateBalance(BalanceType.GOLD), BalanceType.GOLD);
        String making = MoneyUtil.formatBalance(
                party.calculateBalance(BalanceType.MAKING), BalanceType.MAKING);
        System.out.println("GOLD balance:   " + gold);
        System.out.println("MAKING balance: " + making);

        System.out.println("Transactions:");
        List<Transaction> transactions = party.getAccount().getTransactions();
        if (transactions.isEmpty()) {
            System.out.println("  (none)");
        }
        for (Transaction tx : transactions) {
            System.out.printf("  %d  %s  %s  %s  %s  %s%n",
                    tx.getId(), tx.getDate(), tx.getType(), tx.getDirection(),
                    MoneyUtil.formatAmount(tx.getAmount(), tx.getType()), tx.getNote());
        }

        System.out.println("1) Add  2) Edit  3) Delete  0) Back");
    }
}