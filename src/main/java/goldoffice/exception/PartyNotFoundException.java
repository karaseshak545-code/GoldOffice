/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package goldoffice.exception;

/**
 *
 * @author karas
 */
public class PartyNotFoundException extends GoldOfficeException {
    public PartyNotFoundException(int partyId){
        super("Party not found: " + partyId);
    }
    
}
