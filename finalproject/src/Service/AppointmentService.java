/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Service;

import Model.Appointment;
import Model.AppointmentStatus;
import Model.Patient;
import Model.Doctor;
import Repository.Repository;
import Repository.FileRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.function.Consumer;

public class AppointmentService {

<<<<<<< HEAD
    private FileRepository<Appointment> repository;
    private ActivityLogService activityLogService
            = new ActivityLogService();
=======
   private final Repository<Appointment> repository;
>>>>>>> 82029ee8980accddfb4f6821d5879d3ff9b83e69

private DoctorScheduleService scheduleService =
        new DoctorScheduleService();

public AppointmentService() {
    this(new FileRepository<>("appointments.dat"));
}

public AppointmentService(Repository<Appointment> repository) {
    if (repository == null) {
        throw new IllegalArgumentException("Repository cannot be null.");
    }
<<<<<<< HEAD
=======
    this.repository = repository;
}
private boolean areRegisteredAndActive(
        Patient patient,
        Doctor doctor) {
>>>>>>> 82029ee8980accddfb4f6821d5879d3ff9b83e69

    private boolean areRegisteredAndActive(
            Patient patient,
            Doctor doctor) {

        if (patient == null || doctor == null) {
            return false;
        }

        if (patient.getId() == null || patient.getId().trim().isEmpty()
                || doctor.getId() == null || doctor.getId().trim().isEmpty()) {
            return false;
        }

        Patient registeredPatient
                = new PatientService().findPatientById(patient.getId());

        Doctor registeredDoctor
                = new DoctorService().findDoctorById(doctor.getId());

        return registeredPatient != null
                && registeredDoctor != null
                && registeredPatient.isActive()
                && registeredDoctor.isActive();
    }

    // Book Appointment
    public boolean bookAppointment(Appointment appointment) {

        if (appointment == null
                || appointment.getAppointmentId() == null
                || appointment.getAppointmentId().trim().isEmpty()) {
            return false;
        }

        Patient patient = appointment.getPatient();
        Doctor doctor = appointment.getDoctor();

        if (patient == null || doctor == null) {
            return false;
        }

        if (!areRegisteredAndActive(patient, doctor)) {
            return false;
        }

        if (appointment.getDateTime() == null
                || !appointment.getDateTime().isAfter(LocalDateTime.now())) {
            return false;
        }

        if (appointment.getStatus() != AppointmentStatus.BOOKED) {
            return false;
        }

        if (!isWithinDoctorWorkingHours(appointment)) {
            return false;
        }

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

        // Check duplicate appointment ID
        if (findAppointmentById(appointment.getAppointmentId()) != null) {
            return false;
        }

        int duration = schedule.getAppointmentDuration();

        if (duration <= 0) {
            return false;
        }

        LocalDateTime newEnd = newStart.plusMinutes(duration);

        // Check overlapping appointments
        for (Appointment existing : repository.findAll()) {

            if (existing == null
                    || existing.getPatient() == null
                    || existing.getDoctor() == null
                    || existing.getDateTime() == null
                    || existing.getStatus() == null) {
                continue;
            }

            boolean activeAppointment
                    = existing.getStatus() == AppointmentStatus.BOOKED
                    || existing.getStatus() == AppointmentStatus.CHECKED_IN
                    || existing.getStatus() == AppointmentStatus.IN_PROGRESS;

            if (!activeAppointment) {
                continue;
            }

            int oldDuration
                    = existing.getDoctor().getAppointmentDuration();

            if (oldDuration <= 0) {
                continue;
            }

            LocalDateTime oldStart = existing.getDateTime();
            LocalDateTime oldEnd = oldStart.plusMinutes(oldDuration);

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

        repository.add(appointment);

        activityLogService.logActivity(
                "Appointment Booked",
                appointment.getPatient().getName()
                + " booked with Dr. "
                + appointment.getDoctor().getName()
        );

        return true;
    }

    // Find Appointment
    public Appointment findAppointmentById(String id) {

        if (id == null || id.trim().isEmpty()) {
            return null;
        }

        for (Appointment appointment : repository.findAll()) {

            if (appointment != null
                    && id.equals(appointment.getAppointmentId())) {
                return appointment;
            }
        }

        return null;
    }

    // Get All Appointments
    public List<Appointment> getAllAppointments() {
        return repository.findAll();
    }

    // Cancel Appointment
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

        boolean saved = saveAppointmentStatus(appointment);

        if (saved) {
            activityLogService.logActivity(
                    "Appointment Cancelled",
                    appointment.getPatient().getName()
                    + " - Dr. "
                    + appointment.getDoctor().getName()
            );
        }

        return saved;
    }

    // Check In Appointment
    public boolean checkInAppointment(String id) {

        return transitionAppointment(
                id,
                AppointmentStatus.BOOKED,
                AppointmentStatus.CHECKED_IN,
                Appointment::checkIn
        );
    }

    // Save Updated Appointment
    private boolean saveAppointmentStatus(Appointment updatedAppointment) {

        if (updatedAppointment == null
                || updatedAppointment.getAppointmentId() == null) {
            return false;
        }

        List<Appointment> appointments = repository.findAll();

        for (int i = 0; i < appointments.size(); i++) {

            Appointment current = appointments.get(i);

            if (current != null
                    && updatedAppointment.getAppointmentId()
                            .equals(current.getAppointmentId())) {

                appointments.set(i, updatedAppointment);

                repository.saveAll(appointments);

                return true;
            }
        }

        return false;
    }

    // Update Appointment
    public boolean updateAppointment(Appointment updatedAppointment) {

        if (updatedAppointment == null
                || updatedAppointment.getAppointmentId() == null
                || updatedAppointment.getPatient() == null
                || updatedAppointment.getDoctor() == null
                || updatedAppointment.getDateTime() == null
                || updatedAppointment.getStatus() == null) {
            return false;
        }

        Patient patient = updatedAppointment.getPatient();
        Doctor doctor = updatedAppointment.getDoctor();

        if (!areRegisteredAndActive(patient, doctor)) {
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

        // Find existing appointment
        for (int i = 0; i < appointments.size(); i++) {

            Appointment current = appointments.get(i);

            if (current != null
                    && current.getAppointmentId() != null
                    && current.getAppointmentId().equals(
                            updatedAppointment.getAppointmentId())) {

                appointmentIndex = i;
                break;
            }
        }

        if (appointmentIndex == -1) {
            return false;
        }

        Appointment originalAppointment
                = appointments.get(appointmentIndex);

        // Prevent changing an appointment's status during editing
        if (updatedAppointment.getStatus()
                != originalAppointment.getStatus()) {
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

        int duration = schedule.getAppointmentDuration();

        if (duration <= 0) {
            return false;
        }

        LocalDateTime newEnd = newStart.plusMinutes(duration);

        // Check conflicts with other active appointments
        for (int i = 0; i < appointments.size(); i++) {

            if (i == appointmentIndex) {
                continue;
            }

            Appointment existing = appointments.get(i);

            if (existing == null
                    || existing.getPatient() == null
                    || existing.getDoctor() == null
                    || existing.getDateTime() == null
                    || existing.getStatus() == null) {
                continue;
            }

            boolean activeAppointment
                    = existing.getStatus() == AppointmentStatus.BOOKED
                    || existing.getStatus() == AppointmentStatus.CHECKED_IN
                    || existing.getStatus() == AppointmentStatus.IN_PROGRESS;

            if (!activeAppointment) {
                continue;
            }

            int oldDuration
                    = existing.getDoctor().getAppointmentDuration();

            if (oldDuration <= 0) {
                continue;
            }

            LocalDateTime oldStart = existing.getDateTime();
            LocalDateTime oldEnd = oldStart.plusMinutes(oldDuration);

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

        if (appointment == null
                || appointment.getStatus() != expectedStatus) {
            return false;
        }

        action.accept(appointment);

        if (appointment.getStatus() != newStatus) {
            return false;
        }

        return saveAppointmentStatus(appointment);
    }

    // Check Doctor Working Hours
    private boolean isWithinDoctorWorkingHours(Appointment appointment) {

        if (appointment == null
                || appointment.getDoctor() == null
                || appointment.getDateTime() == null) {
            return false;
        }

        Doctor doctor = appointment.getDoctor();

        LocalDateTime dateTime = appointment.getDateTime();

        String day = dateTime.getDayOfWeek().getDisplayName(
                java.time.format.TextStyle.FULL,
                java.util.Locale.ENGLISH
        );

        Model.DoctorSchedule schedule
                = scheduleService.findSchedule(doctor.getId(), day);

        if (schedule == null || !schedule.isWorking()) {
            return false;
        }

        try {

            java.time.LocalTime start
                    = java.time.LocalTime.parse(schedule.getStartTime());

            java.time.LocalTime end
                    = java.time.LocalTime.parse(schedule.getEndTime());

            int duration = schedule.getAppointmentDuration();

            if (duration <= 0 || !end.isAfter(start)) {
                return false;
            }

            java.time.LocalTime appointmentStart
                    = dateTime.toLocalTime();

            java.time.LocalTime appointmentEnd
                    = appointmentStart.plusMinutes(duration);

            return !appointmentStart.isBefore(start)
                    && !appointmentEnd.isAfter(end);

        } catch (Exception e) {
            return false;
        }
    }
}
