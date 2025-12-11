/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Model;

/**
 *
 * @author gagan
 */
public enum Department {
    CS("CS"),IS("IS"),AI("AI"),DS("DS");
    
    private final String department;
    
    Department(String department) {
        this.department = department;
    }

    @Override
    public String toString() {
        return this.department;
    }
}
