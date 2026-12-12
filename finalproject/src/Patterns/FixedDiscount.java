/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Patterns;

/**
 *
 * @author lenovo
 */

public class FixedDiscount implements DiscountStrategy {

    private double discount;

    public FixedDiscount(double discount) {
        this.discount = discount;
    }

    @Override
    public double calculateDiscount(double amount) {

        if (amount <= 0 || discount < 0) {
            return 0;
        }

        return Math.min(discount, amount);
    }
}