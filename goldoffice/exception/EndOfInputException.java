/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package goldoffice.exception;

/**
 *
 * @author karas
 */
public class EndOfInputException extends GoldOfficeException {
    public EndOfInputException(){
        super("Input closed");
    }
    
}
