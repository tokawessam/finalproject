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

public class MedicalRecord implements java.io.Serializable {

    private String recordId;
    private String appointmentId;
    private Patient patient;
    private Doctor doctor;
    private String symptoms;
    private String vitalSigns;
    private String diagnosis;
    private String notes;
    private LocalDateTime recordDate;
    private static final long serialVersionUID = 1L;

    public MedicalRecord(String recordId, Patient patient,
            Doctor doctor, String symptoms,
            String vitalSigns, String diagnosis,
            String notes) {

        this.recordId = recordId;
        this.patient = patient;
        this.doctor = doctor;
        this.symptoms = symptoms;
        this.vitalSigns = vitalSigns;
        this.diagnosis = diagnosis;
        this.notes = notes;
        this.recordDate = LocalDateTime.now();
    }

    public MedicalRecord(
            String recordId,
            String appointmentId,
            Patient patient,
            Doctor doctor,
            String symptoms,
            String vitalSigns,
            String diagnosis,
            String notes) {

        this(
                recordId,
                patient,
                doctor,
                symptoms,
                vitalSigns,
                diagnosis,
                notes
        );

        this.appointmentId = appointmentId;
    }

    public String getRecordId() {
        return recordId;
    }

    public String getAppointmentId() {
        return appointmentId;
    }

    public Patient getPatient() {
        return patient;
    }

    public Doctor getDoctor() {
        return doctor;
    }

    public String getSymptoms() {
        return symptoms;
    }

    public String getVitalSigns() {
        return vitalSigns;
    }

    public String getDiagnosis() {
        return diagnosis;
    }

    public String getNotes() {
        return notes;
    }

    public LocalDateTime getRecordDate() {
        return recordDate;
    }

    public void setSymptoms(String symptoms) {
        this.symptoms = symptoms;
    }

    public void setVitalSigns(String vitalSigns) {
        this.vitalSigns = vitalSigns;
    }

    public void setDiagnosis(String diagnosis) {
        this.diagnosis = diagnosis;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }
}
