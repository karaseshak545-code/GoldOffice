package goldoffice.model;

import java.math.BigDecimal;
import java.util.Collection;
import goldoffice.util.MoneyUtil;

public class SupplierBalanceStrategy implements BalanceStrategy{

    @Override
    public BigDecimal calculate(Collection<Transaction> transactions, BalanceType type) {
        BigDecimal balance = MoneyUtil.zero(type);
        for(Transaction t : transactions){
            if (t.getType()==type){
                if(t.getDirection()==Direction.CREDIT){
                    balance = balance.add(t.getAmount());}
                    else{
                            balance=balance.subtract(t.getAmount());
                            }
                }
            }
        return MoneyUtil.scale(balance,type);
        }
    
    
    
}
