/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Service;

/**
 *
 * @author lenovo
 */


import Model.Doctor;
import Repository.FileRepository;
import java.util.List;

public class DoctorService {

    private FileRepository<Doctor> repository;

    public DoctorService() {
        repository = new FileRepository<>("doctors.dat");
    }

    public boolean addDoctor(Doctor doctor) {

        if (doctor == null) {
            return false;
        }

        if (doctor.getId() == null || doctor.getId().isEmpty()) {
            return false;
        }

        if (doctor.getConsultationFee() < 0) {
            return false;
        }

        if (findDoctorById(doctor.getId()) != null) {
            return false;
        }

        repository.add(doctor);

        return true;
    }

    public Doctor findDoctorById(String id) {

        for (Doctor doctor : repository.findAll()) {

            if (doctor.getId().equals(id)) {
                return doctor;
            }
        }

        return null;
    }

    public List<Doctor> getAllDoctors() {
        return repository.findAll();
    }

    public boolean updateDoctor(Doctor updatedDoctor) {

        if (updatedDoctor == null) {
            return false;
        }

        List<Doctor> doctors = repository.findAll();

        for (int i = 0; i < doctors.size(); i++) {

            if (doctors.get(i).getId()
                    .equals(updatedDoctor.getId())) {

                doctors.set(i, updatedDoctor);

                repository.saveAll(doctors);

                return true;
            }
        }

        return false;
    }

    public boolean deactivateDoctor(String id) {

        Doctor doctor = findDoctorById(id);

        if (doctor == null) {
            return false;
        }

        doctor.deactivate();

        return updateDoctor(doctor);
    }
}