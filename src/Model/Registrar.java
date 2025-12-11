/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Model;

/**
 *
 * @author jayan
 */
public class Registrar extends Profile{

    public Registrar(Person p) {
        super(p);
    }

    @Override
    public String getRole() {
        return "Registrar";
    }
    
}
