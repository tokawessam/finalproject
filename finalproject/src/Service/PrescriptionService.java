/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Service;

/**
 *
 * @author lenovo
 */
import Model.Prescription;
import Repository.FileRepository;

import java.util.ArrayList;
import java.util.List;

public class PrescriptionService {

    private FileRepository<Prescription> repository;

    public PrescriptionService() {
        repository = new FileRepository<>("prescriptions.dat");
    }

    public boolean addPrescription(Prescription prescription) {

        if (prescription == null
                || prescription.getPrescriptionId() == null) {
            return false;
        }

        if (prescription.getPatient() == null
                || prescription.getDoctor() == null
                || prescription.getMedication() == null) {
            return false;
        }

        if (findPrescriptionById(
                prescription.getPrescriptionId()) != null) {
            return false;
        }

        repository.add(prescription);

        return true;
    }

    public Prescription findPrescriptionById(String id) {

        if (id == null) {
            return null;
        }

        for (Prescription prescription : repository.findAll()) {

            if (prescription.getPrescriptionId().equals(id)) {
                return prescription;
            }
        }

        return null;
    }

    public List<Prescription> getAllPrescriptions() {
        return repository.findAll();
    }

    public List<Prescription> getPatientPrescriptions(String patientId) {

        List<Prescription> result = new ArrayList<>();

        for (Prescription prescription : repository.findAll()) {

            if (prescription.getPatient().getId().equals(patientId)) {
                result.add(prescription);
            }
        }

        return result;
    }

    public boolean updatePrescription(Prescription updatedPrescription) {

        if (updatedPrescription == null) {
            return false;
        }

        List<Prescription> prescriptions = repository.findAll();

        for (int i = 0; i < prescriptions.size(); i++) {

            if (prescriptions.get(i).getPrescriptionId()
                    .equals(updatedPrescription.getPrescriptionId())) {

                prescriptions.set(i, updatedPrescription);

                repository.saveAll(prescriptions);

                return true;
            }
        }

        return false;
    }
}