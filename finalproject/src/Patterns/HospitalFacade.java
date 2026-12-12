/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Patterns;

/**
 *
 * @author lenovo
 */


import Model.QueueEntry;
import Service.*;
import Patterns.QueueObserver;

public class HospitalFacade {

    private PatientService patientService;
    private DoctorService doctorService;
    private AppointmentService appointmentService;
    private QueueService queueService;
    private MedicalRecordService recordService;
    private PharmacyService pharmacyService;
    private InvoiceService invoiceService;
    private PaymentService paymentService;

    public HospitalFacade() {

        patientService = new PatientService();
        doctorService = new DoctorService();
        appointmentService = new AppointmentService();
        queueService = new QueueService();
        recordService = new MedicalRecordService();
        pharmacyService = new PharmacyService();
        invoiceService = new InvoiceService();
        paymentService = new PaymentService();
    }

    public QueueEntry callNextPatient() {
        return queueService.callNextPatient();
    }

    public boolean dispensePrescription(String prescriptionId) {
        return pharmacyService.dispensePrescription(prescriptionId);
    }

    public boolean makePayment(String paymentId,
                               String invoiceId,
                               double amount,
                               String method) {

        return paymentService.makePayment(
                paymentId,
                invoiceId,
                amount,
                method
        );
    }

    public PatientService getPatientService() {
        return patientService;
    }

    public DoctorService getDoctorService() {
        return doctorService;
    }

    public AppointmentService getAppointmentService() {
        return appointmentService;
    }

    public QueueService getQueueService() {
        return queueService;
    }

    public MedicalRecordService getRecordService() {
        return recordService;
    }

    public PharmacyService getPharmacyService() {
        return pharmacyService;
    }

    public InvoiceService getInvoiceService() {
        return invoiceService;
    }

    public PaymentService getPaymentService() {
        return paymentService;
    }
    public void addQueueObserver(QueueObserver observer) {
    queueService.addObserver(observer);
}

public void removeQueueObserver(QueueObserver observer) {
    queueService.removeObserver(observer);
}

public boolean checkInAppointment(String id) {
    return appointmentService.checkInAppointment(id);
}

public boolean startConsultation(String id) {
    return appointmentService.startConsultation(id);
}

public boolean completeAppointment(String id) {
    return appointmentService.completeAppointment(id);
}

public boolean markAppointmentNoShow(String id) {
    return appointmentService.markAppointmentNoShow(id);
}
}