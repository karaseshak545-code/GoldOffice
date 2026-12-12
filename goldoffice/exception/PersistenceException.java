/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package goldoffice.exception;

/**
 *
 * @author karas
 */
public class PersistenceException extends GoldOfficeException {
    public PersistenceException(String message){
        super(message);
    }
    public PersistenceException(String message, Throwable cause){
        super(message, cause);
    }
}
