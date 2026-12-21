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

public class Prescription implements java.io.Serializable {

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
    private int dispensedQuantity = 0;
    private boolean remainingClosed = false;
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
        return dispensed || getRemainingQuantity() == 0;
    }

    public void markAsDispensed() {
        dispensedQuantity = prescribedQuantity;
        dispensed = true;
    }

    public int getPrescribedQuantity() {
        return prescribedQuantity;
    }

    public void setPrescribedQuantity(int quantity) {

        if (quantity <= 0 || quantity < getDispensedQuantity()) {
            throw new IllegalArgumentException(
                    "Invalid prescribed quantity."
            );
        }

        this.prescribedQuantity = quantity;
    }

    public int getDispensedQuantity() {
        // Compatibility with prescriptions saved before this update.
        if (dispensed && dispensedQuantity == 0) {
            return prescribedQuantity;
        }

        return dispensedQuantity;
    }

    public int getRemainingQuantity() {
        if (remainingClosed) {
            return 0;
        }

        return prescribedQuantity - getDispensedQuantity();
    }

    public boolean isRemainingClosed() {
        return remainingClosed;
    }

    public void recordDispensing(int quantity) {

        if (quantity <= 0) {
            throw new IllegalArgumentException(
                    "Dispensing quantity must be positive."
            );
        }

        if (remainingClosed || quantity > getRemainingQuantity()) {
            throw new IllegalArgumentException(
                    "Invalid dispensing quantity."
            );
        }

        dispensedQuantity += quantity;

        if (dispensedQuantity >= prescribedQuantity) {
            dispensed = true;
        }
    }

    public void rollbackDispensing(int quantity) {

        if (quantity <= 0 || quantity > dispensedQuantity) {
            throw new IllegalArgumentException(
                    "Invalid rollback quantity."
            );
        }

        dispensedQuantity -= quantity;
        dispensed = false;
    }

    public void closeRemainingQuantity() {

        if (getRemainingQuantity() <= 0) {
            throw new IllegalStateException(
                    "There is no remaining quantity to close."
            );
        }

        remainingClosed = true;
    }
}
