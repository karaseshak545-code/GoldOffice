package goldoffice.model;

public class Customer extends Party {
    private static final BalanceStrategy STRATEGY = new CustomerBalanceStrategy();
    public Customer(int id,String name,String phone,String address,Account account){
        super(id,name,phone,address,account);
    }
    @Override
    public PartyType getType(){
        return PartyType.CUSTOMER;
    }
    @Override
    protected BalanceStrategy getBalanceStrategy(){
        return STRATEGY ;
    }
}
