/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Model;

/**
 *
 * @author lenovo
 */


import java.io.Serializable;
import java.time.LocalDateTime;

public class Appointment implements Serializable {

    private static final long serialVersionUID = 1L;

    private String appointmentId;
    private Patient patient;
    private Doctor doctor;
    private LocalDateTime dateTime;

    private AppointmentState state;

    public Appointment(String appointmentId, Patient patient,
                       Doctor doctor, LocalDateTime dateTime) {

        this.appointmentId = appointmentId;
        this.patient = patient;
        this.doctor = doctor;
        this.dateTime = dateTime;

        this.state = new BookedState();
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
        return state.getStatus();
    }

    public void setDateTime(LocalDateTime dateTime) {
        this.dateTime = dateTime;
    }

    public void setState(AppointmentState state) {
        if (state != null) {
            this.state = state;
        }
    }

    // Used for compatibility with existing code
    public void setStatus(AppointmentStatus status) {

    if (status == null) {
        return;
    }

    switch (status) {

        case BOOKED:
            state = new BookedState();
            break;

        case CHECKED_IN:
            state = new CheckedInState();
            break;

        case IN_PROGRESS:
            state = new InProgressState();
            break;

        case COMPLETED:
            state = new CompletedState();
            break;

        case CANCELLED:
            state = new CancelledState();
            break;

        case NO_SHOW:
            state = new NoShowState();
            break;
    }
}

    public void checkIn() {
        state.checkIn(this);
    }

    public void startConsultation() {
        state.startConsultation(this);
    }

    public void complete() {
        state.complete(this);
    }

    public void cancel() {
        state.cancel(this);
    }

    public void markNoShow() {
        state.markNoShow(this);
    }
}
