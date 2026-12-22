/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */


package Service;

import Model.Department;
import Repository.Repository;
import Repository.FileRepository;
import java.util.List;

public class DepartmentService {

    private final Repository<Department> repository;

    public DepartmentService() {
        this(new FileRepository<>("departments.dat"));
    }

    public DepartmentService(Repository<Department> repository) {
        if (repository == null) {
            throw new IllegalArgumentException(
                    "Repository cannot be null."
            );
        }
        this.repository = repository;
    }

    public boolean addDepartment(Department department) {

        if (department == null) {
            return false;
        }

        if (department.getDepartmentId() == null
                || department.getDepartmentId().isEmpty()) {
            return false;
        }

        if (findDepartmentById(department.getDepartmentId()) != null) {
            return false;
        }

        repository.add(department);

        return true;
    }

    public Department findDepartmentById(String id) {

        for (Department department : repository.findAll()) {

            if (department.getDepartmentId().equals(id)) {
                return department;
            }
        }

        return null;
    }

    public List<Department> getAllDepartments() {
        return repository.findAll();
    }

    public String generateDepartmentId() {

        int nextId = 1;

        for (Department department : repository.findAll()) {

            String id = department.getDepartmentId();

            if (id != null && id.startsWith("DEP")) {

                try {
                    int number = Integer.parseInt(id.substring(3));

                    if (number >= nextId) {
                        nextId = number + 1;
                    }

                } catch (NumberFormatException e) {
                    // Ignore IDs that don't follow the DEP001 format
                }
            }
        }

        return String.format("DEP%03d", nextId);
    }

    public boolean updateDepartment(Department updatedDepartment) {

        if (updatedDepartment == null) {
            return false;
        }

        List<Department> departments = repository.findAll();

        for (Department department : departments) {

            if (department.getDepartmentId().equals(
                    updatedDepartment.getDepartmentId())) {

                department.setDepartmentName(
                        updatedDepartment.getDepartmentName());

                department.setDescription(
                        updatedDepartment.getDescription());

                repository.saveAll(departments);

                return true;
            }
        }

        return false;
    }

    public boolean toggleDepartmentStatus(String departmentId) {

        List<Department> departments = repository.findAll();

        for (Department department : departments) {

            if (department.getDepartmentId().equals(departmentId)) {

                if (department.isActive()) {
                    department.deactivate();
                } else {
                    department.activate();
                }

                repository.saveAll(departments);
                return true;
            }
        }

        return false;
    }
}
