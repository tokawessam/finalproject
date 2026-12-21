/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package Patterns;

import Model.Appointment;
import Service.AppointmentService;

public class AppointmentBookingWorkflow extends HospitalWorkflow {

    private final Appointment appointment;
    private final AppointmentService appointmentService;

    public AppointmentBookingWorkflow(
            Appointment appointment,
            AppointmentService appointmentService) {
        this.appointment = appointment;
        this.appointmentService = appointmentService;
    }

    @Override
    protected boolean validate() {
        return appointment != null
                && appointment.getAppointmentId() != null
                && !appointment.getAppointmentId().trim().isEmpty()
                && appointment.getPatient() != null
                && appointment.getDoctor() != null
                && appointment.getDateTime() != null
                && appointmentService != null;
    }

    @Override
    protected boolean process() {
        return appointmentService.bookAppointment(appointment);
    }
}

