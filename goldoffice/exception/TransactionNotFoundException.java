/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package goldoffice.exception;

/**
 *
 * @author karas
 */
public class TransactionNotFoundException extends GoldOfficeException {
    
   public  TransactionNotFoundException(int transactionId){
       super("Transaction not found: " + transactionId);
   }
}
