package goldoffice.repository;

import goldoffice.model.Party;
import java.util.List;

public interface PartyRepository {

    List<Party> loadAll();

    void saveAll(List<Party> parties);
}
