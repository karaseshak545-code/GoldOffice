/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package goldoffice.exception;

public class GoldOfficeException extends RuntimeException {

    public GoldOfficeException(String message) {
        super(message);
    }

    public GoldOfficeException(String message, Throwable cause) {
        super(message, cause);
    }
}