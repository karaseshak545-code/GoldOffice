package goldoffice.ui;

import goldoffice.exception.EndOfInputException;
import goldoffice.model.PartyType;
import goldoffice.service.GoldOfficeService;

public class ConsoleView {

    private final MainMenuScreen mainMenu;

    public ConsoleView(GoldOfficeService service) {
        ConsoleInput input = new ConsoleInput();

        TransactionFlows flows = new TransactionFlows(service, input);
        PersonPageScreen personPage = new PersonPageScreen(service, input, flows);
        PartyListScreen partyList = new PartyListScreen(service, input, personPage);
        TotalsScreen totals = new TotalsScreen(service);

        this.mainMenu = new MainMenuScreen(input, partyList, totals);
    }

    public void run() {
        try {
            mainMenu.show();
        } catch (EndOfInputException e) {
            System.out.println();
            System.out.println("Input closed. Goodbye.");
        }
    }
}