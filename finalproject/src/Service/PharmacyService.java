/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Service;

/**
 *
 * @author lenovo
 */
import Model.Medication;
import Model.Prescription;
import Model.Invoice;
import Repository.FileRepository;

import java.util.ArrayList;
import java.util.List;

public class PharmacyService {

    private FileRepository<Medication> medicationRepository;
    private PrescriptionService prescriptionService;
    private InvoiceService invoiceService;

    public PharmacyService() {
        medicationRepository
                = new FileRepository<>("medications.dat");

        prescriptionService = new PrescriptionService();
        invoiceService = new InvoiceService();
    }

    public boolean addMedication(Medication medication) {

        if (medication == null
                || medication.getMedicationId() == null) {
            return false;
        }

        if (findMedicationById(medication.getMedicationId()) != null) {
            return false;
        }

        medicationRepository.add(medication);

        return true;
    }

    public Medication findMedicationById(String id) {

        if (id == null) {
            return null;
        }

        for (Medication medication : medicationRepository.findAll()) {

            if (medication.getMedicationId().equals(id)) {
                return medication;
            }
        }

        return null;
    }

    public List<Medication> getAllMedications() {
        return medicationRepository.findAll();
    }

    public boolean addStock(String medicationId, int quantity) {

        if (quantity <= 0) {
            return false;
        }

        Medication medication = findMedicationById(medicationId);

        if (medication == null) {
            return false;
        }

        medication.addStock(quantity);

        return updateMedication(medication);
    }

    // Dispense all remaining quantity.
    public boolean dispensePrescription(String prescriptionId) {

        Prescription prescription
                = prescriptionService.findPrescriptionById(prescriptionId);

        if (prescription == null) {
            return false;
        }

        return dispensePrescription(
                prescriptionId,
                prescription.getRemainingQuantity()
        );
    }

// Dispense a specific quantity and generate its invoice.
    public boolean dispensePrescription(
            String prescriptionId, int quantity) {

        Prescription prescription
                = prescriptionService.findPrescriptionById(prescriptionId);

        if (prescription == null) {
            return false;
        }

        if (quantity <= 0
                || quantity > prescription.getRemainingQuantity()) {
            return false;
        }

        Medication medication = findMedicationById(
                prescription.getMedication().getMedicationId()
        );

        if (medication == null || medication.getQuantity() < quantity) {
            return false;
        }

        // Calculate this batch's invoice.
        double subtotal = medication.getPrice() * quantity;

        if (!Double.isFinite(subtotal) || subtotal < 0) {
            return false;
        }

        // Deduct medication from inventory.
        if (!medication.dispense(quantity)) {
            return false;
        }

        if (!updateMedication(medication)) {
            medication.addStock(quantity);
            return false;
        }

        // Update the prescription.
        prescription.recordDispensing(quantity);

        if (!prescriptionService.updatePrescription(prescription)) {
            medication.addStock(quantity);
            updateMedication(medication);
            return false;
        }

        // Create a separate invoice for this batch.
        Invoice invoice = new Invoice(
                generateInvoiceId(),
                prescription.getPatient(),
                subtotal,
                0
        );

        try {

            if (invoiceService.addInvoice(invoice)) {
                return true;
            }

        } catch (RuntimeException e) {
            System.err.println(
                    "Invoice creation failed: " + e.getMessage()
            );
        }

        // Roll back if invoice creation fails.
        prescription.rollbackDispensing(quantity);
        prescriptionService.updatePrescription(prescription);

        medication.addStock(quantity);
        updateMedication(medication);

        return false;
    }

    public boolean updateMedication(Medication updatedMedication) {

        if (updatedMedication == null) {
            return false;
        }

        List<Medication> medications
                = medicationRepository.findAll();

        for (int i = 0; i < medications.size(); i++) {

            if (medications.get(i).getMedicationId()
                    .equals(updatedMedication.getMedicationId())) {

                medications.set(i, updatedMedication);

                medicationRepository.saveAll(medications);

                return true;
            }
        }

        return false;
    }

    public List<Medication> getLowStockMedications() {

        List<Medication> result = new ArrayList<>();

        for (Medication medication : medicationRepository.findAll()) {

            if (medication.isLowStock()) {
                result.add(medication);
            }
        }

        return result;
    }

    public boolean closeRemainingPrescription(String prescriptionId) {

        Prescription prescription
                = prescriptionService.findPrescriptionById(prescriptionId);

        if (prescription == null
                || prescription.getRemainingQuantity() <= 0) {
            return false;
        }

        prescription.closeRemainingQuantity();

        return prescriptionService.updatePrescription(prescription);
    }

    private String generateInvoiceId() {

        int highestNumber = 0;

        for (Model.Invoice invoice : invoiceService.getAllInvoices()) {

            String id = invoice.getInvoiceId();

            if (id != null && id.matches("INV\\d{1,9}")) {
                int number = Integer.parseInt(id.substring(3));

                if (number > highestNumber) {
                    highestNumber = number;
                }
            }
        }

        return String.format("INV%03d", highestNumber + 1);
    }
}
