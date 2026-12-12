/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Service;

/**
 *
 * @author lenovo
 */

import Model.Appointment;
import Model.AppointmentStatus;
import Model.Patient;
import Model.Doctor;
import Repository.FileRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.function.Consumer;

public class AppointmentService {

    private FileRepository<Appointment> repository;

    public AppointmentService() {
        repository = new FileRepository<>("appointments.dat");
    }

    public boolean bookAppointment(Appointment appointment) {

        if (appointment == null) {
            return false;
        }

        Patient patient = appointment.getPatient();
        Doctor doctor = appointment.getDoctor();

        if (patient == null || doctor == null) {
            return false;
        }

        if (!patient.isActive() || !doctor.isActive()) {
            return false;
        }

        if (appointment.getDateTime() == null
                || !appointment.getDateTime().isAfter(LocalDateTime.now())) {
            return false;
        }

        if (findAppointmentById(appointment.getAppointmentId()) != null) {
            return false;
        }

      for (Appointment existing : repository.findAll()) {

    boolean activeAppointment =
            existing.getStatus() == AppointmentStatus.BOOKED
            || existing.getStatus() == AppointmentStatus.CHECKED_IN
            || existing.getStatus() == AppointmentStatus.IN_PROGRESS;

    if (!activeAppointment) {
        continue;
    }

    LocalDateTime newStart = appointment.getDateTime();

    LocalDateTime newEnd = newStart.plusMinutes(
            doctor.getAppointmentDuration()
    );

    LocalDateTime oldStart = existing.getDateTime();

    LocalDateTime oldEnd = oldStart.plusMinutes(
            existing.getDoctor().getAppointmentDuration()
    );

    boolean overlap =
            newStart.isBefore(oldEnd)
            && oldStart.isBefore(newEnd);

    boolean sameDoctor =
            existing.getDoctor().getId().equals(doctor.getId());

    boolean samePatient =
            existing.getPatient().getId().equals(patient.getId());

    if (overlap && (sameDoctor || samePatient)) {
        return false;
    }
}

        repository.add(appointment);

        return true;
    }

    public Appointment findAppointmentById(String id) {

        for (Appointment appointment : repository.findAll()) {

            if (appointment.getAppointmentId().equals(id)) {
                return appointment;
            }
        }

        return null;
    }

    public List<Appointment> getAllAppointments() {
        return repository.findAll();
    }

    public boolean cancelAppointment(String id) {

        Appointment appointment = findAppointmentById(id);

        if (appointment == null) {
            return false;
        }

        appointment.cancel();

        if (appointment.getStatus() != AppointmentStatus.CANCELLED) {
            return false;
        }

        return updateAppointment(appointment);
    }

    public boolean updateAppointment(Appointment updatedAppointment) {

        List<Appointment> appointments = repository.findAll();

        for (int i = 0; i < appointments.size(); i++) {

            if (appointments.get(i).getAppointmentId()
                    .equals(updatedAppointment.getAppointmentId())) {

                appointments.set(i, updatedAppointment);

                repository.saveAll(appointments);

                return true;
            }
        }

        return false;
    }
    
    // State Pattern Integration

public boolean checkInAppointment(String id) {
    return transitionAppointment(
            id,
            AppointmentStatus.BOOKED,
            AppointmentStatus.CHECKED_IN,
            Appointment::checkIn
    );
}

public boolean startConsultation(String id) {
    return transitionAppointment(
            id,
            AppointmentStatus.CHECKED_IN,
            AppointmentStatus.IN_PROGRESS,
            Appointment::startConsultation
    );
}

public boolean completeAppointment(String id) {
    return transitionAppointment(
            id,
            AppointmentStatus.IN_PROGRESS,
            AppointmentStatus.COMPLETED,
            Appointment::complete
    );
}

public boolean markAppointmentNoShow(String id) {
    return transitionAppointment(
            id,
            AppointmentStatus.BOOKED,
            AppointmentStatus.NO_SHOW,
            Appointment::markNoShow
    );
}


// Common State Transition Method

private boolean transitionAppointment(
        String id,
        AppointmentStatus expectedStatus,
        AppointmentStatus newStatus,
        Consumer<Appointment> action) {

    Appointment appointment = findAppointmentById(id);

    if (appointment == null) {
        return false;
    }

    if (appointment.getStatus() != expectedStatus) {
        return false;
    }

    action.accept(appointment);

    if (appointment.getStatus() != newStatus) {
        return false;
    }

    return updateAppointment(appointment);
}
}
