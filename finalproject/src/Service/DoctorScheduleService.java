/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Service;

import Model.DoctorSchedule;
import Repository.FileRepository;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author moham
 */
public class DoctorScheduleService {

    private FileRepository<DoctorSchedule> repository
            = new FileRepository<>("doctorSchedules.dat");

    // Get all schedules for a specific doctor
    public List<DoctorSchedule> getSchedulesForDoctor(String doctorId) {

        List<DoctorSchedule> result = new ArrayList<>();

        for (DoctorSchedule schedule : repository.findAll()) {

            if (schedule.getDoctorId().equals(doctorId)) {
                result.add(schedule);
            }
        }

        return result;
    }

    public List<DoctorSchedule> getAllSchedules() {
        return repository.findAll();
    }

    // Find a doctor's schedule for a specific day
    public DoctorSchedule findSchedule(String doctorId, String day) {

        for (DoctorSchedule schedule : repository.findAll()) {

            if (schedule.getDoctorId().equals(doctorId)
                    && schedule.getDay().equals(day)) {

                return schedule;
            }
        }

        return null;
    }

    // Add or update a schedule
    public boolean saveSchedule(DoctorSchedule newSchedule) {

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

                if (existing.getDoctorId().equals(
                        newSchedule.getDoctorId())
                        && existing.getDay().equals(
                                newSchedule.getDay())) {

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
    public boolean deleteSchedule(String doctorId, String day) {

        List<DoctorSchedule> schedules = repository.findAll();

        boolean removed = schedules.removeIf(schedule
                -> schedule.getDoctorId().equals(doctorId)
                && schedule.getDay().equals(day)
        );

        if (removed) {
            repository.saveAll(schedules);
        }

        return removed;
    }
}
