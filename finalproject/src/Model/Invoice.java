/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Model;

/**
 *
 * @author lenovo
 */
import java.time.LocalDate;

public class Invoice implements java.io.Serializable {

    private String invoiceId;
    private Patient patient;
    private double subtotal;
    private double discount;
    private double paidAmount;
    private LocalDate invoiceDate;
    private InvoiceStatus status;
    private static final long serialVersionUID = 1L;

    public Invoice(String invoiceId, Patient patient,
            double subtotal, double discount) {

        this.invoiceId = invoiceId;
        this.patient = patient;
        this.subtotal = subtotal;
        this.discount = discount;
        this.paidAmount = 0;
        this.invoiceDate = LocalDate.now();
        this.status = InvoiceStatus.UNPAID;
    }

    public String getInvoiceId() {
        return invoiceId;
    }

    public Patient getPatient() {
        return patient;
    }

    public double getSubtotal() {
        return subtotal;
    }

    public double getDiscount() {
        return discount;
    }

    public double getTotal() {
        return subtotal - discount;
    }

    public double getPaidAmount() {
        return paidAmount;
    }

    public double getRemainingBalance() {
        return getTotal() - paidAmount;
    }

    public LocalDate getInvoiceDate() {
        return invoiceDate;
    }

    public InvoiceStatus getStatus() {
        return status;
    }

    public boolean makePayment(double amount) {

        if (amount <= 0 || !Double.isFinite(amount) || amount > getRemainingBalance()) {
            return false;
        }

        paidAmount += amount;

        if (paidAmount == getTotal()) {
            status = InvoiceStatus.PAID;
        } else {
            status = InvoiceStatus.PARTIALLY_PAID;
        }

        return true;
    }

    public void setPaidAmount(double paidAmount) {

        if (paidAmount < 0
                || !Double.isFinite(paidAmount)
                || paidAmount > getTotal()) {
            throw new IllegalArgumentException("Invalid paid amount.");
        }

        this.paidAmount = paidAmount;

        if (paidAmount == 0) {
            status = InvoiceStatus.UNPAID;
        } else if (paidAmount >= getTotal()) {
            status = InvoiceStatus.PAID;
        } else {
            status = InvoiceStatus.PARTIALLY_PAID;
        }
    }
}
