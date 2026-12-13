package goldoffice.model;

public class Supplier extends Party {
    
        private static final BalanceStrategy STRATEGY = new SupplierBalanceStrategy();
        public Supplier(int id,String name , String phone , String address , Account account){
            super (id,name,phone,address,account);
        }
        @Override
        public PartyType getType(){
            return PartyType.SUPPLIER;
            
        }
        @Override
        protected BalanceStrategy getBalanceStrategy(){
            return STRATEGY ;
        }
    }

