package goldoffice.service;

import goldoffice.exception.PartyNotFoundException;
import goldoffice.model.BalanceType;
import goldoffice.model.Direction;
import goldoffice.model.Party;
import goldoffice.model.PartyFactory;
import goldoffice.model.PartyType;
import goldoffice.model.Transaction;
import goldoffice.repository.PartyRepository;
import goldoffice.util.MoneyUtil;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import java.util.stream.Collectors;

public class GoldOfficeService {

    private final PartyRepository repository;
    private final Map<Integer, Party> parties = new LinkedHashMap<>();
    private int nextPartyId;

    public GoldOfficeService(PartyRepository repository) {
        this.repository = repository;
        int maxId = 0;
        for (Party party : repository.loadAll()) {
            parties.put(party.getId(), party);
            maxId = Math.max(maxId, party.getId());
        }
        this.nextPartyId = maxId + 1;
    }

    public List<Party> getPartiesByType(PartyType type) {
        return parties.values().stream()
                .filter(party -> party.getType() == type)
                .collect(Collectors.toList());
    }

    public Party addParty(PartyType type, String name, String phone, String address) {
        Party party = PartyFactory.create(type, nextPartyId, name, phone, address, 1);
        parties.put(party.getId(), party);
        nextPartyId++;
        persist();
        return party;

    }

    public Party getParty(int partyId) {
        Party party = parties.get(partyId);
        if (party == null) {
            throw new PartyNotFoundException(partyId);
        }
        return party;
    }

    public Transaction addTransaction(int partyId, BalanceType type, Direction direction, BigDecimal amount, String note) {
        Transaction tx = getParty(partyId).getAccount()
                .addTransaction(type, direction, amount, note);
        persist();
        return tx;
    

    }
 public void editTransaction(int partyId, int transactionId, BalanceType type, Direction direction, BigDecimal amount, String note) {
        getParty(partyId).getAccount()
                .editTransaction(transactionId, type, direction, amount, note);
        persist();
    }

    public void deleteTransaction(int partyId, int transactionId) {
        getParty(partyId).getAccount().deleteTransaction(transactionId);
        persist();
    }

    public Map<BalanceType, BigDecimal> calculateTotals(PartyType type) {
        Map<BalanceType, BigDecimal> totals = new EnumMap<>(BalanceType.class);
        List<Party> group = getPartiesByType(type);
        for (BalanceType balanceType : BalanceType.values()) {
            BigDecimal total = group.stream()
                    .map(party -> party.calculateBalance(balanceType))
                    .reduce(MoneyUtil.zero(balanceType), BigDecimal::add);
            totals.put(balanceType, MoneyUtil.scale(total, balanceType));
        }
        return totals;
    }

    private void persist() {
        repository.saveAll(new ArrayList<>(parties.values()));
    }

    
}
