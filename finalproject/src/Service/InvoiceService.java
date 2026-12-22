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
import Model.InvoiceStatus;
import Repository.FileRepository;

import java.util.ArrayList;
import java.util.List;

public class InvoiceService {

    private FileRepository<Invoice> repository;

    public InvoiceService() {
        repository = new FileRepository<>("invoices.dat");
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
