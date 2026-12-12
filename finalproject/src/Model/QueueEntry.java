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

public class QueueEntry implements java.io.Serializable{

    private String token;
    private Patient patient;
    private Doctor doctor;
    private Priority priority;
    private LocalDateTime checkInTime;
    private boolean called;
    private static final long serialVersionUID = 1L;

    public QueueEntry(String token, Patient patient,
                      Doctor doctor, Priority priority) {

        this.token = token;
        this.patient = patient;
        this.doctor = doctor;
        this.priority = priority;
        this.checkInTime = LocalDateTime.now();
        this.called = false;
    }

    public String getToken() {
        return token;
    }

    public Patient getPatient() {
        return patient;
    }

    public Doctor getDoctor() {
        return doctor;
    }

    public Priority getPriority() {
        return priority;
    }

    public LocalDateTime getCheckInTime() {
        return checkInTime;
    }

    public boolean isCalled() {
        return called;
    }

    public void setPriority(Priority priority) {
        this.priority = priority;
    }

    public void callPatient() {
        called = true;
    }
   
}
