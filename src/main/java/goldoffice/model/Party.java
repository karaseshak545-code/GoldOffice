package goldoffice.model;
import java.math.BigDecimal;

public abstract class Party {
    private final int id;
    private final String name;
    private final String phone;
    private final String address;
    private final Account account;
    
    protected Party(int id,String name,String phone,String address,Account account){
        if(id<=0){
            throw new IllegalArgumentException("ID must be positive");
            
        }
        if(name==null || name.trim().isEmpty()){
            throw new IllegalArgumentException("Name is required");
        }
        if(account == null){
            throw new IllegalArgumentException("Account is required");
            
        }
     this.id=id ;
     this.name=name ;
     this.phone=phone ;
     this.address=address ;
     this.account=account ;
    }
    public int getId(){
        return id ;
    }
    public String getName(){
        return name ;
    }
    public String getPhone(){
        return phone ;
    }
    public String getAddress(){
        return address ;
    }
    public Account getAccount(){
        return account;
    }
    public abstract PartyType getType();
    protected abstract BalanceStrategy getBalanceStrategy();
    public BigDecimal calculateBalance(BalanceType type){
        return getBalanceStrategy().calculate(account.getTransactions(),type);
        
    }

}
