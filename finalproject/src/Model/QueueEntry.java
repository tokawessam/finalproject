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
import java.io.Serializable;

public class QueueEntry implements Serializable {

    private static final long serialVersionUID = 1L;

    private String token;
    private Patient patient;
    private Doctor doctor;
    private Priority priority;
    private LocalDateTime checkInTime;

    private boolean called;
    private QueueStatus status;

    public QueueEntry(String token, Patient patient, Doctor doctor, Priority priority) {
        this.token = token;
        this.patient = patient;
        this.doctor = doctor;
        this.priority = priority;
        this.checkInTime = LocalDateTime.now();

        this.called = false;
        this.status = QueueStatus.WAITING;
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
        return getStatus() != QueueStatus.WAITING;
    }

    public QueueStatus getStatus() {
        // Compatibility with older records in queue.dat
        if (status == null) {
            return called ? QueueStatus.CALLED : QueueStatus.WAITING;
        }

        return status;
    }

    public void setPriority(Priority priority) {
        this.priority = priority;
    }

    public void setStatus(QueueStatus status) {
        if (status == null) {
            return;
        }

        this.status = status;
        this.called = status != QueueStatus.WAITING;
    }

    public void callPatient() {
        setStatus(QueueStatus.CALLED);
    }

    public void startService() {
        if (getStatus() == QueueStatus.CALLED) {
            setStatus(QueueStatus.IN_SERVICE);
        }
    }

    public void markNoShow() {
        if (getStatus() == QueueStatus.CALLED) {
            setStatus(QueueStatus.NO_SHOW);
        }
    }

    public void complete() {
        if (getStatus() == QueueStatus.IN_SERVICE) {
            setStatus(QueueStatus.COMPLETED);
        }
    }
}
