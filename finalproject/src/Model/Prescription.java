/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Model;

/**
 *
 * @author lenovo
 */

import java.time.LocalDate;

public class Prescription implements java.io.Serializable{

    private String prescriptionId;
    private Patient patient;
    private Doctor doctor;
    private Medication medication;
    private String dosage;
    private String frequency;
    private String duration;
    private String instructions;
    private LocalDate prescriptionDate;
    private boolean dispensed = false;
    private int prescribedQuantity; 
    private static final long serialVersionUID = 1L;
    
    public Prescription(String prescriptionId, Patient patient,
                        Doctor doctor, Medication medication,
                        String dosage, String frequency,
                        String duration, String instructions) {

        this.prescriptionId = prescriptionId;
        this.patient = patient;
        this.doctor = doctor;
        this.medication = medication;
        this.dosage = dosage;
        this.frequency = frequency;
        this.duration = duration;
        this.instructions = instructions;
        this.prescriptionDate = LocalDate.now();
        this.prescribedQuantity = 1;
    }

    public String getPrescriptionId() {
        return prescriptionId;
    }

    public Patient getPatient() {
        return patient;
    }

    public Doctor getDoctor() {
        return doctor;
    }

    public Medication getMedication() {
        return medication;
    }

    public String getDosage() {
        return dosage;
    }

    public String getFrequency() {
        return frequency;
    }

    public String getDuration() {
        return duration;
    }

    public String getInstructions() {
        return instructions;
    }

    public LocalDate getPrescriptionDate() {
        return prescriptionDate;
    }
    public boolean isDispensed() {
    return dispensed;
}

public void markAsDispensed() {
    dispensed = true;
}
public int getPrescribedQuantity() {
    return prescribedQuantity;
}

public void setPrescribedQuantity(int quantity) {

    if (quantity <= 0) {
        throw new IllegalArgumentException(
                "Prescribed quantity must be positive."
        );
    }

    this.prescribedQuantity = quantity;
}
}