/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Patterns;

/**
 *
 * @author lenovo
 */

import Model.Patient;
import Service.PatientService;

public class PatientRegistrationWorkflow extends HospitalWorkflow {

    private Patient patient;
    private PatientService patientService;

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
                && !patient.getName().trim().isEmpty();
    }

    @Override
    protected boolean process() {

        return patientService.addPatient(patient);
    }
}