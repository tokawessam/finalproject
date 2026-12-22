/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Service;

/**
 *
 * @author lenovo
 */
import Model.MedicalRecord;
import Repository.Repository;
import Repository.FileRepository;

import java.util.ArrayList;
import java.util.List;

public class MedicalRecordService {

  private final Repository<MedicalRecord> repository;

public MedicalRecordService() {
    this(new FileRepository<>("medical_records.dat"));
}

public MedicalRecordService(Repository<MedicalRecord> repository) {
    if (repository == null) {
        throw new IllegalArgumentException("Repository cannot be null.");
    }
    this.repository = repository;
}

    public boolean addRecord(MedicalRecord record) {

        if (record == null
                || record.getRecordId() == null
                || record.getRecordId().trim().isEmpty()
                || record.getPatient() == null
                || record.getDoctor() == null) {
            return false;
        }

        if (findRecordById(record.getRecordId()) != null) {
            return false;
        }

        // Prevent duplicate records for the same appointment
        if (record.getAppointmentId() != null) {

            for (MedicalRecord existing : repository.findAll()) {

                if (record.getAppointmentId().equals(
                        existing.getAppointmentId())) {
                    return false;
                }
            }
        }

        repository.add(record);

        return true;
    }

    public MedicalRecord findRecordById(String id) {

        if (id == null) {
            return null;
        }

        for (MedicalRecord record : repository.findAll()) {

            if (record.getRecordId().equals(id)) {
                return record;
            }
        }

        return null;
    }

    public List<MedicalRecord> getAllRecords() {
        return repository.findAll();
    }

    public List<MedicalRecord> getPatientRecords(String patientId) {

        List<MedicalRecord> result = new ArrayList<>();

        for (MedicalRecord record : repository.findAll()) {

            if (record.getPatient().getId().equals(patientId)) {
                result.add(record);
            }
        }

        return result;
    }

    public boolean updateRecord(MedicalRecord updatedRecord) {

        if (updatedRecord == null) {
            return false;
        }

        List<MedicalRecord> records = repository.findAll();

        for (int i = 0; i < records.size(); i++) {

            if (records.get(i).getRecordId()
                    .equals(updatedRecord.getRecordId())) {

                records.set(i, updatedRecord);

                repository.saveAll(records);

                return true;
            }
        }

        return false;
    }
}
