/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Service;

import Model.MedicalTest;
import Repository.FileRepository;
import java.util.List;

/**
 *
 * @author moham
 */
public class MedicalTestService {

    private final FileRepository<MedicalTest> repository;

    public MedicalTestService() {
        repository = new FileRepository<>("medical_tests.dat");
    }

    public boolean addTestRequest(MedicalTest test) {

        if (test == null
                || test.getRequestId() == null
                || test.getPatient() == null
                || test.getDoctor() == null
                || test.getAppointmentId() == null
                || test.getTestName() == null
                || test.getTestName().trim().isEmpty()) {

            return false;
        }

        if (findTestById(test.getRequestId()) != null) {
            return false;
        }

        repository.add(test);
        return true;
    }

    public MedicalTest findTestById(String id) {

        if (id == null) {
            return null;
        }

        for (MedicalTest test : repository.findAll()) {

            if (test.getRequestId().equals(id)) {
                return test;
            }
        }

        return null;
    }

    public List<MedicalTest> getAllTests() {
        return repository.findAll();
    }

    public List<MedicalTest> getPatientTests(String patientId) {

        java.util.List<MedicalTest> result = new java.util.ArrayList<>();

        for (MedicalTest test : repository.findAll()) {

            if (test.getPatient().getId().equals(patientId)) {
                result.add(test);
            }
        }

        return result;
    }

    public boolean updateTestStatus(String requestId, String newStatus) {

        if (requestId == null || newStatus == null) {
            return false;
        }

        List<MedicalTest> tests = repository.findAll();

        for (MedicalTest test : tests) {

            if (test.getRequestId().equals(requestId)) {

                test.setStatus(newStatus);

                repository.saveAll(tests);

                return true;
            }
        }

        return false;
    }
}
