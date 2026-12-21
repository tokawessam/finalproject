/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package Gui;

/**
 *
 * @author moham
 */
public class EditAppointmentForm extends javax.swing.JPanel {

    private Service.PatientService patientService
            = new Service.PatientService();

    private Service.DoctorService doctorService
            = new Service.DoctorService();

    private java.util.Map<String, Model.Patient> patientChoices
            = new java.util.HashMap<>();

    private java.util.Map<String, Model.Doctor> doctorChoices
            = new java.util.HashMap<>();
    private Service.AppointmentService appointmentService
            = new Service.AppointmentService();
    private Model.Appointment selectedAppointment;

    /**
     * Creates new form AddAppointmentForm
     */
    public EditAppointmentForm(Model.Appointment appointment) {

        initComponents();

        selectedAppointment = appointment;

        loadPatientsAndDoctors();

        // Select existing patient
        String patientKey = selectedAppointment.getPatient().getName()
                + " (" + selectedAppointment.getPatient().getId() + ")";

        if (!patientChoices.containsKey(patientKey)) {
            patientComboBox.addItem(patientKey);
            patientChoices.put(patientKey, selectedAppointment.getPatient());
        }

        patientComboBox.setSelectedItem(patientKey);

        // Select existing doctor
        String doctorKey = selectedAppointment.getDoctor().getName()
                + " (" + selectedAppointment.getDoctor().getId() + ")";

        if (!doctorChoices.containsKey(doctorKey)) {
            doctorComboBox.addItem(doctorKey);
            doctorChoices.put(doctorKey, selectedAppointment.getDoctor());
        }

        doctorComboBox.setSelectedItem(doctorKey);

        // Fill existing date and time
        appointmentDateField.setText(
                selectedAppointment.getDateTime().toLocalDate().toString()
        );

        appointmentTimeField.setText(
                selectedAppointment.getDateTime().toLocalTime()
                        .format(java.time.format.DateTimeFormatter.ofPattern("HH:mm"))
        );

  
    }

    private void loadPatientsAndDoctors() {

        patientComboBox.removeAllItems();
        doctorComboBox.removeAllItems();

        patientChoices.clear();
        doctorChoices.clear();

        for (Model.Patient patient : patientService.getAllPatients()) {

            String display = patient.getName() + " (" + patient.getId() + ")";

            patientComboBox.addItem(display);
            patientChoices.put(display, patient);
        }

        for (Model.Doctor doctor : doctorService.getAllDoctors()) {

            if (doctor.isActive()) {

                String display = doctor.getName() + " (" + doctor.getId() + ")";

                doctorComboBox.addItem(display);
                doctorChoices.put(display, doctor);
            }
        }
    }

    private void editAppointment() {

        try {

            // Get selected patient
            String patientKey = (String) patientComboBox.getSelectedItem();

            if (patientKey == null) {
                javax.swing.JOptionPane.showMessageDialog(
                        this, "Please select a patient."
                );
                return;
            }

            Model.Patient patient = patientChoices.get(patientKey);

            // Get selected doctor
            String doctorKey = (String) doctorComboBox.getSelectedItem();

            if (doctorKey == null) {
                javax.swing.JOptionPane.showMessageDialog(
                        this, "Please select a doctor."
                );
                return;
            }

            Model.Doctor doctor = doctorChoices.get(doctorKey);

            // Validate date
            String dateText = appointmentDateField.getText().trim();

            if (dateText.isEmpty()) {
                javax.swing.JOptionPane.showMessageDialog(
                        this, "Please enter the appointment date."
                );
                return;
            }

            java.time.LocalDate date
                    = java.time.LocalDate.parse(dateText);

            // Validate time
            String timeText = appointmentTimeField.getText().trim();

            if (timeText.isEmpty()) {
                javax.swing.JOptionPane.showMessageDialog(
                        this, "Please enter the appointment time."
                );
                return;
            }

            java.time.LocalTime time
                    = java.time.LocalTime.parse(timeText);

            java.time.LocalDateTime dateTime
                    = java.time.LocalDateTime.of(date, time);

            if (!dateTime.isAfter(java.time.LocalDateTime.now())) {
                javax.swing.JOptionPane.showMessageDialog(
                        this,
                        "Appointment date and time must be in the future."
                );
                return;
            }

            // Create updated appointment with the same ID
            Model.Appointment updatedAppointment
                    = new Model.Appointment(
                            selectedAppointment.getAppointmentId(),
                            patient,
                            doctor,
                            dateTime
                    );

            // Preserve the appointment's current status
            updatedAppointment.setStatus(selectedAppointment.getStatus());

            // Update appointment
            boolean success
                    = appointmentService.updateAppointment(updatedAppointment);

            if (success) {

                javax.swing.JOptionPane.showMessageDialog(
                        this,
                        "Appointment updated successfully!",
                        "Success",
                        javax.swing.JOptionPane.INFORMATION_MESSAGE
                );

                java.awt.Window window
                        = javax.swing.SwingUtilities.getWindowAncestor(this);

                if (window != null) {
                    window.dispose();
                }

            } else {

                javax.swing.JOptionPane.showMessageDialog(
                        this,
                        "Update failed!\n"
                        + "Check doctor availability, working hours, "
                        + "and appointment conflicts.",
                        "Update Error",
                        javax.swing.JOptionPane.ERROR_MESSAGE
                );
            }

        } catch (java.time.format.DateTimeParseException ex) {

            javax.swing.JOptionPane.showMessageDialog(
                    this,
                    "Invalid date or time format.\n"
                    + "Date: YYYY-MM-DD\n"
                    + "Time: HH:MM",
                    "Invalid Input",
                    javax.swing.JOptionPane.ERROR_MESSAGE
            );

        } catch (Exception ex) {

            javax.swing.JOptionPane.showMessageDialog(
                    this,
                    "An unexpected error occurred: " + ex.getMessage(),
                    "Error",
                    javax.swing.JOptionPane.ERROR_MESSAGE
            );
        }
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        addAppointmentTitleLabel = new javax.swing.JLabel();
        patientLabel = new javax.swing.JLabel();
        doctorLabel = new javax.swing.JLabel();
        doctorComboBox = new javax.swing.JComboBox<>();
        appointmentDateLabel = new javax.swing.JLabel();
        patientComboBox = new javax.swing.JComboBox<>();
        appointmentDateField = new javax.swing.JTextField();
        appointmentTimeLabel = new javax.swing.JLabel();
        appointmentTimeField = new javax.swing.JTextField();
        appointmentInfoLabel = new javax.swing.JLabel();
        saveAppointmentButton = new javax.swing.JButton();
        cancelAppointmentButton = new javax.swing.JButton();

        setBackground(new java.awt.Color(245, 248, 252));
        setPreferredSize(new java.awt.Dimension(600, 460));
        setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        addAppointmentTitleLabel.setFont(new java.awt.Font("Arial", 1, 24)); // NOI18N
        addAppointmentTitleLabel.setForeground(new java.awt.Color(25, 55, 85));
        addAppointmentTitleLabel.setText("Edit Appointment");
        addAppointmentTitleLabel.setPreferredSize(new java.awt.Dimension(500, 40));
        add(addAppointmentTitleLabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(25, 20, -1, -1));

        patientLabel.setFont(new java.awt.Font("Arial", 1, 13)); // NOI18N
        patientLabel.setForeground(new java.awt.Color(65, 80, 100));
        patientLabel.setText("Select Patient");
        patientLabel.setPreferredSize(new java.awt.Dimension(150, 25));
        add(patientLabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(35, 90, -1, -1));

        doctorLabel.setFont(new java.awt.Font("Arial", 1, 13)); // NOI18N
        doctorLabel.setForeground(new java.awt.Color(65, 80, 100));
        doctorLabel.setText("Select Doctor");
        doctorLabel.setPreferredSize(new java.awt.Dimension(150, 25));
        add(doctorLabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(35, 175, -1, -1));

        doctorComboBox.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        doctorComboBox.setForeground(new java.awt.Color(45, 55, 65));
        doctorComboBox.setPreferredSize(new java.awt.Dimension(530, 38));
        add(doctorComboBox, new org.netbeans.lib.awtextra.AbsoluteConstraints(35, 205, -1, -1));

        appointmentDateLabel.setFont(new java.awt.Font("Arial", 1, 13)); // NOI18N
        appointmentDateLabel.setForeground(new java.awt.Color(65, 80, 100));
        appointmentDateLabel.setText("Appointment Date (YYYY-MM-DD)");
        appointmentDateLabel.setPreferredSize(new java.awt.Dimension(260, 25));
        add(appointmentDateLabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(35, 260, -1, -1));

        patientComboBox.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        patientComboBox.setForeground(new java.awt.Color(45, 55, 65));
        patientComboBox.setPreferredSize(new java.awt.Dimension(530, 38));
        add(patientComboBox, new org.netbeans.lib.awtextra.AbsoluteConstraints(35, 120, -1, -1));

        appointmentDateField.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        appointmentDateField.setForeground(new java.awt.Color(45, 55, 65));
        appointmentDateField.setPreferredSize(new java.awt.Dimension(250, 38));
        add(appointmentDateField, new org.netbeans.lib.awtextra.AbsoluteConstraints(35, 290, -1, -1));

        appointmentTimeLabel.setFont(new java.awt.Font("Arial", 1, 13)); // NOI18N
        appointmentTimeLabel.setForeground(new java.awt.Color(65, 80, 100));
        appointmentTimeLabel.setText("Appointment Time (HH:MM)");
        appointmentTimeLabel.setPreferredSize(new java.awt.Dimension(250, 25));
        add(appointmentTimeLabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(315, 260, -1, -1));

        appointmentTimeField.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        appointmentTimeField.setForeground(new java.awt.Color(45, 55, 65));
        appointmentTimeField.setPreferredSize(new java.awt.Dimension(250, 38));
        add(appointmentTimeField, new org.netbeans.lib.awtextra.AbsoluteConstraints(315, 290, -1, -1));

        appointmentInfoLabel.setFont(new java.awt.Font("Arial", 2, 12)); // NOI18N
        appointmentInfoLabel.setForeground(new java.awt.Color(100, 110, 125));
        appointmentInfoLabel.setText("Appointments are subject to doctor availability.");
        appointmentInfoLabel.setPreferredSize(new java.awt.Dimension(530, 25));
        add(appointmentInfoLabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(35, 350, -1, -1));

        saveAppointmentButton.setBackground(new java.awt.Color(40, 145, 90));
        saveAppointmentButton.setFont(new java.awt.Font("Arial", 1, 13)); // NOI18N
        saveAppointmentButton.setForeground(new java.awt.Color(255, 255, 255));
        saveAppointmentButton.setText("Save Changes");
        saveAppointmentButton.setBorderPainted(false);
        saveAppointmentButton.setFocusPainted(false);
        saveAppointmentButton.setOpaque(true);
        saveAppointmentButton.setPreferredSize(new java.awt.Dimension(255, 40));
        saveAppointmentButton.addActionListener(this::saveAppointmentButtonActionPerformed);
        add(saveAppointmentButton, new org.netbeans.lib.awtextra.AbsoluteConstraints(310, 405, -1, -1));

        cancelAppointmentButton.setBackground(new java.awt.Color(85, 100, 115));
        cancelAppointmentButton.setFont(new java.awt.Font("Arial", 1, 13)); // NOI18N
        cancelAppointmentButton.setForeground(new java.awt.Color(255, 255, 255));
        cancelAppointmentButton.setText("Cancel");
        cancelAppointmentButton.setBorderPainted(false);
        cancelAppointmentButton.setFocusPainted(false);
        cancelAppointmentButton.setOpaque(true);
        cancelAppointmentButton.setPreferredSize(new java.awt.Dimension(250, 40));
        cancelAppointmentButton.addActionListener(this::cancelAppointmentButtonActionPerformed);
        add(cancelAppointmentButton, new org.netbeans.lib.awtextra.AbsoluteConstraints(35, 405, -1, -1));
    }// </editor-fold>//GEN-END:initComponents

    private void saveAppointmentButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_saveAppointmentButtonActionPerformed
        // TODO add your handling code here:
        editAppointment();
    }//GEN-LAST:event_saveAppointmentButtonActionPerformed

    private void cancelAppointmentButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cancelAppointmentButtonActionPerformed
        // TODO add your handling code here:
        java.awt.Window window
                = javax.swing.SwingUtilities.getWindowAncestor(this);

        if (window != null) {
            window.dispose();
        }
    }//GEN-LAST:event_cancelAppointmentButtonActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel addAppointmentTitleLabel;
    private javax.swing.JTextField appointmentDateField;
    private javax.swing.JLabel appointmentDateLabel;
    private javax.swing.JLabel appointmentInfoLabel;
    private javax.swing.JTextField appointmentTimeField;
    private javax.swing.JLabel appointmentTimeLabel;
    private javax.swing.JButton cancelAppointmentButton;
    private javax.swing.JComboBox<String> doctorComboBox;
    private javax.swing.JLabel doctorLabel;
    private javax.swing.JComboBox<String> patientComboBox;
    private javax.swing.JLabel patientLabel;
    private javax.swing.JButton saveAppointmentButton;
    // End of variables declaration//GEN-END:variables
}
