package Patterns;

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author lenovo
 */

import Model.*;

public class PrescriptionBuilder {

    private String prescriptionId;
    private Patient patient;
    private Doctor doctor;
    private Medication medication;

    private String dosage;
    private String frequency;
    private String duration;
    private String instructions;

    private int prescribedQuantity = 1;

    public PrescriptionBuilder setPrescriptionId(String id) {
        this.prescriptionId = id;
        return this;
    }

    public PrescriptionBuilder setPatient(Patient patient) {
        this.patient = patient;
        return this;
    }

    public PrescriptionBuilder setDoctor(Doctor doctor) {
        this.doctor = doctor;
        return this;
    }

    public PrescriptionBuilder setMedication(Medication medication) {
        this.medication = medication;
        return this;
    }

    public PrescriptionBuilder setDosage(String dosage) {
        this.dosage = dosage;
        return this;
    }

    public PrescriptionBuilder setFrequency(String frequency) {
        this.frequency = frequency;
        return this;
    }

    public PrescriptionBuilder setDuration(String duration) {
        this.duration = duration;
        return this;
    }

    public PrescriptionBuilder setInstructions(String instructions) {
        this.instructions = instructions;
        return this;
    }

    public PrescriptionBuilder setPrescribedQuantity(int quantity) {
        this.prescribedQuantity = quantity;
        return this;
    }

   
public Prescription build() {

    if (prescriptionId == null || prescriptionId.trim().isEmpty()
            || patient == null
            || doctor == null
            || medication == null
            || dosage == null || dosage.trim().isEmpty()
            || frequency == null || frequency.trim().isEmpty()
            || duration == null || duration.trim().isEmpty()
            || prescribedQuantity <= 0) {

        throw new IllegalStateException(
                "Invalid prescription information"
        );
    }

    Prescription prescription = new Prescription(
            prescriptionId,
            patient,
            doctor,
            medication,
            dosage,
            frequency,
            duration,
            instructions
    );

    prescription.setPrescribedQuantity(prescribedQuantity);

    return prescription;
}

}