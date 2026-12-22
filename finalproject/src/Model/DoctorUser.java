/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Model;

/**
 *
 * @author lenovo
 */
public class DoctorUser extends User {

    private static final long serialVersionUID = 1L;

    private String doctorId;

    public DoctorUser(String id, String username,
            String password, String name) {

        super(id, username, password, name);
    }

    public String getDoctorId() {
        return doctorId;
    }

    public void setDoctorId(String doctorId) {
        this.doctorId = doctorId;
    }

    @Override
    public String getRole() {
        return "DOCTOR";
    }
}
