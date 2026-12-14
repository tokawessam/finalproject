/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Model;

/**
 *
 * @author lenovo
 */
public class Doctor extends Person {

    private String specialty;
    private String departmentId;
    private double consultationFee;
    private boolean active;
    private int appointmentDuration = 30;
    private static final long serialVersionUID = 1L;

    public Doctor(String id, String name, String phone,
            String address, String specialty,
            double consultationFee) {

        super(id, name, phone, address);

        this.specialty = specialty;
        this.consultationFee = consultationFee;
        this.active = true;
    }

    public String getDepartmentId() {
        return departmentId;
    }

    public void setDepartmentId(String departmentId) {
        this.departmentId = departmentId;
    }

    public String getSpecialty() {
        return specialty;
    }

    public double getConsultationFee() {
        return consultationFee;
    }

    public boolean isActive() {
        return active;
    }

    public void setSpecialty(String specialty) {
        this.specialty = specialty;
    }

    public void setConsultationFee(double consultationFee) {
        this.consultationFee = consultationFee;
    }

    public void deactivate() {
        active = false;
    }

    public void activate() {
        active = true;
    }

    @Override
    public String getRole() {
        return "Doctor";
    }

    @Override
    public String toString() {
        return "Doctor ID: " + getId()
                + "\nName: " + getName()
                + "\nPhone: " + getPhone()
                + "\nSpecialty: " + specialty
                + "\nConsultation Fee: " + consultationFee
                + "\nActive: " + active;
    }

    public int getAppointmentDuration() {
        return appointmentDuration;
    }

    public void setAppointmentDuration(int duration) {

        if (duration <= 0) {
            throw new IllegalArgumentException(
                    "Appointment duration must be positive."
            );
        }

        appointmentDuration = duration;
    }
}
