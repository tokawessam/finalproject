/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Model;

/**
 *
 * @author lenovo
 */
import java.io.Serializable;
import java.time.LocalDateTime;

public class PaymentModel implements Serializable {

    private String paymentId;
    private String invoiceId;
    private double amount;
    private String paymentMethod;
    private LocalDateTime paymentDate;
    private static final long serialVersionUID = 1L;

    public PaymentModel(String paymentId, String invoiceId,
                   double amount, String paymentMethod) {

        this.paymentId = paymentId;
        this.invoiceId = invoiceId;
        this.amount = amount;
        this.paymentMethod = paymentMethod;
        this.paymentDate = LocalDateTime.now();
    }

    public String getPaymentId() {
        return paymentId;
    }

    public String getInvoiceId() {
        return invoiceId;
    }

    public double getAmount() {
        return amount;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public LocalDateTime getPaymentDate() {
        return paymentDate;
    }

    @Override
    public String toString() {

        return "Payment ID: " + paymentId
                + "\nInvoice ID: " + invoiceId
                + "\nAmount: " + amount
                + "\nMethod: " + paymentMethod
                + "\nDate: " + paymentDate;
    }
}