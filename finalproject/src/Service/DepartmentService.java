/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Service;

/**
 *
 * @author lenovo
 */

import Model.Department;
import Repository.FileRepository;
import java.util.List;

public class DepartmentService {

    private FileRepository<Department> repository;

    public DepartmentService() {
        repository = new FileRepository<>("departments.dat");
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
}
