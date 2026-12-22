/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package Service;

import Model.DoctorSchedule;
import Repository.Repository;
import Repository.FileRepository;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class DoctorScheduleService {

    private final Repository<DoctorSchedule> repository;

    // Default Constructor
    public DoctorScheduleService() {
        this(new FileRepository<>("doctorSchedules.dat"));
    }

    // Constructor Injection
    public DoctorScheduleService(
            Repository<DoctorSchedule> repository) {

        if (repository == null) {
            throw new IllegalArgumentException(
                    "Repository cannot be null."
            );
        }

        this.repository = repository;
    }

    // Get all schedules for a specific doctor
    public List<DoctorSchedule> getSchedulesForDoctor(
            String doctorId) {

        List<DoctorSchedule> result = new ArrayList<>();

        if (doctorId == null || doctorId.trim().isEmpty()) {
            return result;
        }

        for (DoctorSchedule schedule : repository.findAll()) {

            if (schedule != null
                    && doctorId.equals(schedule.getDoctorId())) {
                result.add(schedule);
            }
        }

        return result;
    }

    public List<DoctorSchedule> getAllSchedules() {
        return repository.findAll();
    }

    // Find a doctor's schedule for a specific day
    public DoctorSchedule findSchedule(
            String doctorId, String day) {

        if (doctorId == null || day == null) {
            return null;
        }

        for (DoctorSchedule schedule : repository.findAll()) {

            if (schedule != null
                    && doctorId.equals(schedule.getDoctorId())
                    && day.equals(schedule.getDay())) {

                return schedule;
            }
        }

        return null;
    }

    // Add or update a schedule
    public boolean saveSchedule(DoctorSchedule newSchedule) {

        if (newSchedule == null
                || newSchedule.getDoctorId() == null
                || newSchedule.getDay() == null
                || newSchedule.getStartTime() == null
                || newSchedule.getEndTime() == null) {
            return false;
        }

        try {

            LocalTime start = LocalTime.parse(
                    newSchedule.getStartTime()
            );

            LocalTime end = LocalTime.parse(
                    newSchedule.getEndTime()
            );

            if (!end.isAfter(start)
                    || newSchedule.getAppointmentDuration() <= 0) {
                return false;
            }

            List<DoctorSchedule> schedules = repository.findAll();

            for (int i = 0; i < schedules.size(); i++) {

                DoctorSchedule existing = schedules.get(i);

                if (existing != null
                        && newSchedule.getDoctorId().equals(
                                existing.getDoctorId())
                        && newSchedule.getDay().equals(
                                existing.getDay())) {

                    schedules.set(i, newSchedule);
                    repository.saveAll(schedules);

                    return true;
                }
            }

            schedules.add(newSchedule);
            repository.saveAll(schedules);

            return true;

        } catch (Exception e) {
            return false;
        }
    }

    // Delete a schedule
    public boolean deleteSchedule(
            String doctorId, String day) {

        if (doctorId == null || day == null) {
            return false;
        }

        List<DoctorSchedule> schedules = repository.findAll();

        boolean removed = schedules.removeIf(schedule ->
                schedule != null
                && doctorId.equals(schedule.getDoctorId())
                && day.equals(schedule.getDay())
        );

        if (removed) {
            repository.saveAll(schedules);
        }

        return removed;
    }
}
