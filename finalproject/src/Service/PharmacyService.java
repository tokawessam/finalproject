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
import Repository.FileRepository;

import java.util.ArrayList;
import java.util.List;

public class PharmacyService {

    private FileRepository<Medication> medicationRepository;
    private PrescriptionService prescriptionService;

    public PharmacyService() {
        medicationRepository =
                new FileRepository<>("medications.dat");

        prescriptionService = new PrescriptionService();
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

   public boolean dispensePrescription(String prescriptionId) {

    Prescription prescription =
            prescriptionService.findPrescriptionById(prescriptionId);

    if (prescription == null || prescription.isDispensed()) {
        return false;
    }

    Medication medication = findMedicationById(
            prescription.getMedication().getMedicationId()
    );

    if (medication == null) {
        return false;
    }

    int quantity = prescription.getPrescribedQuantity();

    if (medication.getQuantity() < quantity) {
        return false;
    }

    medication.dispense(quantity);

    if (!updateMedication(medication)) {
        return false;
    }

    prescription.markAsDispensed();

    if (!prescriptionService.updatePrescription(prescription)) {
        medication.addStock(quantity);
        updateMedication(medication);
        return false;
    }

    return true;
}
    public boolean updateMedication(Medication updatedMedication) {

        if (updatedMedication == null) {
            return false;
        }

        List<Medication> medications =
                medicationRepository.findAll();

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
}
