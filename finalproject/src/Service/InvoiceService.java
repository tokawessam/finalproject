/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package Service;

import Model.Invoice;
import Model.InvoiceStatus;
import Model.Prescription;
import Repository.Repository;
import Repository.FileRepository;

import java.util.ArrayList;
import java.util.List;

public class InvoiceService {

    private final Repository<Invoice> repository;

    public InvoiceService() {
        this(new FileRepository<>("invoices.dat"));
    }

    public InvoiceService(Repository<Invoice> repository) {
        if (repository == null) {
            throw new IllegalArgumentException(
                    "Repository cannot be null."
            );
        }
        this.repository = repository;
    }

    public boolean addInvoice(Invoice invoice) {

        if (invoice == null) {
            return false;
        }

        if (invoice.getInvoiceId() == null
                || invoice.getInvoiceId().trim().isEmpty()) {
            return false;
        }

        if (invoice.getPatient() == null) {
            return false;
        }

        if (!Double.isFinite(invoice.getTotal())
                || invoice.getTotal() < 0) {
            return false;
        }

        if (findInvoiceById(invoice.getInvoiceId()) != null) {
            return false;
        }

        repository.add(invoice);

        return true;
    }

    // Create an invoice for a dispensed prescription.
    public boolean createInvoiceForDispensedPrescription(
            Prescription prescription, double subtotal) {

        if (prescription == null
                || prescription.getPatient() == null
                || !Double.isFinite(subtotal)
                || subtotal < 0) {
            return false;
        }

        Invoice invoice = new Invoice(
                generateInvoiceId(),
                prescription.getPatient(),
                subtotal,
                0
        );

        return addInvoice(invoice);
    }

    private String generateInvoiceId() {

        int highestNumber = 0;

        for (Invoice invoice : getAllInvoices()) {

            if (invoice == null || invoice.getInvoiceId() == null) {
                continue;
            }

            String id = invoice.getInvoiceId();

            if (id.matches("INV\\d{1,9}")) {

                int number = Integer.parseInt(id.substring(3));

                if (number > highestNumber) {
                    highestNumber = number;
                }
            }
        }

        return String.format("INV%03d", highestNumber + 1);
    }

    public Invoice findInvoiceById(String id) {

        if (id == null || id.trim().isEmpty()) {
            return null;
        }

        for (Invoice invoice : repository.findAll()) {

            if (invoice != null
                    && invoice.getInvoiceId() != null
                    && invoice.getInvoiceId().equals(id)) {

                return invoice;
            }
        }

        return null;
    }

    public List<Invoice> getAllInvoices() {
        return repository.findAll();
    }

    public List<Invoice> getPatientInvoices(String patientId) {

        List<Invoice> result = new ArrayList<>();

        if (patientId == null || patientId.trim().isEmpty()) {
            return result;
        }

        for (Invoice invoice : repository.findAll()) {

            if (invoice != null
                    && invoice.getPatient() != null
                    && invoice.getPatient().getId() != null
                    && invoice.getPatient().getId().equals(patientId)) {

                result.add(invoice);
            }
        }

        return result;
    }

    public List<Invoice> getUnpaidInvoices() {

        List<Invoice> result = new ArrayList<>();

        for (Invoice invoice : repository.findAll()) {

            if (invoice != null
                    && invoice.getStatus() != null
                    && invoice.getStatus() != InvoiceStatus.PAID) {

                result.add(invoice);
            }
        }

        return result;
    }

    public boolean updateInvoice(Invoice updatedInvoice) {

        if (updatedInvoice == null) {
            return false;
        }

        if (updatedInvoice.getInvoiceId() == null
                || updatedInvoice.getInvoiceId().trim().isEmpty()) {
            return false;
        }

        if (updatedInvoice.getPatient() == null) {
            return false;
        }

        if (!Double.isFinite(updatedInvoice.getTotal())
                || updatedInvoice.getTotal() < 0) {
            return false;
        }

        if (!Double.isFinite(updatedInvoice.getPaidAmount())
                || updatedInvoice.getPaidAmount() < 0
                || updatedInvoice.getPaidAmount() > updatedInvoice.getTotal()) {
            return false;
        }

        if (updatedInvoice.getStatus() == null) {
            return false;
        }

        List<Invoice> invoices = repository.findAll();

        for (int i = 0; i < invoices.size(); i++) {

            Invoice current = invoices.get(i);

            if (current != null
                    && current.getInvoiceId() != null
                    && current.getInvoiceId().equals(
                            updatedInvoice.getInvoiceId())) {

                invoices.set(i, updatedInvoice);

                repository.saveAll(invoices);

                return true;
            }
        }

        return false;
    }
}
