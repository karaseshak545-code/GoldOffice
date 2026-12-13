package goldoffice.model;

    public enum PartyType{
        CUSTOMER("CUSTOMER","CUSTOMERS","customer",Customer::new),SUPPLIER("SUPPLIER","SUPPLIERS","supplier",Supplier::new);
        @FunctionalInterface
        public interface PartyCreator{
            Party create(int id,String name,String phone,String address,Account account);
        }
        private final String roleLabel ;
        private final String pluralTitle ;
        private final String singularNoun ;
        private final PartyCreator creator ;
        PartyType(String roleLabel,String pluralTitle,String singularNoun,PartyCreator creator){
            this.roleLabel=roleLabel;
            this.pluralTitle=pluralTitle ;
            this.singularNoun=singularNoun;
            this.creator=creator;
        }
        public Party createParty(int id , String name ,String phone , String address, Account account){
            return creator.create(id,name,phone,address,account);}
            public String getRoleLabel(){
                return roleLabel ;
            }
            public String getPluralTitle(){
                return pluralTitle ;
                
            }
            public String getSingularNoun(){
                return singularNoun ;
            }
        
    }

