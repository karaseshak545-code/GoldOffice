package goldoffice.ui;

import goldoffice.model.PartyType;

public class MainMenuScreen {

    private final ConsoleInput input;
    private final PartyListScreen partyList;
    private final TotalsScreen totals;

    public MainMenuScreen(ConsoleInput input, PartyListScreen partyList, TotalsScreen totals) {
        this.input = input;
        this.partyList = partyList;
        this.totals = totals;
    }

    public void show() {
        while (true) {
            printMenu();

            int choice = input.readIntInRange("Choose: ", 0, 3);
            switch (choice) {
                case 1 -> partyList.show(PartyType.CUSTOMER);
                case 2 -> partyList.show(PartyType.SUPPLIER);
                case 3 -> totals.show();
                default -> {
                    System.out.println("Goodbye.");
                    return;
                }
            }
        }
    }

    private void printMenu() {
        System.out.println();
        System.out.println("=== GoldOffice ===");
        System.out.println("1) Customers");
        System.out.println("2) Suppliers");
        System.out.println("3) Totals");
        System.out.println("0) Exit");
    }
}