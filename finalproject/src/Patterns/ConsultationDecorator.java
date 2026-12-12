/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Patterns;

/**
 *
 * @author lenovo
 */

public class ConsultationDecorator extends BillDecorator {

    private double fee;

    public ConsultationDecorator(Bill bill, double fee) {
        super(bill);
        this.fee = fee;
    }

    @Override
    public double getCost() {
        return bill.getCost() + fee;
    }

    @Override
    public String getDescription() {
        return bill.getDescription() + " + Consultation";
    }
}
