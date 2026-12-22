/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Patterns;

/**
 *
 * @author moham
 */
public class FixedDiscountStrategy implements DiscountStrategy {

    private final double discountAmount;

    public FixedDiscountStrategy(double discountAmount) {

        if (!Double.isFinite(discountAmount)
                || discountAmount < 0) {
            throw new IllegalArgumentException(
                    "Discount must be non-negative."
            );
        }

        this.discountAmount = discountAmount;
    }

    @Override
    public double calculateDiscount(double amount) {

        if (!Double.isFinite(amount) || amount < 0) {
            throw new IllegalArgumentException(
                    "Amount must be non-negative."
            );
        }

        return Math.min(discountAmount, amount);
    }
}
