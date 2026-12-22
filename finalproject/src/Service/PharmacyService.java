/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Service;

import Model.Medication;
import Model.Prescription;
import Repository.Repository;
import Repository.FileRepository;

import java.util.ArrayList;
import java.util.List;

public class PharmacyService {

    private final Repository<Medication> medicationRepository;
    private final PrescriptionService prescriptionService;
    private final InvoiceService invoiceService;

    public PharmacyService() {
        this(
                new FileRepository<>("medications.dat"),
                new PrescriptionService(),
                new InvoiceService()
        );
    }

    public PharmacyService(
            Repository<Medication> medicationRepository,
            PrescriptionService prescriptionService,
            InvoiceService invoiceService) {

        if (medicationRepository == null
                || prescriptionService == null
                || invoiceService == null) {
            throw new IllegalArgumentException(
                    "Dependencies cannot be null."
            );
        }

        this.medicationRepository = medicationRepository;
        this.prescriptionService = prescriptionService;
        this.invoiceService = invoiceService;
    }

    public boolean addMedication(Medication medication) {

        if (medication == null
                || medication.getMedicationId() == null) {
            return false;
        }

        if (findMedicationById(
                medication.getMedicationId()) != null) {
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

            if (medication != null
                    && medication.getMedicationId() != null
                    && medication.getMedicationId().equals(id)) {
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

        Prescription prescription =
                prescriptionService.findPrescriptionById(prescriptionId);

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

        Prescription prescription =
                prescriptionService.findPrescriptionById(prescriptionId);

        if (prescription == null
                || prescription.getMedication() == null) {
            return false;
        }

        if (quantity <= 0
                || quantity > prescription.getRemainingQuantity()) {
            return false;
        }

        String medicationId =
                prescription.getMedication().getMedicationId();

        Medication medication = findMedicationById(medicationId);

        if (medication == null
                || medication.getQuantity() < quantity) {
            return false;
        }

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

        // Create invoice through InvoiceService.
        try {

            if (invoiceService.createInvoiceForDispensedPrescription(
                    prescription, subtotal)) {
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

        if (updatedMedication == null
                || updatedMedication.getMedicationId() == null) {
            return false;
        }

        List<Medication> medications =
                medicationRepository.findAll();

        for (int i = 0; i < medications.size(); i++) {

            Medication current = medications.get(i);

            if (current != null
                    && current.getMedicationId() != null
                    && current.getMedicationId().equals(
                            updatedMedication.getMedicationId())) {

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

            if (medication != null && medication.isLowStock()) {
                result.add(medication);
            }
        }

        return result;
    }

    public boolean closeRemainingPrescription(String prescriptionId) {

        Prescription prescription =
                prescriptionService.findPrescriptionById(prescriptionId);

        if (prescription == null
                || prescription.getRemainingQuantity() <= 0) {
            return false;
        }

        prescription.closeRemainingQuantity();

        return prescriptionService.updatePrescription(prescription);
    }
}
