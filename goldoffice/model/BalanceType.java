/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Enum.java to edit this template
 */
package goldoffice.model;

/**
 *
 * @author karas
 */
public enum BalanceType {
GOLD(3),
MAKING(2);
private final int scale;
BalanceType(int scale){
    this.scale = scale;
}
public int getScale(){
    return scale;
}
}
