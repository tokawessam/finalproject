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

        if (invoice == null || invoice.getInvoiceId() == null) {
            return false;
        }

        if (invoice.getPatient() == null) {
            return false;
        }

        if (invoice.getTotal() < 0) {
            return false;
        }

        if (findInvoiceById(invoice.getInvoiceId()) != null) {
            return false;
        }

        repository.add(invoice);

        return true;
    }

    public Invoice findInvoiceById(String id) {

        if (id == null) {
            return null;
        }

        for (Invoice invoice : repository.findAll()) {

            if (invoice.getInvoiceId().equals(id)) {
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

        for (Invoice invoice : repository.findAll()) {

            if (invoice.getPatient().getId().equals(patientId)) {
                result.add(invoice);
            }
        }

        return result;
    }

    public List<Invoice> getUnpaidInvoices() {

        List<Invoice> result = new ArrayList<>();

        for (Invoice invoice : repository.findAll()) {

            if (invoice.getStatus() != InvoiceStatus.PAID) {
                result.add(invoice);
            }
        }

        return result;
    }

    public boolean updateInvoice(Invoice updatedInvoice) {

        if (updatedInvoice == null) {
            return false;
        }

        List<Invoice> invoices = repository.findAll();

        for (int i = 0; i < invoices.size(); i++) {

            if (invoices.get(i).getInvoiceId()
                    .equals(updatedInvoice.getInvoiceId())) {

                invoices.set(i, updatedInvoice);

                repository.saveAll(invoices);

                return true;
            }
        }

        return false;
    }
}