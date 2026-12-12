/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Patterns;

/**
 *
 * @author lenovo
 */

public abstract class BillDecorator implements Bill {

    protected Bill bill;

    public BillDecorator(Bill bill) {
        this.bill = bill;
    }
}