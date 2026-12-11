/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Model;

/**
 *
 * @author lenovo
 */


import java.time.LocalDateTime;

public class Appointment implements java.io.Serializable {

    private String appointmentId;
    private Patient patient;
    private Doctor doctor;
    private LocalDateTime dateTime;
    private AppointmentStatus status;

    public Appointment(String appointmentId, Patient patient,
                       Doctor doctor, LocalDateTime dateTime) {

        this.appointmentId = appointmentId;
        this.patient = patient;
        this.doctor = doctor;
        this.dateTime = dateTime;
        this.status = AppointmentStatus.BOOKED;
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

    public LocalDateTime getDateTime() {
        return dateTime;
    }

    public AppointmentStatus getStatus() {
        return status;
    }

    public void setDateTime(LocalDateTime dateTime) {
        this.dateTime = dateTime;
    }

    public void setStatus(AppointmentStatus status) {
        this.status = status;
    }

    public void checkIn() {
        if (status == AppointmentStatus.BOOKED) {
            status = AppointmentStatus.CHECKED_IN;
        }
    }

    public void startConsultation() {
        if (status == AppointmentStatus.CHECKED_IN) {
            status = AppointmentStatus.IN_PROGRESS;
        }
    }

    public void complete() {
        if (status == AppointmentStatus.IN_PROGRESS) {
            status = AppointmentStatus.COMPLETED;
        }
    }

    public void cancel() {
        if (status == AppointmentStatus.BOOKED) {
            status = AppointmentStatus.CANCELLED;
        }
    }

    public void markNoShow() {
        if (status == AppointmentStatus.BOOKED) {
            status = AppointmentStatus.NO_SHOW;
        }
    }
}
