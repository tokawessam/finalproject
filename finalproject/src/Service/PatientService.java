/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Service;

/**
 *
 * @author lenovo
 */

import Model.Patient;
import Repository.Repository;
import Repository.FileRepository;
import java.util.List;

public class PatientService {

    private final Repository<Patient> repository;

    public PatientService() {
        this(new FileRepository<>("patients.dat"));
    }

    public PatientService(Repository<Patient> repository) {

        if (repository == null) {
            throw new IllegalArgumentException(
                    "Repository cannot be null."
            );
        }

        this.repository = repository;
    }

    public boolean addPatient(Patient patient) {

        if (patient == null) {
            return false;
        }

        if (patient.getId() == null || patient.getId().isEmpty()) {
            return false;
        }

        if (findPatientById(patient.getId()) != null) {
            return false;
        }

        repository.add(patient);

        return true;
    }

    public Patient findPatientById(String id) {

        for (Patient patient : repository.findAll()) {

            if (patient.getId().equals(id)) {
                return patient;
            }
        }

        return null;
    }

    public List<Patient> getAllPatients() {
        return repository.findAll();
    }

    public boolean updatePatient(Patient updatedPatient) {

        if (updatedPatient == null) {
            return false;
        }

        List<Patient> patients = repository.findAll();

        for (int i = 0; i < patients.size(); i++) {

            if (patients.get(i).getId()
                    .equals(updatedPatient.getId())) {

                patients.set(i, updatedPatient);

                repository.saveAll(patients);

                return true;
            }
        }

        return false;
    }

    public boolean deactivatePatient(String id) {

        Patient patient = findPatientById(id);

        if (patient == null) {
            return false;
        }

        patient.deactivate();

        return updatePatient(patient);
    }
}