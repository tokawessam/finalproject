/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Model;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 *
 * @author moham
 */

public class MedicalTest implements Serializable {

    private static final long serialVersionUID = 1L;

    private String requestId;
    private String appointmentId;
    private Patient patient;
    private Doctor doctor;
    private String testName;
    private String details;
    private LocalDateTime requestDate;
    private String status;

    public MedicalTest(
            String requestId,
            String appointmentId,
            Patient patient,
            Doctor doctor,
            String testName,
            String details) {

        this.requestId = requestId;
        this.appointmentId = appointmentId;
        this.patient = patient;
        this.doctor = doctor;
        this.testName = testName;
        this.details = details;
        this.requestDate = LocalDateTime.now();
        this.status = "Pending";
    }

    public String getRequestId() {
        return requestId;
    }

    public String getAppointmentId() {
        return appointmentId;
    }

    public Patient getPatient() {
        return patient;
    }

    public Doctor getDoctor() {
        return doctor;
    }

    public String getTestName() {
        return testName;
    }

    public String getDetails() {
        return details;
    }

    public LocalDateTime getRequestDate() {
        return requestDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
