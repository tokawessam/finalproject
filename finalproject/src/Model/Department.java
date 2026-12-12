/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Model;

/**
 *
 * @author lenovo
 */


public class Department implements java.io.Serializable{

    private String departmentId;
    private String departmentName;
    private String description;
    private boolean active;
    private static final long serialVersionUID = 1L;

    public Department(String departmentId, String departmentName,
                      String description) {

        this.departmentId = departmentId;
        this.departmentName = departmentName;
        this.description = description;
        this.active = true;
    }

    public String getDepartmentId() {
        return departmentId;
    }

    public String getDepartmentName() {
        return departmentName;
    }

    public String getDescription() {
        return description;
    }

    public boolean isActive() {
        return active;
    }

    public void setDepartmentName(String departmentName) {
        this.departmentName = departmentName;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void deactivate() {
        active = false;
    }

    public void activate() {
        active = true;
    }

    @Override
    public String toString() {
        return departmentName;
    }
}
