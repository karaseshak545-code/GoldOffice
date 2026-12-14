package goldoffice.ui;

import goldoffice.model.BalanceType;
import goldoffice.model.Party;
import goldoffice.model.PartyType;
import goldoffice.service.GoldOfficeService;
import goldoffice.util.MoneyUtil;
import java.math.BigDecimal;
import java.util.Map;

public class TotalsScreen {

    private final GoldOfficeService service;

    public TotalsScreen(GoldOfficeService service) {
        this.service = service;
    }

    public void show() {
        printTotalsSection(PartyType.CUSTOMER);
        System.out.println();
        printTotalsSection(PartyType.SUPPLIER);
    }

    private void printTotalsSection(PartyType type) {
        System.out.println(type.getPluralTitle());

        for (Party party : service.getPartiesByType(type)) {
            String gold = MoneyUtil.formatBalance(
                    party.calculateBalance(BalanceType.GOLD), BalanceType.GOLD);
            String making = MoneyUtil.formatBalance(
                    party.calculateBalance(BalanceType.MAKING), BalanceType.MAKING);
            System.out.printf("  %-15s %-25s %s%n", party.getName(), gold, making);
        }

        Map<BalanceType, BigDecimal> totals = service.calculateTotals(type);
        String totalGold = MoneyUtil.formatSignedTotal(
                totals.get(BalanceType.GOLD), BalanceType.GOLD);
        String totalMaking = MoneyUtil.formatSignedTotal(
                totals.get(BalanceType.MAKING), BalanceType.MAKING);
        System.out.printf("  %-15s %-25s %s%n", "TOTAL", totalGold, totalMaking);
    }
}