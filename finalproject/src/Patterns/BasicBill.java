/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Patterns;

/**
 *
 * @author lenovo
 */

public class BasicBill implements Bill {

    private double amount;

    public BasicBill(double amount) {
        this.amount = amount;
    }

    @Override
    public double getCost() {
        return amount;
    }

    @Override
    public String getDescription() {
        return "Basic Hospital Bill";
    }
}