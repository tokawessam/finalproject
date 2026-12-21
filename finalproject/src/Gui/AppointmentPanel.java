/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package Gui;

/**
 *
 * @author moham
 */
public class AppointmentPanel extends javax.swing.JPanel {

    private Service.AppointmentService appointmentService
            = new Service.AppointmentService();

    private Service.QueueService queueService
            = new Service.QueueService();

    private Service.PatientService patientService
            = new Service.PatientService();

    private Service.DoctorService doctorService
            = new Service.DoctorService();

    private String selectedPatientId = null;
    private String selectedPatientName = null;

    /**
     * Creates new form AppointmentPanel
     */
    public AppointmentPanel() {
        initComponents();

        System.out.println(
                new java.io.File("appointments.dat").getAbsolutePath()
        );

        loadAppointments();
        searchAppointmentField.getDocument().addDocumentListener(
                new javax.swing.event.DocumentListener() {

            @Override
            public void insertUpdate(javax.swing.event.DocumentEvent e) {
                searchAppointments();
            }

            @Override
            public void removeUpdate(javax.swing.event.DocumentEvent e) {
                searchAppointments();
            }

            @Override
            public void changedUpdate(javax.swing.event.DocumentEvent e) {
                searchAppointments();
            }
        }
        );
    }

    public void showPatientAppointments(String patientId, String patientName) {

        selectedPatientId = patientId;
        selectedPatientName = patientName;

        appointmentTitleLabel.setText("Appointments - " + patientName);

        searchAppointmentField.setText("");

        searchAppointments();
    }

    public void loadAppointments() {

        javax.swing.table.DefaultTableModel model
                = (javax.swing.table.DefaultTableModel) appointmentsTable.getModel();

        model.setRowCount(0);

        for (Model.Appointment appointment
                : appointmentService.getAllAppointments()) {

            Model.Patient patient = appointment.getPatient();
            Model.Doctor doctor = appointment.getDoctor();

            String patientName = patient != null
                    ? patient.getName() : "Unknown";

            String doctorName = doctor != null
                    ? doctor.getName() : "Unknown";

            String department = doctor != null
                    && doctor.getDepartmentId() != null
                    ? doctor.getDepartmentId() : "-";

            String date = appointment.getDateTime()
                    .toLocalDate().toString();

            String time = appointment.getDateTime()
                    .toLocalTime().toString();

            model.addRow(new Object[]{
                appointment.getAppointmentId(),
                patientName,
                doctorName,
                department,
                date,
                time,
                appointment.getStatus()
            });
        }
    }

    private void editSelectedAppointment() {

        int selectedRow = appointmentsTable.getSelectedRow();

        if (selectedRow == -1) {
            javax.swing.JOptionPane.showMessageDialog(
                    this,
                    "Please select an appointment first.",
                    "No Appointment Selected",
                    javax.swing.JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        int modelRow = appointmentsTable.convertRowIndexToModel(selectedRow);

        String appointmentId = appointmentsTable.getModel()
                .getValueAt(modelRow, 0).toString();

        Model.Appointment selectedAppointment
                = appointmentService.findAppointmentById(appointmentId);

        if (selectedAppointment == null) {
            javax.swing.JOptionPane.showMessageDialog(
                    this,
                    "Appointment not found.",
                    "Error",
                    javax.swing.JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        // Create the edit form
        EditAppointmentForm form
                = new EditAppointmentForm(selectedAppointment);

        // Open it in a modal dialog
        javax.swing.JDialog dialog = new javax.swing.JDialog(
                javax.swing.SwingUtilities.getWindowAncestor(this),
                "Edit Appointment",
                java.awt.Dialog.ModalityType.APPLICATION_MODAL
        );

        dialog.setContentPane(form);
        dialog.setResizable(false);
        dialog.pack();
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);

        // Refresh the appointment table
        loadAppointments();
    }

    private void cancelSelectedAppointment() {

        int selectedRow = appointmentsTable.getSelectedRow();

        if (selectedRow == -1) {
            javax.swing.JOptionPane.showMessageDialog(
                    this,
                    "Please select an appointment first."
            );
            return;
        }

        int modelRow = appointmentsTable.convertRowIndexToModel(selectedRow);

        String appointmentId = appointmentsTable.getModel()
                .getValueAt(modelRow, 0).toString();

        Model.Appointment appointment
                = appointmentService.findAppointmentById(appointmentId);

        if (appointment == null) {
            javax.swing.JOptionPane.showMessageDialog(
                    this,
                    "Appointment not found."
            );
            return;
        }

        if (appointment.getStatus() == Model.AppointmentStatus.CANCELLED) {
            javax.swing.JOptionPane.showMessageDialog(
                    this,
                    "This appointment is already cancelled."
            );
            return;
        }

        int confirm = javax.swing.JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to cancel appointment "
                + appointmentId + "?",
                "Confirm Cancellation",
                javax.swing.JOptionPane.YES_NO_OPTION,
                javax.swing.JOptionPane.WARNING_MESSAGE
        );

        if (confirm != javax.swing.JOptionPane.YES_OPTION) {
            return;
        }

        boolean success = appointmentService.cancelAppointment(appointmentId);

        if (success) {
            javax.swing.JOptionPane.showMessageDialog(
                    this,
                    "Appointment cancelled successfully."
            );
            loadAppointments();
        } else {
            javax.swing.JOptionPane.showMessageDialog(
                    this,
                    "Could not cancel the appointment."
            );
        }
    }

    private void searchAppointments() {

        String search = searchAppointmentField.getText()
                .trim().toLowerCase();

        javax.swing.table.DefaultTableModel model
                = (javax.swing.table.DefaultTableModel) appointmentsTable.getModel();

        model.setRowCount(0);

        for (Model.Appointment appointment
                : appointmentService.getAllAppointments()) {
            if (selectedPatientId != null
                    && !appointment.getPatient().getId().equals(selectedPatientId)) {
                continue;
            }

            Model.Patient patient = appointment.getPatient();
            Model.Doctor doctor = appointment.getDoctor();

            String patientName = patient != null
                    ? patient.getName() : "Unknown";

            String doctorName = doctor != null
                    ? doctor.getName() : "Unknown";

            String department = doctor != null
                    && doctor.getDepartmentId() != null
                    ? doctor.getDepartmentId() : "-";

            String date = appointment.getDateTime()
                    .toLocalDate().toString();

            String time = appointment.getDateTime()
                    .toLocalTime().toString();

            String status = appointment.getStatus().toString();

            String searchable
                    = appointment.getAppointmentId() + " "
                    + patientName + " "
                    + doctorName + " "
                    + department + " "
                    + date + " "
                    + time + " "
                    + status;

            if (searchable.toLowerCase().contains(search)) {

                model.addRow(new Object[]{
                    appointment.getAppointmentId(),
                    patientName,
                    doctorName,
                    department,
                    date,
                    time,
                    status
                });
            }
        }
    }

    private void openAddAppointmentForm() {

        AddAppointmentForm form = new AddAppointmentForm();

        javax.swing.JDialog dialog = new javax.swing.JDialog(
                javax.swing.SwingUtilities.getWindowAncestor(this),
                "Book New Appointment",
                java.awt.Dialog.ModalityType.APPLICATION_MODAL
        );

        dialog.setDefaultCloseOperation(
                javax.swing.JDialog.DISPOSE_ON_CLOSE
        );

        dialog.setContentPane(form);
        dialog.pack();
        dialog.setResizable(false);
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);

        // Refresh the appointments table after closing the form
        loadAppointments();
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        appointmentTitleLabel = new javax.swing.JLabel();
        searchAppointmentLabel = new javax.swing.JLabel();
        searchAppointmentField = new javax.swing.JTextField();
        addAppointmentButton = new javax.swing.JButton();
        appointmentScrollPane = new javax.swing.JScrollPane();
        appointmentsTable = new javax.swing.JTable();
        editAppointmentButton = new javax.swing.JButton();
        cancelAppointmentButton = new javax.swing.JButton();
        checkInAppointmentButton = new javax.swing.JButton();
        refreshAppointmentsButton = new javax.swing.JButton();
        backAppointmentsButton = new javax.swing.JButton();

        setBackground(new java.awt.Color(245, 248, 252));
        setPreferredSize(new java.awt.Dimension(970, 675));
        setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        appointmentTitleLabel.setFont(new java.awt.Font("Arial", 1, 28)); // NOI18N
        appointmentTitleLabel.setForeground(new java.awt.Color(25, 55, 85));
        appointmentTitleLabel.setText("Appointment Management");
        appointmentTitleLabel.setPreferredSize(new java.awt.Dimension(600, 45));
        add(appointmentTitleLabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(25, 20, -1, -1));

        searchAppointmentLabel.setFont(new java.awt.Font("Arial", 1, 13)); // NOI18N
        searchAppointmentLabel.setForeground(new java.awt.Color(65, 80, 100));
        searchAppointmentLabel.setText("Search Appointment");
        searchAppointmentLabel.setPreferredSize(new java.awt.Dimension(160, 25));
        add(searchAppointmentLabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(25, 85, -1, -1));

        searchAppointmentField.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        searchAppointmentField.setForeground(new java.awt.Color(45, 55, 65));
        searchAppointmentField.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(210, 220, 230)));
        searchAppointmentField.setPreferredSize(new java.awt.Dimension(400, 38));
        add(searchAppointmentField, new org.netbeans.lib.awtextra.AbsoluteConstraints(25, 115, -1, -1));

        addAppointmentButton.setBackground(new java.awt.Color(25, 55, 85));
        addAppointmentButton.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        addAppointmentButton.setForeground(new java.awt.Color(255, 255, 255));
        addAppointmentButton.setText("+ Add Appointment");
        addAppointmentButton.setBorderPainted(false);
        addAppointmentButton.setFocusable(false);
        addAppointmentButton.setOpaque(true);
        addAppointmentButton.setPreferredSize(new java.awt.Dimension(200, 42));
        addAppointmentButton.addActionListener(this::addAppointmentButtonActionPerformed);
        add(addAppointmentButton, new org.netbeans.lib.awtextra.AbsoluteConstraints(745, 110, -1, -1));

        appointmentScrollPane.setPreferredSize(new java.awt.Dimension(920, 370));

        appointmentsTable.setFont(new java.awt.Font("Arial", 0, 13)); // NOI18N
        appointmentsTable.setForeground(new java.awt.Color(45, 55, 65));
        appointmentsTable.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null}
            },
            new String [] {
                "Appointment ID", " Patient", "Doctor", "Department", "Date", "Time", "Status"
            }
        ));
        appointmentsTable.setAutoResizeMode(javax.swing.JTable.AUTO_RESIZE_ALL_COLUMNS);
        appointmentsTable.setRowHeight(30);
        appointmentsTable.setSelectionBackground(new java.awt.Color(220, 232, 245));
        appointmentsTable.setSelectionForeground(new java.awt.Color(25, 55, 85));
        appointmentScrollPane.setViewportView(appointmentsTable);

        add(appointmentScrollPane, new org.netbeans.lib.awtextra.AbsoluteConstraints(25, 175, -1, -1));

        editAppointmentButton.setBackground(new java.awt.Color(25, 55, 85));
        editAppointmentButton.setFont(new java.awt.Font("Arial", 0, 13)); // NOI18N
        editAppointmentButton.setForeground(new java.awt.Color(255, 255, 255));
        editAppointmentButton.setText("Edit Appointment");
        editAppointmentButton.setBorderPainted(false);
        editAppointmentButton.setFocusable(false);
        editAppointmentButton.setOpaque(true);
        editAppointmentButton.setPreferredSize(new java.awt.Dimension(190, 42));
        editAppointmentButton.addActionListener(this::editAppointmentButtonActionPerformed);
        add(editAppointmentButton, new org.netbeans.lib.awtextra.AbsoluteConstraints(25, 575, -1, -1));

        cancelAppointmentButton.setBackground(new java.awt.Color(190, 55, 55));
        cancelAppointmentButton.setFont(new java.awt.Font("Arial", 0, 13)); // NOI18N
        cancelAppointmentButton.setForeground(new java.awt.Color(255, 255, 255));
        cancelAppointmentButton.setText("Cancel Appointment");
        cancelAppointmentButton.setBorderPainted(false);
        cancelAppointmentButton.setFocusable(false);
        cancelAppointmentButton.setOpaque(true);
        cancelAppointmentButton.setPreferredSize(new java.awt.Dimension(200, 42));
        cancelAppointmentButton.addActionListener(this::cancelAppointmentButtonActionPerformed);
        add(cancelAppointmentButton, new org.netbeans.lib.awtextra.AbsoluteConstraints(230, 575, -1, -1));

        checkInAppointmentButton.setBackground(new java.awt.Color(40, 145, 90));
        checkInAppointmentButton.setFont(new java.awt.Font("Arial", 0, 13)); // NOI18N
        checkInAppointmentButton.setForeground(new java.awt.Color(255, 255, 255));
        checkInAppointmentButton.setText("Check In");
        checkInAppointmentButton.setBorderPainted(false);
        checkInAppointmentButton.setFocusable(false);
        checkInAppointmentButton.setOpaque(true);
        checkInAppointmentButton.setPreferredSize(new java.awt.Dimension(140, 42));
        checkInAppointmentButton.addActionListener(this::checkInAppointmentButtonActionPerformed);
        add(checkInAppointmentButton, new org.netbeans.lib.awtextra.AbsoluteConstraints(445, 575, -1, -1));

        refreshAppointmentsButton.setBackground(new java.awt.Color(85, 100, 115));
        refreshAppointmentsButton.setFont(new java.awt.Font("Arial", 0, 13)); // NOI18N
        refreshAppointmentsButton.setForeground(new java.awt.Color(255, 255, 255));
        refreshAppointmentsButton.setText("Refresh");
        refreshAppointmentsButton.setBorderPainted(false);
        refreshAppointmentsButton.setFocusable(false);
        refreshAppointmentsButton.setOpaque(true);
        refreshAppointmentsButton.setPreferredSize(new java.awt.Dimension(140, 42));
        refreshAppointmentsButton.addActionListener(this::refreshAppointmentsButtonActionPerformed);
        add(refreshAppointmentsButton, new org.netbeans.lib.awtextra.AbsoluteConstraints(600, 575, -1, -1));

        backAppointmentsButton.setBackground(new java.awt.Color(85, 100, 115));
        backAppointmentsButton.setFont(new java.awt.Font("Arial", 0, 13)); // NOI18N
        backAppointmentsButton.setForeground(new java.awt.Color(255, 255, 255));
        backAppointmentsButton.setText("Back");
        backAppointmentsButton.setBorderPainted(false);
        backAppointmentsButton.setFocusable(false);
        backAppointmentsButton.setOpaque(true);
        backAppointmentsButton.setPreferredSize(new java.awt.Dimension(145, 42));
        backAppointmentsButton.addActionListener(this::backAppointmentsButtonActionPerformed);
        add(backAppointmentsButton, new org.netbeans.lib.awtextra.AbsoluteConstraints(800, 575, -1, -1));
    }// </editor-fold>//GEN-END:initComponents

    private void cancelAppointmentButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cancelAppointmentButtonActionPerformed
        // TODO add your handling code here:
        cancelSelectedAppointment();
    }//GEN-LAST:event_cancelAppointmentButtonActionPerformed

    private void checkInAppointmentButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_checkInAppointmentButtonActionPerformed
        // TODO add your handling code here:
        int selectedRow = appointmentsTable.getSelectedRow();

        if (selectedRow == -1) {
            javax.swing.JOptionPane.showMessageDialog(
                    this,
                    "Please select an appointment first.",
                    "No Appointment Selected",
                    javax.swing.JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        int modelRow = appointmentsTable.convertRowIndexToModel(selectedRow);

        String appointmentId = appointmentsTable.getModel()
                .getValueAt(modelRow, 0).toString();

        Model.Appointment appointment
                = appointmentService.findAppointmentById(appointmentId);

        if (appointment == null) {
            javax.swing.JOptionPane.showMessageDialog(
                    this,
                    "Appointment not found.",
                    "Error",
                    javax.swing.JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        if (appointment.getStatus() != Model.AppointmentStatus.BOOKED) {
            javax.swing.JOptionPane.showMessageDialog(
                    this,
                    "Only booked appointments can be checked in.",
                    "Invalid Action",
                    javax.swing.JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        if (appointmentService.checkInAppointment(appointmentId)) {
            String token = queueService.generateNextToken();

            Model.QueueEntry queueEntry = new Model.QueueEntry(
                    token,
                    appointment.getPatient(),
                    appointment.getDoctor(),
                    Model.Priority.NORMAL
            );

            boolean addedToQueue = queueService.addToQueue(queueEntry);

            if (!addedToQueue) {
                javax.swing.JOptionPane.showMessageDialog(
                        this,
                        "Appointment checked in, but the patient could not be added to the queue.",
                        "Queue Error",
                        javax.swing.JOptionPane.ERROR_MESSAGE
                );
                loadAppointments();
                return;
            }

            javax.swing.JOptionPane.showMessageDialog(
                    this,
                    "Patient checked in successfully!",
                    "Success",
                    javax.swing.JOptionPane.INFORMATION_MESSAGE
            );

            loadAppointments();

        } else {
            javax.swing.JOptionPane.showMessageDialog(
                    this,
                    "Could not check in this appointment.",
                    "Error",
                    javax.swing.JOptionPane.ERROR_MESSAGE
            );
        }

    }//GEN-LAST:event_checkInAppointmentButtonActionPerformed

    private void refreshAppointmentsButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_refreshAppointmentsButtonActionPerformed
        // TODO add your handling code here:
        loadAppointments();

        searchAppointmentField.setText("");

        javax.swing.JOptionPane.showMessageDialog(
                this,
                "Appointments refreshed successfully!",
                "Refresh",
                javax.swing.JOptionPane.INFORMATION_MESSAGE
        );
    }//GEN-LAST:event_refreshAppointmentsButtonActionPerformed

    private void backAppointmentsButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_backAppointmentsButtonActionPerformed
        // TODO add your handling code here:

        java.awt.Window window
                = javax.swing.SwingUtilities.getWindowAncestor(this);

        if (window instanceof MainFrame) {
            ((MainFrame) window).showDashboard();
        }

    }//GEN-LAST:event_backAppointmentsButtonActionPerformed

    private void addAppointmentButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_addAppointmentButtonActionPerformed
        // TODO add your handling code here:
        openAddAppointmentForm();
    }//GEN-LAST:event_addAppointmentButtonActionPerformed

    private void editAppointmentButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_editAppointmentButtonActionPerformed
        // TODO add your handling code here:
        editSelectedAppointment();
    }//GEN-LAST:event_editAppointmentButtonActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton addAppointmentButton;
    private javax.swing.JScrollPane appointmentScrollPane;
    private javax.swing.JLabel appointmentTitleLabel;
    private javax.swing.JTable appointmentsTable;
    private javax.swing.JButton backAppointmentsButton;
    private javax.swing.JButton cancelAppointmentButton;
    private javax.swing.JButton checkInAppointmentButton;
    private javax.swing.JButton editAppointmentButton;
    private javax.swing.JButton refreshAppointmentsButton;
    private javax.swing.JTextField searchAppointmentField;
    private javax.swing.JLabel searchAppointmentLabel;
    // End of variables declaration//GEN-END:variables
}
