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
    private DoctorScheduleService scheduleService
            = new DoctorScheduleService();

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

        // Check doctor's working hours
        if (!isWithinDoctorWorkingHours(appointment)) {
            return false;
        }

        // Retrieve doctor's schedule
        LocalDateTime newStart = appointment.getDateTime();

        String day = newStart.getDayOfWeek().getDisplayName(
                java.time.format.TextStyle.FULL,
                java.util.Locale.ENGLISH
        );

        Model.DoctorSchedule schedule
                = scheduleService.findSchedule(doctor.getId(), day);

        if (schedule == null || !schedule.isWorking()) {
            return false;
        }

        // Check for duplicate appointment ID
        if (findAppointmentById(appointment.getAppointmentId()) != null) {
            return false;
        }

        // Calculate appointment end time
        LocalDateTime newEnd = newStart.plusMinutes(
                schedule.getAppointmentDuration()
        );

        // Check for overlapping appointments
        for (Appointment existing : repository.findAll()) {

            boolean activeAppointment
                    = existing.getStatus() == AppointmentStatus.BOOKED
                    || existing.getStatus() == AppointmentStatus.CHECKED_IN
                    || existing.getStatus() == AppointmentStatus.IN_PROGRESS;

            if (!activeAppointment) {
                continue;
            }

            LocalDateTime oldStart = existing.getDateTime();

            LocalDateTime oldEnd = oldStart.plusMinutes(
                    existing.getDoctor().getAppointmentDuration()
            );

            boolean overlap
                    = newStart.isBefore(oldEnd)
                    && oldStart.isBefore(newEnd);

            boolean sameDoctor
                    = existing.getDoctor().getId().equals(doctor.getId());

            boolean samePatient
                    = existing.getPatient().getId().equals(patient.getId());

            if (overlap && (sameDoctor || samePatient)) {
                return false;
            }
        }

        // Save appointment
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

        if (appointment.getStatus() == AppointmentStatus.CANCELLED
                || appointment.getStatus() == AppointmentStatus.COMPLETED
                || appointment.getStatus() == AppointmentStatus.NO_SHOW) {
            return false;
        }

        appointment.cancel();

        if (appointment.getStatus() != AppointmentStatus.CANCELLED) {
            return false;
        }

        return saveAppointmentStatus(appointment);
    }

    public boolean checkInAppointment(String id) {
        return transitionAppointment(
                id,
                AppointmentStatus.BOOKED,
                AppointmentStatus.CHECKED_IN,
                Appointment::checkIn
        );
    }

    private boolean saveAppointmentStatus(Appointment updatedAppointment) {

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

    public boolean updateAppointment(Appointment updatedAppointment) {

        if (updatedAppointment == null
                || updatedAppointment.getAppointmentId() == null
                || updatedAppointment.getPatient() == null
                || updatedAppointment.getDoctor() == null
                || updatedAppointment.getDateTime() == null) {
            return false;
        }

        Patient patient = updatedAppointment.getPatient();
        Doctor doctor = updatedAppointment.getDoctor();

        if (!patient.isActive() || !doctor.isActive()) {
            return false;
        }

        if (!updatedAppointment.getDateTime().isAfter(LocalDateTime.now())) {
            return false;
        }

        if (!isWithinDoctorWorkingHours(updatedAppointment)) {
            return false;
        }

        List<Appointment> appointments = repository.findAll();

        int appointmentIndex = -1;

        // Find the existing appointment
        for (int i = 0; i < appointments.size(); i++) {

            if (appointments.get(i).getAppointmentId()
                    .equals(updatedAppointment.getAppointmentId())) {

                appointmentIndex = i;
                break;
            }
        }

        if (appointmentIndex == -1) {
            return false;
        }

        LocalDateTime newStart = updatedAppointment.getDateTime();

        String day = newStart.getDayOfWeek().getDisplayName(
                java.time.format.TextStyle.FULL,
                java.util.Locale.ENGLISH
        );

        Model.DoctorSchedule schedule
                = scheduleService.findSchedule(doctor.getId(), day);

        if (schedule == null || !schedule.isWorking()) {
            return false;
        }

        LocalDateTime newEnd = newStart.plusMinutes(
                schedule.getAppointmentDuration()
        );

        // Check conflicts with other active appointments
        for (int i = 0; i < appointments.size(); i++) {

            if (i == appointmentIndex) {
                continue;
            }

            Appointment existing = appointments.get(i);

            boolean activeAppointment
                    = existing.getStatus() == AppointmentStatus.BOOKED
                    || existing.getStatus() == AppointmentStatus.CHECKED_IN
                    || existing.getStatus() == AppointmentStatus.IN_PROGRESS;

            if (!activeAppointment) {
                continue;
            }

            LocalDateTime oldStart = existing.getDateTime();

            LocalDateTime oldEnd = oldStart.plusMinutes(
                    existing.getDoctor().getAppointmentDuration()
            );

            boolean overlap
                    = newStart.isBefore(oldEnd)
                    && oldStart.isBefore(newEnd);

            boolean sameDoctor
                    = existing.getDoctor().getId().equals(doctor.getId());

            boolean samePatient
                    = existing.getPatient().getId().equals(patient.getId());

            if (overlap && (sameDoctor || samePatient)) {
                return false;
            }
        }

        // Replace and save the updated appointment
        appointments.set(appointmentIndex, updatedAppointment);

        repository.saveAll(appointments);

        return true;
    }

    // State Pattern Integration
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

        return saveAppointmentStatus(appointment);
    }

    private boolean isWithinDoctorWorkingHours(Appointment appointment) {

        Doctor doctor = appointment.getDoctor();

        LocalDateTime dateTime = appointment.getDateTime();

        // Get weekday, e.g. Monday
        String day = dateTime.getDayOfWeek().getDisplayName(
                java.time.format.TextStyle.FULL,
                java.util.Locale.ENGLISH
        );

        // Find doctor's schedule for that day
        Model.DoctorSchedule schedule
                = scheduleService.findSchedule(doctor.getId(), day);

        // No schedule or doctor not working
        if (schedule == null || !schedule.isWorking()) {
            return false;
        }

        try {

            java.time.LocalTime start
                    = java.time.LocalTime.parse(schedule.getStartTime());

            java.time.LocalTime end
                    = java.time.LocalTime.parse(schedule.getEndTime());

            // Appointment duration from the saved schedule
            int duration = schedule.getAppointmentDuration();

            java.time.LocalTime appointmentStart
                    = dateTime.toLocalTime();

            java.time.LocalTime appointmentEnd
                    = appointmentStart.plusMinutes(duration);

            // Appointment must fit entirely inside working hours
            return !appointmentStart.isBefore(start)
                    && !appointmentEnd.isAfter(end);

        } catch (Exception e) {
            return false;
        }
    }
}
