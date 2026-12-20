/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Model;

import java.io.Serializable;

/**
 *
 * @author moham
 */
public class DoctorSchedule implements Serializable {

    private static final long serialVersionUID = 1L;

    private String doctorId;
    private String day;
    private String startTime;
    private String endTime;
    private int appointmentDuration;
    private boolean working;

    public DoctorSchedule(String doctorId, String day,
            String startTime, String endTime,
            int appointmentDuration, boolean working) {

        this.doctorId = doctorId;
        this.day = day;
        this.startTime = startTime;
        this.endTime = endTime;
        this.appointmentDuration = appointmentDuration;
        this.working = working;
    }

    public String getDoctorId() {
        return doctorId;
    }

    public String getDay() {
        return day;
    }

    public String getStartTime() {
        return startTime;
    }

    public String getEndTime() {
        return endTime;
    }

    public int getAppointmentDuration() {
        return appointmentDuration;
    }

    public boolean isWorking() {
        return working;
    }

    public void setStartTime(String startTime) {
        this.startTime = startTime;
    }

    public void setEndTime(String endTime) {
        this.endTime = endTime;
    }

    public void setAppointmentDuration(int appointmentDuration) {
        this.appointmentDuration = appointmentDuration;
    }

    public void setWorking(boolean working) {
        this.working = working;
    }
}
