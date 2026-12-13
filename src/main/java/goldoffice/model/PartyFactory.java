package goldoffice.model;

public class PartyFactory {
        private PartyFactory(){
        }
    

public static Party create(PartyType type,int id ,String name,String phone,String address,int nextTransactionId){
    Account account = new Account (nextTransactionId);
    return type.createParty(id,name,phone,address,account);
}
}
