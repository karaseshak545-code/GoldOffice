package goldoffice;

import goldoffice.exception.PersistenceException;
import goldoffice.repository.CsvPartyRepository;
import goldoffice.repository.PartyRepository;
import goldoffice.service.GoldOfficeService;
import goldoffice.ui.ConsoleView;

public class Main {

    public static void main(String[] args) {
        try {
            PartyRepository repository = new CsvPartyRepository();
            GoldOfficeService service = new GoldOfficeService(repository);
            new ConsoleView(service).run();
        } catch (PersistenceException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}