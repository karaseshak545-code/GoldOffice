/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package goldoffice.ui;
import goldoffice.exception.EndOfInputException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;
/**
 *
 * @author Office 
 */
public class ConsoleInput {
    private final Scanner scanner;
public ConsoleInput(){
this(System.in) ;
}
public ConsoleInput(InputStream in){
this.scanner = new Scanner (in,StandardCharsets.UTF_8);
}
public String readline(String prompt){
 System.out.print(prompt);
 if (!scanner.hasNextLine()) {
    throw new EndOfInputException();
    }
    return scanner.nextLine();}

    public String readNonEmptyLine(String prompt, String errorMessage) {
     while (true) {
        String line = readline(prompt).trim();
         if (!line.isEmpty()) {
            return line; }
            System.out.println(errorMessage);}
        }
            public int readIntInRange (String prompt, int min, int max) 
            {
        while (true) {
        String line = readline(prompt).trim();
        try {
        int value = Integer.parseInt(line);
        if (value >= min && value <= max) {
        return value;}
        
            } catch (NumberFormatException e) {
                
            }
            System.out.println("Invalid choice, try again.");
        }
    }
            public boolean readYesNo(String prompt) {
        while (true) {
            String line = readline(prompt).trim();
            if (line.equalsIgnoreCase("y") || line.equalsIgnoreCase("yes")) {
               return true;
            }
            if (line.equalsIgnoreCase("n") || line.equalsIgnoreCase("no")) {
                return false;
            }
            System.out.println("Please answer Y or N.");
        }
    }
            
    }


    
    
    
   

