package goldoffice.ui;

import goldoffice.model.Party;
import goldoffice.model.PartyType;
import goldoffice.service.GoldOfficeService;
import java.util.List;

public class PartyListScreen {

    private final GoldOfficeService service;
    private final ConsoleInput input;
    private final PersonPageScreen personPage;

    public PartyListScreen(GoldOfficeService service, ConsoleInput input, PersonPageScreen personPage) {
        this.service = service;
        this.input = input;
        this.personPage = personPage;
    }

    public void show(PartyType type) {
        while (true) {
            List<Party> parties = service.getPartiesByType(type);
            printList(type, parties);

            int addOption = parties.size() + 1;
            int choice = input.readIntInRange("Choose: ", 0, addOption);
            if (choice == 0) {
                return;
            }
            if (choice == addOption) {
                try {
                    addParty(type);
                } catch (CancelledException e) {
                    System.out.println("Cancelled.");
                }
            } else {
                personPage.show(parties.get(choice - 1).getId());
            }
        }
    }

    private void printList(PartyType type, List<Party> parties) {
        System.out.println();
        System.out.println("=== " + type.getPluralTitle() + " ===");
        if (parties.isEmpty()) {
            System.out.println("  (none)");
        }
        for (int i = 0; i < parties.size(); i++) {
            System.out.println("  " + (i + 1) + ") " + parties.get(i).getName());
        }
        System.out.println("  " + (parties.size() + 1) + ") Add new");
        System.out.println("  0) Back");
    }

    private void addParty(PartyType type) {
        String name = askText("Name (0 to cancel): ", true);
        String phone = askText("Phone (0 to cancel): ", false);
        String address = askText("Address (0 to cancel): ", false);

        service.addParty(type, name, phone, address);
        System.out.println("Added.");
    }

    private String askText(String prompt, boolean required) {
        String value = required
                ? input.readNonEmptyLine(prompt, "Value is required.")
                : input.readline(prompt).trim();
        if (value.equals("0")) {
            throw new CancelledException();
        }
        return value;
    }
}