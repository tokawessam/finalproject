/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Patterns;

import Model.Patient;
import Service.PatientService;

public class PatientRegistrationWorkflow extends HospitalWorkflow {

    private Patient patient;
    private PatientService patientService;
    
// Constructor used when patientService is already available
    public PatientRegistrationWorkflow(
            Patient patient,
            PatientService patientService) {

        this.patient = patient;
        this.patientService = patientService;
    }
// Constructor for creating a default PatientService

    public PatientRegistrationWorkflow(Patient patient) {

        this.patient = patient;

        this.patientService = new PatientService();

    }

    @Override
    protected boolean validate() {

        return patient != null
                && patient.getId() != null
                && !patient.getId().trim().isEmpty()
                && patient.getName() != null
                && !patient.getName().trim().isEmpty()
                && patientService != null;
    }

    @Override
    protected boolean process() {

        return patientService.addPatient(patient);
    }
}