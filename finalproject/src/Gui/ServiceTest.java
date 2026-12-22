/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Gui;

/**
 *
 * @author lenovo
 */

import Model.*;
import Service.*;
import Patterns.*;


import java.time.LocalDate;
import java.time.LocalDateTime;

public class ServiceTest {

    public static void main(String[] args) {

        PatientService patientService = new PatientService();
        DoctorService doctorService = new DoctorService();
        DepartmentService departmentService = new DepartmentService();
        AppointmentService appointmentService = new AppointmentService();

        QueueService queueService = new QueueService();
        MedicalRecordService recordService = new MedicalRecordService();
        PrescriptionService prescriptionService = new PrescriptionService();
PharmacyService pharmacyService = new PharmacyService();

InvoiceService invoiceService = new InvoiceService();
PaymentService paymentService = new PaymentService();

        System.out.println("===== SERVICE TESTING =====");

        // Unique ID for every test run
        String testId = String.valueOf(System.currentTimeMillis());

        // =====================================
        // 1. PATIENT TESTING
        // =====================================

        System.out.println("\n===== PATIENT TESTING =====");

        Patient patient = new Patient(
                "TEST_P_" + testId,
                "Test Patient",
                "01000000000",
                "Alexandria",
                LocalDate.of(2000, 5, 10),
                "01000000001"
        );

        System.out.println(
                "Add Patient: "
                + patientService.addPatient(patient)
        );

        System.out.println(
                "Add Duplicate Patient: "
                + patientService.addPatient(patient)
        );

        System.out.println(
                "Find Patient: "
                + (patientService.findPatientById(patient.getId()) != null)
        );

        // =====================================
        // 2. DOCTOR TESTING
        // =====================================

        System.out.println("\n===== DOCTOR TESTING =====");

        Doctor doctor = new Doctor(
                "TEST_D_" + testId,
                "Test Doctor",
                "01100000000",
                "Alexandria",
                "Cardiology",
                300
        );
        // Create another patient
Patient patient2 = new Patient(
        "TEST_P2_" + testId,
        "Second Test Patient",
        "01022222222",
        "Alexandria",
        LocalDate.of(1999, 5, 10),
        "01022222223"
);

// Create another doctor
Doctor doctor2 = new Doctor(
        "TEST_D2_" + testId,
        "Second Test Doctor",
        "01122222222",
        "Alexandria",
        "Neurology",
        400
);

// Doctor for non-working day test
Doctor doctor3 = new Doctor(
        "TEST_D3_" + testId,
        "Non Working Doctor",
        "01133333333",
        "Alexandria",
        "Dermatology",
        250
);


        System.out.println(
                "Add Doctor: "
                + doctorService.addDoctor(doctor)
        );

        System.out.println(
                "Find Doctor: "
                + (doctorService.findDoctorById(doctor.getId()) != null)
        );
        // Add second patient
System.out.println(
        "Add Second Patient: "
        + patientService.addPatient(patient2)
);

// Add second doctor
System.out.println(
        "Add Second Doctor: "
        + doctorService.addDoctor(doctor2)
);

// Add third doctor
System.out.println(
        "Add Third Doctor: "
        + doctorService.addDoctor(doctor3)
);

// =====================================
// APPOINTMENT SERVICE TESTING
// =====================================

System.out.println("\n===== APPOINTMENT SERVICE TESTING =====");

DoctorScheduleService scheduleService =
        new DoctorScheduleService();


// Choose a future date
LocalDate testDate = LocalDate.now().plusDays(7);

String testDay = testDate.getDayOfWeek().getDisplayName(
        java.time.format.TextStyle.FULL,
        java.util.Locale.ENGLISH
);

// Save working schedules for all days
for (java.time.DayOfWeek dayOfWeek :
        java.time.DayOfWeek.values()) {

    String dayName = dayOfWeek.getDisplayName(
            java.time.format.TextStyle.FULL,
            java.util.Locale.ENGLISH
    );

    scheduleService.saveSchedule(
            new DoctorSchedule(
                    doctor.getId(),
                    dayName,
                    "09:00",
                    "17:00",
                    30,
                    true
            )
    );

    scheduleService.saveSchedule(
            new DoctorSchedule(
                    doctor2.getId(),
                    dayName,
                    "09:00",
                    "17:00",
                    30,
                    true
            )
    );

    scheduleService.saveSchedule(
            new DoctorSchedule(
                    doctor3.getId(),
                    dayName,
                    "09:00",
                    "17:00",
                    30,
                    true
            )
    );
}

// Make doctor3 unavailable on the selected day
scheduleService.saveSchedule(
        new DoctorSchedule(
                doctor3.getId(),
                testDay,
                "09:00",
                "17:00",
                30,
                false
        )
);

// Helper dates
LocalDateTime time10 =
        LocalDateTime.of(testDate, java.time.LocalTime.of(10, 0));

LocalDateTime time11 =
        LocalDateTime.of(testDate, java.time.LocalTime.of(11, 0));


// =====================================
// TEST 1: INACTIVE PATIENT
// =====================================

Patient inactivePatient = new Patient(
        "INACTIVE_P_" + testId,
        "Inactive Patient",
        "01033333333",
        "Alexandria",
        LocalDate.of(2000, 1, 1),
        "01033333334"
);

inactivePatient.deactivate();

Appointment inactivePatientAppointment = new Appointment(
        "TEST_INACTIVE_P_" + testId,
        inactivePatient,
        doctor,
        time10
);

System.out.println(
        "Inactive Patient Rejected: "
        + !appointmentService.bookAppointment(
                inactivePatientAppointment)
);


// =====================================
// TEST 2: INACTIVE DOCTOR
// =====================================

Doctor inactiveDoctor = new Doctor(
        "INACTIVE_D_" + testId,
        "Inactive Doctor",
        "01144444444",
        "Alexandria",
        "Surgery",
        500
);

inactiveDoctor.deactivate();

for (java.time.DayOfWeek dayOfWeek :
        java.time.DayOfWeek.values()) {

    String dayName = dayOfWeek.getDisplayName(
            java.time.format.TextStyle.FULL,
            java.util.Locale.ENGLISH
    );

    scheduleService.saveSchedule(
            new DoctorSchedule(
                    inactiveDoctor.getId(),
                    dayName,
                    "09:00",
                    "17:00",
                    30,
                    true
            )
    );
}

Appointment inactiveDoctorAppointment = new Appointment(
        "TEST_INACTIVE_D_" + testId,
        patient2,
        inactiveDoctor,
        time10
);

System.out.println(
        "Inactive Doctor Rejected: "
        + !appointmentService.bookAppointment(
                inactiveDoctorAppointment)
);


// =====================================
// TEST 3: PAST APPOINTMENT
// =====================================

Appointment pastAppointment = new Appointment(
        "TEST_PAST_" + testId,
        patient2,
        doctor2,
        LocalDateTime.now().minusDays(1)
);

System.out.println(
        "Past Appointment Rejected: "
        + !appointmentService.bookAppointment(pastAppointment)
);


// =====================================
// TEST 4: DOCTOR NOT WORKING
// =====================================

Appointment nonWorkingAppointment = new Appointment(
        "TEST_NOT_WORKING_" + testId,
        patient2,
        doctor3,
        time10
);

System.out.println(
        "Non Working Doctor Rejected: "
        + !appointmentService.bookAppointment(
                nonWorkingAppointment)
);


// =====================================
// TEST 5: OUTSIDE WORKING HOURS
// =====================================

Appointment outsideHoursAppointment = new Appointment(
        "TEST_OUTSIDE_HOURS_" + testId,
        patient2,
        doctor2,
        LocalDateTime.of(
                testDate,
                java.time.LocalTime.of(8, 0)
        )
);

System.out.println(
        "Outside Working Hours Rejected: "
        + !appointmentService.bookAppointment(
                outsideHoursAppointment)
);


// =====================================
// TEST 6: SAME DOCTOR OVERLAPPING
// =====================================

// First appointment
Appointment firstDoctorAppointment = new Appointment(
        "TEST_DOCTOR_FIRST_" + testId,
        patient,
        doctor,
        time10
);

boolean firstDoctorBooking =
        appointmentService.bookAppointment(
                firstDoctorAppointment);

// Second appointment overlaps with the first
Appointment overlappingDoctorAppointment = new Appointment(
        "TEST_DOCTOR_OVERLAP_" + testId,
        patient2,
        doctor,
        time10.plusMinutes(15)
);

boolean overlappingDoctorBooking =
        appointmentService.bookAppointment(
                overlappingDoctorAppointment);

System.out.println(
        "First Doctor Appointment Booked: "
        + firstDoctorBooking
);

System.out.println(
        "Same Doctor Overlap Rejected: "
        + !overlappingDoctorBooking
);


// =====================================
// TEST 7: SAME PATIENT OVERLAPPING
// =====================================

// First appointment with patient
Appointment firstPatientAppointment = new Appointment(
        "TEST_PATIENT_FIRST_" + testId,
        patient,
        doctor2,
        time11
);

boolean firstPatientBooking =
        appointmentService.bookAppointment(
                firstPatientAppointment);

// Same patient with another doctor at overlapping time
Appointment overlappingPatientAppointment = new Appointment(
        "TEST_PATIENT_OVERLAP_" + testId,
        patient,
        doctor3,
        time11.plusMinutes(15)
);

boolean overlappingPatientBooking =
        appointmentService.bookAppointment(
                overlappingPatientAppointment);

System.out.println(
        "First Patient Appointment Booked: "
        + firstPatientBooking
);

System.out.println(
        "Same Patient Overlap Rejected: "
        + !overlappingPatientBooking
);


// =====================================
// TEST 8: DIFFERENT DOCTOR AND PATIENT
// =====================================

Appointment differentDoctorPatientAppointment =
        new Appointment(
                "TEST_DIFFERENT_" + testId,
                patient2,
                doctor2,
                LocalDateTime.of(
                        testDate,
                        java.time.LocalTime.of(13, 0)
                )
        );

System.out.println(
        "Different Doctor and Patient Allowed: "
        + appointmentService.bookAppointment(
                differentDoctorPatientAppointment)
);


// =====================================
// TEST 9: CANCEL BOOKED APPOINTMENT
// =====================================

Appointment cancelAppointmentTest = new Appointment(
        "TEST_CANCEL_" + testId,
        patient2,
        doctor,
        LocalDateTime.of(
                testDate,
                java.time.LocalTime.of(14, 0)
        )
);

boolean cancelBooking =
        appointmentService.bookAppointment(
                cancelAppointmentTest);

boolean cancelResult =
        appointmentService.cancelAppointment(
                cancelAppointmentTest.getAppointmentId());

System.out.println(
        "Cancel Booked Appointment: "
        + (cancelBooking
        && cancelResult
        && appointmentService.findAppointmentById(
                cancelAppointmentTest.getAppointmentId()
        ).getStatus() == AppointmentStatus.CANCELLED)
);


// =====================================
// TEST 10: CHECK IN BOOKED APPOINTMENT
// =====================================

Appointment checkInTest = new Appointment(
        "TEST_CHECKIN_" + testId,
        patient2,
        doctor,
        LocalDateTime.of(
                testDate,
                java.time.LocalTime.of(14, 30)
        )
);

boolean checkInBooking =
        appointmentService.bookAppointment(checkInTest);

boolean checkInResult =
        appointmentService.checkInAppointment(
                checkInTest.getAppointmentId());

System.out.println(
        "Check In Appointment: "
        + (checkInBooking
        && checkInResult
        && appointmentService.findAppointmentById(
                checkInTest.getAppointmentId()
        ).getStatus() == AppointmentStatus.CHECKED_IN)
);


// =====================================
// TEST 11: START CONSULTATION
// =====================================

boolean startResult =
        appointmentService.startConsultation(
                checkInTest.getAppointmentId());

System.out.println(
        "Start Consultation: "
        + (startResult
        && appointmentService.findAppointmentById(
                checkInTest.getAppointmentId()
        ).getStatus() == AppointmentStatus.IN_PROGRESS)
);


// =====================================
// TEST 12: COMPLETE APPOINTMENT
// =====================================

boolean completeResult =
        appointmentService.completeAppointment(
                checkInTest.getAppointmentId());

System.out.println(
        "Complete Appointment: "
        + (completeResult
        && appointmentService.findAppointmentById(
                checkInTest.getAppointmentId()
        ).getStatus() == AppointmentStatus.COMPLETED)
);


System.out.println(
        "\n===== APPOINTMENT SERVICE TESTING COMPLETED ====="
);


        // =====================================
        // 3. DEPARTMENT TESTING
        // =====================================

        System.out.println("\n===== DEPARTMENT TESTING =====");

        Department department = new Department(
                "TEST_DEP_" + testId,
                "Cardiology",
                "Heart Department"
        );

        System.out.println(
                "Add Department: "
                + departmentService.addDepartment(department)
        );

        // =====================================
        // 4. APPOINTMENT TESTING
        // =====================================

        System.out.println("\n===== APPOINTMENT TESTING =====");

        Appointment appointment = new Appointment(
                "TEST_A_" + testId,
                patient,
                doctor,
LocalDateTime.of(
        testDate,
        java.time.LocalTime.of(15, 0)
)        );

        System.out.println(
                "Book Appointment: "
                + appointmentService.bookAppointment(appointment)
        );

        System.out.println(
                "Find Appointment: "
                + (appointmentService.findAppointmentById(
                        appointment.getAppointmentId()) != null)
        );

        System.out.println(
                "Cancel Appointment: "
                + appointmentService.cancelAppointment(
                        appointment.getAppointmentId())
        );

        // =====================================
        // 5. QUEUE TESTING
        // =====================================

        System.out.println("\n===== QUEUE TESTING =====");

        QueueEntry normalEntry = new QueueEntry(
                "TEST_Q_NORMAL_" + testId,
                patient,
                doctor,
                Priority.NORMAL
        );

        QueueEntry urgentEntry = new QueueEntry(
                "TEST_Q_URGENT_" + testId,
                patient,
                doctor,
                Priority.URGENT
        );

        QueueEntry highEntry = new QueueEntry(
                "TEST_Q_HIGH_" + testId,
                patient,
                doctor,
                Priority.HIGH
        );

        System.out.println(
                "Add Normal Patient: "
                + queueService.addToQueue(normalEntry)
        );

        System.out.println(
                "Add Urgent Patient: "
                + queueService.addToQueue(urgentEntry)
        );

        System.out.println(
                "Add High Priority Patient: "
                + queueService.addToQueue(highEntry)
        );

        System.out.println(
                "Add Duplicate Queue Token: "
                + queueService.addToQueue(urgentEntry)
        );

        System.out.println(
                "Total Queue Entries: "
                + queueService.getAllEntries().size()
        );

        System.out.println(
                "Waiting Patients: "
                + queueService.getWaitingPatients().size()
        );

        QueueEntry nextPatient = queueService.callNextPatient();

        System.out.println(
                "Next Patient Priority: "
                + (nextPatient != null
                        ? nextPatient.getPriority()
                        : "No Patient")
        );

        System.out.println(
                "Patient Called Successfully: "
                + (nextPatient != null && nextPatient.isCalled())
        );

        System.out.println(
                "Waiting Patients After Calling: "
                + queueService.getWaitingPatients().size()
        );

        System.out.println(
                "Remove Normal Patient: "
                + queueService.removeFromQueue(
                        normalEntry.getToken())
        );

        // =====================================
        // 6. MEDICAL RECORD TESTING
        // =====================================

        System.out.println("\n===== MEDICAL RECORD TESTING =====");

        MedicalRecord record = new MedicalRecord(
                "TEST_MR_" + testId,
                patient,
                doctor,
                "Headache and dizziness",
                "Blood pressure: Normal",
                "Migraine",
                "Follow up after one week"
        );

        System.out.println(
                "Add Medical Record: "
                + recordService.addRecord(record)
        );

        System.out.println(
                "Add Duplicate Medical Record: "
                + recordService.addRecord(record)
        );

        System.out.println(
                "Find Medical Record: "
                + (recordService.findRecordById(
                        record.getRecordId()) != null)
        );

        System.out.println(
                "Patient Medical Records: "
                + recordService.getPatientRecords(
                        patient.getId()).size()
        );

        System.out.println(
                "All Medical Records: "
                + recordService.getAllRecords().size()
        );

        record.setDiagnosis("Updated Diagnosis");

        System.out.println(
                "Update Medical Record: "
                + recordService.updateRecord(record)
        );

        MedicalRecord updatedRecord =
                recordService.findRecordById(record.getRecordId());

        System.out.println(
                "Updated Diagnosis: "
                + (updatedRecord != null
                        ? updatedRecord.getDiagnosis()
                        : "Not Found")
        );
        // =====================================
// 7. PHARMACY TESTING
// =====================================

System.out.println("\n===== PHARMACY TESTING =====");

// Create Medication
Medication medication = new Medication(
        "TEST_MED_" + testId,
        "Paracetamol",
        "Pain relief medication",
        50,
        10,
        3
);

System.out.println(
        "Add Medication: "
        + pharmacyService.addMedication(medication)
);

System.out.println(
        "Find Medication: "
        + (pharmacyService.findMedicationById(
                medication.getMedicationId()) != null)
);

// Add Stock
System.out.println(
        "Add Stock: "
        + pharmacyService.addStock(
                medication.getMedicationId(), 5)
);

System.out.println(
        "Quantity After Adding Stock: "
        + pharmacyService.findMedicationById(
                medication.getMedicationId()).getQuantity()
);

// Create Prescription
Prescription prescription = new Prescription(
        "TEST_PRE_" + testId,
        patient,
        doctor,
        medication,
        "500 mg",
        "Twice daily",
        "5 days",
        "After meals"
);

prescription.setPrescribedQuantity(3);

System.out.println(
        "Add Prescription: "
        + prescriptionService.addPrescription(prescription)
);

// Dispense Prescription
System.out.println(
        "Dispense Prescription: "
        + pharmacyService.dispensePrescription(
                prescription.getPrescriptionId())
);

// Check Updated Medication Quantity
Medication updatedMedication =
        pharmacyService.findMedicationById(
                medication.getMedicationId());

System.out.println(
        "Quantity After Dispensing: "
        + updatedMedication.getQuantity()
);

// Check Prescription Status
Prescription updatedPrescription =
        prescriptionService.findPrescriptionById(
                prescription.getPrescriptionId());

System.out.println(
        "Prescription Dispensed: "
        + updatedPrescription.isDispensed()
);

// Try Dispensing Again
System.out.println(
        "Dispense Same Prescription Again: "
        + pharmacyService.dispensePrescription(
                prescription.getPrescriptionId())
);

// Test Insufficient Stock
Prescription insufficientPrescription = new Prescription(
        "TEST_PRE_LOW_" + testId,
        patient,
        doctor,
        medication,
        "500 mg",
        "Daily",
        "10 days",
        "After meals"
);

insufficientPrescription.setPrescribedQuantity(100);

System.out.println(
        "Add Second Prescription: "
        + prescriptionService.addPrescription(insufficientPrescription)
);

System.out.println(
        "Dispense With Insufficient Stock: "
        + pharmacyService.dispensePrescription(
                insufficientPrescription.getPrescriptionId())
);

// Test Low Stock
Medication lowStockMedication = new Medication(
        "TEST_MED_LOW_" + testId,
        "Low Stock Medicine",
        "Testing low stock",
        20,
        2,
        5
);

System.out.println(
        "Add Low Stock Medication: "
        + pharmacyService.addMedication(lowStockMedication)
);

System.out.println(
        "Low Stock Medicines Found: "
        + pharmacyService.getLowStockMedications().size()
);


// =====================================
// 8. INVOICE TESTING
// =====================================

System.out.println("\n===== INVOICE TESTING =====");

// Create Invoice
Invoice invoice = new Invoice(
        "TEST_INV_" + testId,
        patient,
        1000,
        100
);

System.out.println(
        "Add Invoice: "
        + invoiceService.addInvoice(invoice)
);

System.out.println(
        "Add Duplicate Invoice: "
        + invoiceService.addInvoice(invoice)
);

// Find Invoice
System.out.println(
        "Find Invoice: "
        + (invoiceService.findInvoiceById(
                invoice.getInvoiceId()) != null)
);

// Check Invoice Total
System.out.println(
        "Invoice Total: "
        + invoice.getTotal()
);

// Check Remaining Balance
System.out.println(
        "Remaining Balance: "
        + invoice.getRemainingBalance()
);

// Patient Invoices
System.out.println(
        "Patient Invoices: "
        + invoiceService.getPatientInvoices(
                patient.getId()).size()
);

// Unpaid Invoices
System.out.println(
        "Unpaid Invoices: "
        + invoiceService.getUnpaidInvoices().size()
);


// =====================================
// 9. PAYMENT TESTING
// =====================================

System.out.println("\n===== PAYMENT TESTING =====");

// Partial Payment
System.out.println(
        "Make Partial Payment: "
        + paymentService.makePayment(
                "TEST_PAY_1_" + testId,
                invoice.getInvoiceId(),
                300,
                "Cash")
);

// Check Partial Payment
Invoice partiallyPaidInvoice =
        invoiceService.findInvoiceById(invoice.getInvoiceId());

System.out.println(
        "Paid Amount After Partial Payment: "
        + partiallyPaidInvoice.getPaidAmount()
);

System.out.println(
        "Remaining Balance After Partial Payment: "
        + partiallyPaidInvoice.getRemainingBalance()
);

System.out.println(
        "Invoice Status After Partial Payment: "
        + partiallyPaidInvoice.getStatus()
);

// Try Overpayment
System.out.println(
        "Reject Overpayment: "
        + paymentService.makePayment(
                "TEST_PAY_OVER_" + testId,
                invoice.getInvoiceId(),
                700,
                "Cash")
);

// Full Payment
System.out.println(
        "Make Final Payment: "
        + paymentService.makePayment(
                "TEST_PAY_2_" + testId,
                invoice.getInvoiceId(),
                600,
                "Credit Card")
);

// Check Final Invoice Status
Invoice fullyPaidInvoice =
        invoiceService.findInvoiceById(invoice.getInvoiceId());

System.out.println(
        "Final Paid Amount: "
        + fullyPaidInvoice.getPaidAmount()
);

System.out.println(
        "Final Remaining Balance: "
        + fullyPaidInvoice.getRemainingBalance()
);

System.out.println(
        "Final Invoice Status: "
        + fullyPaidInvoice.getStatus()
);

// Find Payment
System.out.println(
        "Find Payment: "
        + (paymentService.findPaymentById(
                "TEST_PAY_1_" + testId) != null)
);

// Invoice Payments
System.out.println(
        "Payments For Invoice: "
        + paymentService.getInvoicePayments(
                invoice.getInvoiceId()).size()
);

// All Payments
System.out.println(
        "All Payments: "
        + paymentService.getAllPayments().size()
);
// =================================
// STATE PATTERN TESTING
// =================================

System.out.println("\n===== STATE PATTERN TESTING =====");

Appointment stateTest = new Appointment(
        "STATE_TEST",
        patient,
        doctor,
        LocalDateTime.now().plusDays(1)
);

// Initial State
System.out.println("Initial State: " + stateTest.getStatus());

// BOOKED -> CHECKED_IN
stateTest.checkIn();
System.out.println("After Check-In: " + stateTest.getStatus());

// CHECKED_IN -> IN_PROGRESS
stateTest.startConsultation();
System.out.println("After Starting Consultation: "
        + stateTest.getStatus());

// IN_PROGRESS -> COMPLETED
stateTest.complete();
System.out.println("After Completing: " + stateTest.getStatus());

// Try Invalid Transition
stateTest.checkIn();
System.out.println("After Invalid Check-In: " + stateTest.getStatus());

System.out.println("\n===== STATE PATTERN TEST COMPLETED =====");                                            
   


// Test Cancellation
System.out.println("\n===== CANCELLATION TESTING =====");
Appointment cancelTest = new Appointment(
        "CANCEL_TEST",
        patient,
        doctor,
        LocalDateTime.now().plusDays(1)
);

cancelTest.cancel();

System.out.println("Cancellation Test: " + cancelTest.getStatus());
System.out.println("\n===== TEST CANCELLATION COMPLETED =====");      

// Test No Show
System.out.println("\n===== NO SHOW TESTING =====");
Appointment noShowTest = new Appointment(
        "NOSHOW_TEST",
        patient,
        doctor,
        LocalDateTime.now().plusDays(1)
);

noShowTest.markNoShow();

System.out.println("No Show Test: " + noShowTest.getStatus());
System.out.println("\n===== NO SHOW TEST COMPLETED =====");      





// FACTORY METHOD TEST

System.out.println("\n===== FACTORY METHOD TEST =====");

UserFactory adminFactory = new AdminFactory();
UserFactory receptionistFactory = new ReceptionistFactory();
UserFactory doctorFactory = new DoctorFactory();
UserFactory pharmacistFactory = new PharmacistFactory();
UserFactory accountantFactory = new AccountantFactory();

User admin = adminFactory.createUser(
        "U001", "admin", "1234", "Hospital Admin");

User receptionist = receptionistFactory.createUser(
        "U002", "reception", "1234", "Receptionist");

User doctorUser = doctorFactory.createUser(
        "U003", "doctor", "1234", "Doctor Account");

User pharmacist = pharmacistFactory.createUser(
        "U004", "pharmacist", "1234", "Pharmacist");

User accountant = accountantFactory.createUser(
        "U005", "accountant", "1234", "Accountant");

System.out.println(admin.getFullName() + " - " + admin.getRole());
System.out.println(receptionist.getFullName() + " - " + receptionist.getRole());
System.out.println(doctorUser.getFullName() + " - " + doctorUser.getRole());
System.out.println(pharmacist.getFullName() + " - " + pharmacist.getRole());
System.out.println(accountant.getFullName() + " - " + accountant.getRole());

System.out.println("Factory Method Test Completed!");




// Strategy Pattern


System.out.println("\n===== STRATEGY PATTERN TESTING =====");

double strategySubtotal = 1000;

// Percentage Discount - 10%
DiscountCalculator strategyCalculator =
        new DiscountCalculator(new PercentageDiscount(10));

double percentageResult =
        strategyCalculator.calculate(strategySubtotal);

System.out.println("Percentage Discount: " + percentageResult);
System.out.println("Final Amount: " +
        (strategySubtotal - percentageResult));

// Fixed Discount - 150
strategyCalculator.setStrategy(new FixedDiscount(150));

double fixedResult =
        strategyCalculator.calculate(strategySubtotal);

System.out.println("Fixed Discount: " + fixedResult);

// No Discount
strategyCalculator.setStrategy(new NoDiscount());

double noDiscountResult =
        strategyCalculator.calculate(strategySubtotal);

System.out.println("No Discount: " + noDiscountResult);

// Connect Strategy with Invoice

double strategyDiscount =
        new PercentageDiscount(10).calculateDiscount(1000);

Invoice strategyInvoice = new Invoice(
        "INV_STRATEGY_TEST",
        patient,
        1000,
        strategyDiscount
);

System.out.println("\nInvoice Subtotal: 1000.0");
System.out.println("Invoice Discount: "
        + strategyDiscount);
System.out.println("Invoice Total: "
        + strategyInvoice.getTotal());

System.out.println("\n===== STRATEGY PATTERN TEST COMPLETED =====");





// DECOORATOR Pattern

System.out.println("\n===== DECORATOR PATTERN TESTING =====");

Bill bill = new BasicBill(500);

bill = new ConsultationDecorator(bill, 200);

bill = new LaboratoryDecorator(bill, 150);

bill = new EmergencyDecorator(bill, 100);

System.out.println(bill.getDescription());
System.out.println("Total: " + bill.getCost());

double subtotal = bill.getCost();

Invoice decoratorInvoice = new Invoice("INV_DECORATOR_TEST",patient,subtotal,0);

System.out.println("Invoice Total: " + decoratorInvoice.getTotal());

System.out.println("\n===== DECORATOR PATTERN TEST COMPLETED =====");      




// FACADE PATTERN TESTING


System.out.println("\n===== FACADE PATTERN TESTING =====");

HospitalFacade hospitalFacade = new HospitalFacade();

System.out.println("Hospital Facade Created Successfully");

// Test accessing Services through Facade

System.out.println("Patient Service: "
        + (hospitalFacade.getPatientService() != null));

System.out.println("Doctor Service: "
        + (hospitalFacade.getDoctorService() != null));

System.out.println("Appointment Service: "
        + (hospitalFacade.getAppointmentService() != null));

System.out.println("Queue Service: "
        + (hospitalFacade.getQueueService() != null));

System.out.println("Pharmacy Service: "
        + (hospitalFacade.getPharmacyService() != null));

System.out.println("Invoice Service: "
        + (hospitalFacade.getInvoiceService() != null));

System.out.println("Payment Service: "
        + (hospitalFacade.getPaymentService() != null));

System.out.println("\n===== FACADE TEST COMPLETED =====");






// OBSERVER PATTERN TESTING


System.out.println("\n===== OBSERVER PATTERN TESTING =====");



Patient observerPatient = new Patient("OBSERVER_PATIENT_" + testId," Mohamed", "01012345678","Alexandria",LocalDate.of(2000, 5, 10),"01098765432");

QueueService observerQueue = new QueueService();

DashboardObserver dashboard =
        new DashboardObserver(
                () -> System.out.println("Dashboard refresh requested!")
        );


observerQueue.addObserver(dashboard);

QueueEntry observerEntry = new QueueEntry(
        "OBSERVER_TEST_" + testId,
        observerPatient,
        doctor,
        Priority.URGENT
);

// Add Patient
boolean observerAdded = observerQueue.addToQueue(observerEntry);

System.out.println("Patient Added: " + observerAdded);

// Call Next Patient
QueueEntry calledEntry = observerQueue.callNextPatient();

if (calledEntry != null) {
    System.out.println("Patient Called: "
            + calledEntry.getPatient().getName());
}
// Start Service
boolean started = observerQueue.startService(
        observerEntry.getToken()
);

System.out.println("Service Started: " + started);

// Complete Service
boolean completed = observerQueue.completeService(
        observerEntry.getToken()
);

System.out.println("Service Completed: " + completed);

System.out.println("\n===== OBSERVER TEST COMPLETED =====");





// TEMPLATE METHOD TESTING


System.out.println("\n===== TEMPLATE METHOD TESTING =====");

PatientService workflowPatientService = new PatientService();

Patient workflowPatient = new Patient(
        "TEST_P100_" + testId,
        "Template Test Patient",
        "01012345678",
        "Alexandria",
        java.time.LocalDate.of(2000, 5, 10),
        "01098765432"
);

PatientRegistrationWorkflow registrationWorkflow =
        new PatientRegistrationWorkflow(
                workflowPatient,
                workflowPatientService
        );

boolean workflowResult = registrationWorkflow.execute();

System.out.println("Registration Result: " + workflowResult);

System.out.println("\n===== TEMPLATE METHOD TEST COMPLETED =====");







// BUILDER PATTERN TESTING


System.out.println("\n===== BUILDER PATTERN TESTING =====");

Prescription builtPrescription = new PrescriptionBuilder()
        .setPrescriptionId("BUILDER_TEST_" + testId)
        .setPatient(patient)
        .setDoctor(doctor)
        .setMedication(medication)
        .setDosage("500 mg")
        .setFrequency("Twice daily")
        .setDuration("5 days")
        .setInstructions("After meals")
        .setPrescribedQuantity(3)
        .build();

System.out.println("Prescription ID: "
        + builtPrescription.getPrescriptionId());

System.out.println("Patient: "
        + builtPrescription.getPatient().getName());

System.out.println("Doctor: "
        + builtPrescription.getDoctor().getName());

System.out.println("Medication: "
        + builtPrescription.getMedication().getName());

System.out.println("Quantity: "
        + builtPrescription.getPrescribedQuantity());

System.out.println("\n===== BUILDER TEST COMPLETED =====");









System.out.println("\n===== TESTING COMPLETED =====");
    }
     
}


