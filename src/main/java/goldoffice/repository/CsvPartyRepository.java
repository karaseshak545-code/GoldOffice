package goldoffice.repository;
import goldoffice.exception.PersistenceException;
import goldoffice.model.BalanceType;
import goldoffice.model.Direction;
import goldoffice.model.Party;
import goldoffice.model.PartyFactory;
import goldoffice.model.PartyType;
import goldoffice.model.Transaction;
import goldoffice.util.CsvUtil;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class CsvPartyRepository implements PartyRepository {

    private static final String PARTIES_HEADER
            = "id,type,name,phone,address,nextTransactionId";
    private static final String TRANSACTIONS_HEADER
            = "partyId,txId,date,type,direction,amount,note";

    private final Path dataDir;
    private final Path partiesFile;
    private final Path transactionsFile;

    public CsvPartyRepository() {
        this(Path.of("data"));
    }

    public CsvPartyRepository(Path dataDir) {
        this.dataDir = dataDir;
        this.partiesFile = dataDir.resolve("parties.csv");
        this.transactionsFile = dataDir.resolve("transactions.csv");
    }

    @Override
    public List<Party> loadAll() {
        if (!Files.exists(partiesFile)) {
            return new ArrayList<>();

        }
        Map<Integer, Party> parties = new LinkedHashMap<>();
        try {
            loadParties(parties);
            if (Files.exists(transactionsFile)) {
                loadTransactions(parties);
            }
        } catch (IOException e) {
            throw new PersistenceException("Failed to load data files", e);
        }
        return new ArrayList<>(parties.values());
    }

    private void loadParties(Map<Integer, Party> parties) throws IOException {
        try (BufferedReader reader
                = Files.newBufferedReader(partiesFile, StandardCharsets.UTF_8)) {
            String line = reader.readLine();
            while((line = reader.readLine()) != null) {
                if (line.isBlank()) {
                    continue;

                }
                try {
                        List<String> f = CsvUtil.parseCsvLine(line);
                        int id = Integer.parseInt(f.get(0));
                        PartyType type = PartyType.valueOf(f.get(1));
                        int nextTxId = Integer.parseInt(f.get(5));
                    parties.put(id, PartyFactory.create(type, id, f.get(2), f.get(3), f.get(4), nextTxId));
                } catch (RuntimeException e) {
                    System.err.println("Warning: skipping corrupt party line: " + line);

                }
            }
        }
    }
private void loadTransactions(Map<Integer, Party> parties) throws IOException {
    try (BufferedReader reader
            = Files.newBufferedReader(transactionsFile,  StandardCharsets.UTF_8)) { 
        String line = reader.readLine();
        while ((line = reader.readLine()) != null) {
            if (line.isBlank()) {
                    continue;
        }
            try {
                List<String> f = CsvUtil.parseCsvLine(line);
                    Party party = parties.get(Integer.parseInt(f.get(0)));
                    if (party == null) {
                        throw new IllegalArgumentException("Unknown party id");
                    }
                    Transaction tx = new Transaction(
                    Integer.parseInt(f.get(1)),
                    LocalDate.parse(f.get(2)),
                    BalanceType.valueOf(f.get(3)),
                   Direction.valueOf(f.get(4)),
                    new BigDecimal(f.get(5)),
                            f.get(6));
                    party.getAccount().restoreTransaction(tx);
                } catch (RuntimeException e) {
                    System.err.println("Warning: skipping corrupt transaction line: " + line);
                }
            }
        }
    }
                

    
    @Override
    public void saveAll(List<Party> parties) {
        try {
            Files.createDirectories(dataDir);
            try (BufferedWriter writer
                    = Files.newBufferedWriter(partiesFile, StandardCharsets.UTF_8)) {
                writer.write(PARTIES_HEADER);
                writer.newLine();
                for (Party p : parties) {
                    writer.write(CsvUtil.toCsvLine(
                            String.valueOf(p.getId()),
                            p.getType().name(),
                            p.getName(),
                            p.getPhone(),
                            p.getAddress(),
                            String.valueOf(p.getAccount().getNextTransactionId())));
                    writer.newLine();
                }
            }
            try (BufferedWriter writer
                    = Files.newBufferedWriter(transactionsFile, StandardCharsets.UTF_8)) {
                writer.write(TRANSACTIONS_HEADER);
                writer.newLine();
                for (Party p : parties) {
                    for (Transaction tx : p.getAccount().getTransactions()) {
                        writer.write(CsvUtil.toCsvLine(
                                String.valueOf(p.getId()),
                                String.valueOf(tx.getId()),
                                tx.getDate().toString(),
                                tx.getType().name(),
                                tx.getDirection().name(),
                                tx.getAmount().toPlainString(),
                                tx.getNote()));
                        writer.newLine();
                    }
                }
            }
        } catch (IOException e) {
            throw new PersistenceException("Failed to save data files", e);
        }
}
}
