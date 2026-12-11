/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Model;

/**
 *
 * @author lenovo
 */

import java.time.LocalDate;

public class Patient extends Person {

    private LocalDate dateOfBirth;
    private String emergencyContact;
    private boolean active;

    public Patient(String id, String name, String phone,
                   String address, LocalDate dateOfBirth,
                   String emergencyContact) {

        super(id, name, phone, address);

        this.dateOfBirth = dateOfBirth;
        this.emergencyContact = emergencyContact;
        this.active = true;
    }

    public LocalDate getDateOfBirth() {
        return dateOfBirth;
    }

    public String getEmergencyContact() {
        return emergencyContact;
    }

    public boolean isActive() {
        return active;
    }

    public void setDateOfBirth(LocalDate dateOfBirth) {
        this.dateOfBirth = dateOfBirth;
    }

    public void setEmergencyContact(String emergencyContact) {
        this.emergencyContact = emergencyContact;
    }

    public void deactivate() {
        active = false;
    }

    public void activate() {
        active = true;
    }

    @Override
    public String getRole() {
        return "Patient";
    }

    @Override
    public String toString() {
        return "Patient ID: " + getId()
                + "\nName: " + getName()
                + "\nPhone: " + getPhone()
                + "\nAddress: " + getAddress()
                + "\nDate of Birth: " + dateOfBirth
                + "\nEmergency Contact: " + emergencyContact
                + "\nActive: " + active;
    }
}
