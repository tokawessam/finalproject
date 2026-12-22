/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Service;

/**
 *
 * @author lenovo
 */
import Model.Invoice;
import Model.PaymentModel;
import Repository.FileRepository;

import java.util.ArrayList;
import java.util.List;

public class PaymentService {

    private FileRepository<PaymentModel> repository;
    private InvoiceService invoiceService;

    public PaymentService() {

        repository = new FileRepository<>("payments.dat");

        invoiceService = new InvoiceService();
    }

    public synchronized boolean makePayment(
            String paymentId,
            String invoiceId,
            double amount,
            String paymentMethod) {

        if (paymentId == null || paymentId.trim().isEmpty()) {
            return false;
        }

        if (invoiceId == null || invoiceId.trim().isEmpty()) {
            return false;
        }

        if (amount <= 0 || !Double.isFinite(amount)) {
            return false;
        }

        if (paymentMethod == null || paymentMethod.trim().isEmpty()) {
            return false;
        }

        if (findPaymentById(paymentId) != null) {
            return false;
        }

        Invoice invoice = invoiceService.findInvoiceById(invoiceId);

        if (invoice == null || amount > invoice.getRemainingBalance()) {
            return false;
        }

        double oldPaidAmount = invoice.getPaidAmount();

        PaymentModel payment = new PaymentModel(
                paymentId,
                invoiceId,
                amount,
                paymentMethod
        );

        try {

            if (!invoice.makePayment(amount)) {
                return false;
            }

            if (!invoiceService.updateInvoice(invoice)) {
                invoice.setPaidAmount(oldPaidAmount);
                return false;
            }

            repository.add(payment);

            return true;

        } catch (RuntimeException e) {

            invoice.setPaidAmount(oldPaidAmount);

            try {
                invoiceService.updateInvoice(invoice);
            } catch (RuntimeException rollbackException) {
                e.addSuppressed(rollbackException);
            }

            throw e;
        }
    }

    public PaymentModel findPaymentById(String id) {

        if (id == null || id.trim().isEmpty()) {
            return null;
        }

        for (PaymentModel payment : repository.findAll()) {

            if (payment != null
                    && payment.getPaymentId() != null
                    && payment.getPaymentId().equals(id)) {

                return payment;
            }
        }

        return null;
    }

    public List<PaymentModel> getAllPayments() {
        return repository.findAll();
    }

    public List<PaymentModel> getInvoicePayments(String invoiceId) {

        List<PaymentModel> result = new ArrayList<>();

        if (invoiceId == null || invoiceId.trim().isEmpty()) {
            return result;
        }

        for (PaymentModel payment : repository.findAll()) {

            if (payment != null
                    && payment.getInvoiceId() != null
                    && payment.getInvoiceId().equals(invoiceId)) {

                result.add(payment);
            }
        }

        return result;
    }
}
