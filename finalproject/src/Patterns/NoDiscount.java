/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Patterns;

/**
 *
 * @author lenovo
 */

public class NoDiscount implements DiscountStrategy {

    @Override
    public double calculateDiscount(double amount) {
        return 0;
    }
}