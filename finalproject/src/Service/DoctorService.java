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
import Repository.Repository;
import Repository.FileRepository;
import java.util.List;

public class DoctorService {

    private final Repository<Doctor> repository;

    public DoctorService() {
        this(new FileRepository<>("doctors.dat"));
    }

    public DoctorService(Repository<Doctor> repository) {
        if (repository == null) {
            throw new IllegalArgumentException(
                    "Repository cannot be null."
            );
        }
        this.repository = repository;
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

    public boolean activateDoctor(String id) {

        Doctor doctor = findDoctorById(id);

        if (doctor == null) {
            return false;
        }

        doctor.activate();

        return updateDoctor(doctor);
    }

    public boolean assignDepartment(String doctorId, String departmentId) {

        Doctor doctor = findDoctorById(doctorId);

        if (doctor == null) {
            return false;
        }

        Service.DepartmentService departmentService
                = new Service.DepartmentService();

        Model.Department department
                = departmentService.findDepartmentById(departmentId);

        if (department == null || !department.isActive()) {
            return false;
        }

        doctor.setDepartmentId(departmentId);

        return updateDoctor(doctor);
    }

    public String generateDoctorId() {

        List<Doctor> doctors = repository.findAll();

        int maxId = 0;

        for (Doctor doctor : doctors) {

            String id = doctor.getId();

            if (id != null && id.startsWith("DOC")) {

                try {
                    int number = Integer.parseInt(id.substring(3));

                    if (number > maxId) {
                        maxId = number;
                    }

                } catch (NumberFormatException e) {
                    // Ignore IDs that don't follow the DOC001 format.
                }
            }
        }

        return String.format("DOC%03d", maxId + 1);
    }
}
