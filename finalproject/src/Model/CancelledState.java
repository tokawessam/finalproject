/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Model;

/**
 *
 * @author lenovo
 */

public class CancelledState implements AppointmentState {

    private static final long serialVersionUID = 1L;

    @Override
    public AppointmentStatus getStatus() {
        return AppointmentStatus.CANCELLED;
    }

    @Override
    public void checkIn(Appointment appointment) {
    }

    @Override
    public void startConsultation(Appointment appointment) {
    }

    @Override
    public void complete(Appointment appointment) {
    }

    @Override
    public void cancel(Appointment appointment) {
    }

    @Override
    public void markNoShow(Appointment appointment) {
    }
}