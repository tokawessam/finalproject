/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package Gui;

import Model.Patient;
import Service.PatientService;

import javax.swing.table.DefaultTableModel;
import java.util.List;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.UUID;

import javax.swing.JOptionPane;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

/**
 *
 * @author moham
 */
/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
/**
 *
 * @author moham
 */
public class PatientPanel extends javax.swing.JPanel {

   private final PatientService patientService;

    private String editingPatientId = null;

    private final DateTimeFormatter dateFormatter
            = DateTimeFormatter.ofPattern("MM/dd/uuuu")
                    .withResolverStyle(java.time.format.ResolverStyle.STRICT);

    // ==========================================
    // CONSTRUCTOR
    // ==========================================
    public PatientPanel() {
    this(new Patterns.HospitalFacade());
}

public PatientPanel(Patterns.HospitalFacade facade) {

    if (facade == null) {
        throw new IllegalArgumentException("Facade cannot be null.");
    }

    patientService = facade.getPatientService();

    initComponents();

    phoneErrorLabel.setVisible(false);

    setupSearch();
    setupTableSelection();

    loadPatients();
}

    // ==========================================
    // LOAD PATIENTS
    // ==========================================
    private void loadPatients() {

        filterPatients();
    }

    // ==========================================
    // CLEAR FORM
    // ==========================================
    private void clearForm() {

        editingPatientId = null;

        patientNameField.setText("");
        patientPhoneField.setText("");
        patientAddressField.setText("");
        patientBirthDateField.setText("mm/dd/yyyy");
        emergencyContactField.setText("");

        phoneErrorLabel.setVisible(false);

        patientFormTitleLabel.setText("Register / edit patient");
        savePatientButton.setText("Save patient");

        patientsTable.clearSelection();
    }

    // ==========================================
    // SAVE / ADD / UPDATE PATIENT
    // ==========================================
    private void savePatient() {

        String name = patientNameField.getText().trim();
        String phone = patientPhoneField.getText().trim();
        String address = patientAddressField.getText().trim();
        String birthDateText = patientBirthDateField.getText().trim();
        String emergencyContact = emergencyContactField.getText().trim();

        // Validate empty fields
        if (name.isEmpty()
                || phone.isEmpty()
                || address.isEmpty()
                || birthDateText.isEmpty()
                || birthDateText.equalsIgnoreCase("mm/dd/yyyy")
                || emergencyContact.isEmpty()) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please fill in all fields.",
                    "Missing Information",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        // Validate phone number
        if (!phone.matches("\\d{11}")) {

            phoneErrorLabel.setVisible(true);

            JOptionPane.showMessageDialog(
                    this,
                    "Phone number must contain exactly 11 digits.",
                    "Invalid Phone",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        phoneErrorLabel.setVisible(false);

        // Validate date of birth
        LocalDate dateOfBirth;

        try {

            dateOfBirth = LocalDate.parse(birthDateText, dateFormatter);

            if (dateOfBirth.isAfter(LocalDate.now())) {

                JOptionPane.showMessageDialog(
                        this,
                        "Date of birth cannot be in the future.",
                        "Invalid Date",
                        JOptionPane.WARNING_MESSAGE
                );

                return;
            }

        } catch (DateTimeParseException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Enter a valid date in MM/dd/yyyy format.",
                    "Invalid Date",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        // Generate ID for new patients
        String patientId = editingPatientId;

        if (patientId == null) {

            patientId = "P-" + UUID.randomUUID()
                    .toString()
                    .substring(0, 8)
                    .toUpperCase();
        }

        // Create patient object
        Patient patient = new Patient(
                patientId,
                name,
                phone,
                address,
                dateOfBirth,
                emergencyContact
        );

        boolean success;

        // Add or update
       if (editingPatientId == null) {

    Patterns.PatientRegistrationWorkflow workflow =
        new Patterns.PatientRegistrationWorkflow(
                patient,
                patientService
        );

success = workflow.execute();

    } else {

            // Preserve inactive status when editing
            Patient oldPatient
                    = patientService.findPatientById(editingPatientId);

            if (oldPatient != null && !oldPatient.isActive()) {
                patient.deactivate();
            }

            success = patientService.updatePatient(patient);
        }

        // Display result
        if (success) {

            JOptionPane.showMessageDialog(
                    this,
                    "Patient saved successfully!",
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE
            );

            clearForm();
            loadPatients();

        } else {

            JOptionPane.showMessageDialog(
                    this,
                    "Could not save patient. Please try again.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // ==========================================
    // SEARCH SETUP
    // ==========================================
    private void setupSearch() {

        searchPatientField.getDocument().addDocumentListener(
                new DocumentListener() {

            @Override
            public void insertUpdate(DocumentEvent e) {
                filterPatients();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                filterPatients();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                filterPatients();
            }
        });
    }

    // ==========================================
    // FILTER PATIENTS
    // ==========================================
    private void filterPatients() {

        DefaultTableModel model
                = (DefaultTableModel) patientsTable.getModel();

        model.setRowCount(0);

        List<Patient> patients = patientService.getAllPatients();

        String searchText = searchPatientField.getText()
                .trim()
                .toLowerCase();

        // Treat placeholder as an empty search
        if (searchText.equals("search patients")) {
            searchText = "";
        }

        int selectedFilter = searchFilterComboBox.getSelectedIndex();

        for (Patient patient : patients) {

            String value = "";

            // Search by selected category
            switch (selectedFilter) {

                case 0:
                    value = patient.getName();
                    break;

                case 1:
                    value = patient.getId();
                    break;

                case 2:
                    value = patient.getPhone();
                    break;

                default:
                    value = "";
            }

            if (value == null) {
                value = "";
            }

            // Check search match
            if (value.toLowerCase().contains(searchText)) {

                Object[] row = {
                    patient.getId(),
                    patient.getName(),
                    patient.getPhone(),
                    patient.getDateOfBirth() == null
                    ? ""
                    : patient.getDateOfBirth().format(dateFormatter),
                    patient.isActive() ? "Active" : "Inactive"
                };

                model.addRow(row);
            }
        }
    }

    // ==========================================
    // TABLE SELECTION
    // ==========================================
    private void setupTableSelection() {

        patientsTable.getSelectionModel().addListSelectionListener(e -> {

            if (e.getValueIsAdjusting()) {
                return;
            }

            int selectedRow = patientsTable.getSelectedRow();

            if (selectedRow == -1) {
                return;
            }

            // Convert view row to model row
            int modelRow = patientsTable.convertRowIndexToModel(selectedRow);

            String patientId = patientsTable.getModel()
                    .getValueAt(modelRow, 0).toString();

            Patient patient
                    = patientService.findPatientById(patientId);

            if (patient == null) {
                return;
            }

            // Fill form with patient information
            editingPatientId = patient.getId();

            patientNameField.setText(patient.getName());
            patientPhoneField.setText(patient.getPhone());
            patientAddressField.setText(patient.getAddress());

            if (patient.getDateOfBirth() != null) {

                patientBirthDateField.setText(
                        patient.getDateOfBirth().format(dateFormatter)
                );

            } else {

                patientBirthDateField.setText("");
            }

            emergencyContactField.setText(
                    patient.getEmergencyContact()
            );

            phoneErrorLabel.setVisible(false);

            patientFormTitleLabel.setText("Edit patient");

            savePatientButton.setText("Update patient");
        });
    }

    // ==========================================
    // MEDICAL HISTORY / APPOINTMENTS / INVOICES
    // ==========================================
    private void showPatientAction(String action) {

        int selectedRow = patientsTable.getSelectedRow();

        if (selectedRow == -1) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please select a patient first.",
                    "No Patient Selected",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        int modelRow = patientsTable.convertRowIndexToModel(selectedRow);

        String patientId = patientsTable.getModel()
                .getValueAt(modelRow, 0).toString();

        Patient patient
                = patientService.findPatientById(patientId);

        if (patient == null) {
            return;
        }
        if (action.equals("Medical History")) {

            java.awt.Window window
                    = javax.swing.SwingUtilities.getWindowAncestor(this);

            if (window instanceof MainFrame) {
                ((MainFrame) window).showPatientMedicalHistory(
                        patient.getId(),
                        patient.getName()
                );
            }

            return;
        }
        if (action.equals("Appointments")) {
            java.awt.Window window
                    = javax.swing.SwingUtilities.getWindowAncestor(this);

            if (window instanceof MainFrame) {
                ((MainFrame) window).showPatientAppointments(
                        patient.getId(),
                        patient.getName()
                );
            }
            return;
        }
        if (action.equals("Invoices")) {

            java.awt.Window window
                    = javax.swing.SwingUtilities.getWindowAncestor(this);

            if (window instanceof MainFrame) {
                ((MainFrame) window).showPatientInvoices(
                        patient.getId(),
                        patient.getName()
                );
            }

            return;
        }

        JOptionPane.showMessageDialog(
                this,
                action + " for:\n\n"
                + patient.getName()
                + "\nPatient ID: " + patient.getId()
                + "\n\nThis section will be connected to its screen next.",
                action,
                JOptionPane.INFORMATION_MESSAGE
        );
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        patientsTitleLabel = new javax.swing.JLabel();
        newPatientButton = new javax.swing.JButton();
        patientDirectoryPanel = new javax.swing.JPanel();
        directoryTitleLabel = new javax.swing.JLabel();
        searchPatientField = new javax.swing.JTextField();
        searchFilterComboBox = new javax.swing.JComboBox<>();
        patientScrollPane = new javax.swing.JScrollPane();
        patientsTable = new javax.swing.JTable();
        medicalHistoryButton = new javax.swing.JButton();
        patientInvoicesButton = new javax.swing.JButton();
        patientAppointmentsButton = new javax.swing.JButton();
        patientFormPanel = new javax.swing.JPanel();
        patientFormTitleLabel = new javax.swing.JLabel();
        nameLabel = new javax.swing.JLabel();
        patientNameField = new javax.swing.JTextField();
        phoneLabel = new javax.swing.JLabel();
        patientPhoneField = new javax.swing.JTextField();
        phoneErrorLabel = new javax.swing.JLabel();
        patientAddressField = new javax.swing.JTextField();
        addressLabel = new javax.swing.JLabel();
        birthDateLabel = new javax.swing.JLabel();
        emergencyContactLabel = new javax.swing.JLabel();
        patientBirthDateField = new javax.swing.JTextField();
        emergencyContactField = new javax.swing.JTextField();
        savePatientButton = new javax.swing.JButton();
        clearPatientFormButton = new javax.swing.JButton();

        setBackground(new java.awt.Color(242, 246, 252));
        setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 1, 1, 1));
        setPreferredSize(new java.awt.Dimension(788, 613));
        setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        patientsTitleLabel.setFont(new java.awt.Font("SansSerif", 1, 24)); // NOI18N
        patientsTitleLabel.setText("Patients");
        patientsTitleLabel.setAlignmentX(20.0F);
        patientsTitleLabel.setAlignmentY(20.0F);
        patientsTitleLabel.setPreferredSize(new java.awt.Dimension(300, 40));
        add(patientsTitleLabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 15, -1, -1));

        newPatientButton.setBackground(new java.awt.Color(35, 83, 125));
        newPatientButton.setFont(new java.awt.Font("SansSerif", 1, 12)); // NOI18N
        newPatientButton.setForeground(new java.awt.Color(255, 255, 255));
        newPatientButton.setText("+ New patient ");
        newPatientButton.setAlignmentX(700.0F);
        newPatientButton.setAlignmentY(18.0F);
        newPatientButton.setFocusable(false);
        newPatientButton.setPreferredSize(new java.awt.Dimension(120, 36));
        newPatientButton.addActionListener(this::newPatientButtonActionPerformed);
        add(newPatientButton, new org.netbeans.lib.awtextra.AbsoluteConstraints(680, 12, -1, -1));

        patientDirectoryPanel.setBackground(new java.awt.Color(255, 255, 255));
        patientDirectoryPanel.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(225, 231, 237)));
        patientDirectoryPanel.setAlignmentX(20.0F);
        patientDirectoryPanel.setAlignmentY(90.0F);
        patientDirectoryPanel.setPreferredSize(new java.awt.Dimension(498, 550));
        patientDirectoryPanel.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        directoryTitleLabel.setFont(new java.awt.Font("SansSerif", 1, 12)); // NOI18N
        directoryTitleLabel.setForeground(new java.awt.Color(35, 55, 75));
        directoryTitleLabel.setText("\tPatient Directory");
        directoryTitleLabel.setPreferredSize(new java.awt.Dimension(200, 24));
        patientDirectoryPanel.add(directoryTitleLabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(14, 12, -1, -1));

        searchPatientField.setFont(new java.awt.Font("SansSerif", 0, 11)); // NOI18N
        searchPatientField.setText("Search patients");
        searchPatientField.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(215, 222, 230)));
        searchPatientField.setPreferredSize(new java.awt.Dimension(383, 36));
        patientDirectoryPanel.add(searchPatientField, new org.netbeans.lib.awtextra.AbsoluteConstraints(14, 37, -1, -1));

        searchFilterComboBox.setFont(new java.awt.Font("SansSerif", 0, 10)); // NOI18N
        searchFilterComboBox.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "By name", "By ID", "By phone" }));
        searchFilterComboBox.setPreferredSize(new java.awt.Dimension(80, 36));
        patientDirectoryPanel.add(searchFilterComboBox, new org.netbeans.lib.awtextra.AbsoluteConstraints(403, 37, -1, -1));

        patientScrollPane.setPreferredSize(new java.awt.Dimension(470, 150));

        patientsTable.setFont(new java.awt.Font("SansSerif", 1, 12)); // NOI18N
        patientsTable.setForeground(new java.awt.Color(85, 100, 115));
        patientsTable.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null}
            },
            new String [] {
                "ID", "Name", "Phone", "Birth date", "Status"
            }
        ));
        patientsTable.setGridColor(new java.awt.Color(240, 243, 247));
        patientsTable.setRowHeight(35);
        patientsTable.setSelectionBackground(new java.awt.Color(225, 239, 250));
        patientsTable.setSelectionForeground(new java.awt.Color(85, 100, 115));
        patientsTable.setShowGrid(true);
        patientsTable.setShowVerticalLines(false);
        patientScrollPane.setViewportView(patientsTable);

        patientDirectoryPanel.add(patientScrollPane, new org.netbeans.lib.awtextra.AbsoluteConstraints(13, 83, -1, -1));

        medicalHistoryButton.setBackground(new java.awt.Color(35, 55, 75));
        medicalHistoryButton.setFont(new java.awt.Font("Arial", 1, 12)); // NOI18N
        medicalHistoryButton.setForeground(new java.awt.Color(255, 255, 255));
        medicalHistoryButton.setText("Medical history ");
        medicalHistoryButton.setActionCommand(" ");
        medicalHistoryButton.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(215, 222, 230), 1, true));
        medicalHistoryButton.setBorderPainted(false);
        medicalHistoryButton.setFocusable(false);
        medicalHistoryButton.setOpaque(true);
        medicalHistoryButton.setPreferredSize(new java.awt.Dimension(115, 36));
        medicalHistoryButton.addActionListener(this::medicalHistoryButtonActionPerformed);
        patientDirectoryPanel.add(medicalHistoryButton, new org.netbeans.lib.awtextra.AbsoluteConstraints(14, 252, -1, -1));

        patientInvoicesButton.setBackground(new java.awt.Color(35, 55, 75));
        patientInvoicesButton.setFont(new java.awt.Font("Arial", 1, 12)); // NOI18N
        patientInvoicesButton.setForeground(new java.awt.Color(255, 255, 255));
        patientInvoicesButton.setText("Invoices");
        patientInvoicesButton.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(215, 222, 230), 1, true));
        patientInvoicesButton.setBorderPainted(false);
        patientInvoicesButton.setFocusable(false);
        patientInvoicesButton.setOpaque(true);
        patientInvoicesButton.setPreferredSize(new java.awt.Dimension(115, 36));
        patientInvoicesButton.addActionListener(this::patientInvoicesButtonActionPerformed);
        patientDirectoryPanel.add(patientInvoicesButton, new org.netbeans.lib.awtextra.AbsoluteConstraints(256, 252, -1, -1));

        patientAppointmentsButton.setBackground(new java.awt.Color(35, 55, 75));
        patientAppointmentsButton.setFont(new java.awt.Font("Arial", 1, 12)); // NOI18N
        patientAppointmentsButton.setForeground(new java.awt.Color(255, 255, 255));
        patientAppointmentsButton.setText("Appointments ");
        patientAppointmentsButton.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(215, 222, 230), 1, true));
        patientAppointmentsButton.setBorderPainted(false);
        patientAppointmentsButton.setFocusable(false);
        patientAppointmentsButton.setOpaque(true);
        patientAppointmentsButton.setPreferredSize(new java.awt.Dimension(115, 36));
        patientAppointmentsButton.addActionListener(this::patientAppointmentsButtonActionPerformed);
        patientDirectoryPanel.add(patientAppointmentsButton, new org.netbeans.lib.awtextra.AbsoluteConstraints(135, 252, -1, -1));

        add(patientDirectoryPanel, new org.netbeans.lib.awtextra.AbsoluteConstraints(19, 60, -1, -1));

        patientFormPanel.setBackground(new java.awt.Color(255, 255, 255));
        patientFormPanel.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(225, 231, 237)));
        patientFormPanel.setAlignmentX(562.0F);
        patientFormPanel.setAlignmentY(90.0F);
        patientFormPanel.setPreferredSize(new java.awt.Dimension(248, 550));
        patientFormPanel.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        patientFormTitleLabel.setFont(new java.awt.Font("Arial", 1, 12)); // NOI18N
        patientFormTitleLabel.setForeground(new java.awt.Color(35, 55, 75));
        patientFormTitleLabel.setText("\tRegister / edit patient");
        patientFormTitleLabel.setPreferredSize(new java.awt.Dimension(220, 22));
        patientFormPanel.add(patientFormTitleLabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(12, 12, -1, -1));

        nameLabel.setFont(new java.awt.Font("Arial", 0, 12)); // NOI18N
        nameLabel.setText("Name");
        nameLabel.setPreferredSize(new java.awt.Dimension(200, 18));
        patientFormPanel.add(nameLabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(12, 36, -1, -1));

        patientNameField.setPreferredSize(new java.awt.Dimension(224, 36));
        patientFormPanel.add(patientNameField, new org.netbeans.lib.awtextra.AbsoluteConstraints(12, 52, -1, -1));

        phoneLabel.setFont(new java.awt.Font("Arial", 0, 12)); // NOI18N
        phoneLabel.setText("Phone");
        phoneLabel.setPreferredSize(new java.awt.Dimension(200, 18));
        patientFormPanel.add(phoneLabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(12, 92, -1, -1));

        patientPhoneField.setPreferredSize(new java.awt.Dimension(224, 36));
        patientFormPanel.add(patientPhoneField, new org.netbeans.lib.awtextra.AbsoluteConstraints(12, 108, -1, -1));

        phoneErrorLabel.setBackground(new java.awt.Color(255, 235, 235));
        phoneErrorLabel.setFont(new java.awt.Font("Arial", 0, 12)); // NOI18N
        phoneErrorLabel.setForeground(new java.awt.Color(170, 65, 65));
        phoneErrorLabel.setText("\tPhone number must be 11 digits.");
        phoneErrorLabel.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(255, 235, 235), 5, true));
        phoneErrorLabel.setOpaque(true);
        phoneErrorLabel.setPreferredSize(new java.awt.Dimension(224, 28));
        patientFormPanel.add(phoneErrorLabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(12, 152, -1, -1));

        patientAddressField.setPreferredSize(new java.awt.Dimension(224, 36));
        patientFormPanel.add(patientAddressField, new org.netbeans.lib.awtextra.AbsoluteConstraints(12, 196, -1, -1));

        addressLabel.setFont(new java.awt.Font("Arial", 0, 12)); // NOI18N
        addressLabel.setText("Address");
        addressLabel.setPreferredSize(new java.awt.Dimension(200, 18));
        patientFormPanel.add(addressLabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(12, 180, -1, -1));

        birthDateLabel.setFont(new java.awt.Font("Arial", 0, 12)); // NOI18N
        birthDateLabel.setText("Date of birth ");
        birthDateLabel.setPreferredSize(new java.awt.Dimension(200, 18));
        patientFormPanel.add(birthDateLabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(12, 236, -1, -1));

        emergencyContactLabel.setFont(new java.awt.Font("Arial", 0, 12)); // NOI18N
        emergencyContactLabel.setText("\tEmergency contact");
        emergencyContactLabel.setPreferredSize(new java.awt.Dimension(200, 18));
        patientFormPanel.add(emergencyContactLabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(12, 292, -1, -1));

        patientBirthDateField.setText("mm/dd/yyyy");
        patientBirthDateField.setPreferredSize(new java.awt.Dimension(224, 36));
        patientFormPanel.add(patientBirthDateField, new org.netbeans.lib.awtextra.AbsoluteConstraints(12, 252, -1, -1));

        emergencyContactField.setPreferredSize(new java.awt.Dimension(224, 36));
        patientFormPanel.add(emergencyContactField, new org.netbeans.lib.awtextra.AbsoluteConstraints(12, 308, -1, -1));

        savePatientButton.setBackground(new java.awt.Color(35, 83, 125));
        savePatientButton.setFont(new java.awt.Font("SansSerif", 1, 12)); // NOI18N
        savePatientButton.setForeground(new java.awt.Color(255, 255, 255));
        savePatientButton.setText("\tSave patient");
        savePatientButton.setFocusable(false);
        savePatientButton.setPreferredSize(new java.awt.Dimension(110, 40));
        savePatientButton.addActionListener(this::savePatientButtonActionPerformed);
        patientFormPanel.add(savePatientButton, new org.netbeans.lib.awtextra.AbsoluteConstraints(12, 354, -1, -1));

        clearPatientFormButton.setFont(new java.awt.Font("SansSerif", 0, 12)); // NOI18N
        clearPatientFormButton.setForeground(new java.awt.Color(35, 55, 75));
        clearPatientFormButton.setText("Clear");
        clearPatientFormButton.setPreferredSize(new java.awt.Dimension(90, 40));
        clearPatientFormButton.addActionListener(this::clearPatientFormButtonActionPerformed);
        patientFormPanel.add(clearPatientFormButton, new org.netbeans.lib.awtextra.AbsoluteConstraints(122, 354, -1, -1));

        add(patientFormPanel, new org.netbeans.lib.awtextra.AbsoluteConstraints(529, 60, -1, -1));
    }// </editor-fold>//GEN-END:initComponents

    private void patientAppointmentsButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_patientAppointmentsButtonActionPerformed
        // TODO add your handling code here:
        showPatientAction("Appointments");
    }//GEN-LAST:event_patientAppointmentsButtonActionPerformed

    private void medicalHistoryButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_medicalHistoryButtonActionPerformed
        // TODO add your handling code here:
        showPatientAction("Medical History");
    }//GEN-LAST:event_medicalHistoryButtonActionPerformed

    private void newPatientButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_newPatientButtonActionPerformed
        // TODO add your handling code here:
        clearForm();
    }//GEN-LAST:event_newPatientButtonActionPerformed

    private void clearPatientFormButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_clearPatientFormButtonActionPerformed
        // TODO add your handling code here:
        clearForm();
    }//GEN-LAST:event_clearPatientFormButtonActionPerformed

    private void savePatientButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_savePatientButtonActionPerformed
        // TODO add your handling code here:
        savePatient();
    }//GEN-LAST:event_savePatientButtonActionPerformed

    private void patientInvoicesButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_patientInvoicesButtonActionPerformed
        // TODO add your handling code here:
        showPatientAction("Invoices");
    }//GEN-LAST:event_patientInvoicesButtonActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel addressLabel;
    private javax.swing.JLabel birthDateLabel;
    private javax.swing.JButton clearPatientFormButton;
    private javax.swing.JLabel directoryTitleLabel;
    private javax.swing.JTextField emergencyContactField;
    private javax.swing.JLabel emergencyContactLabel;
    private javax.swing.JButton medicalHistoryButton;
    private javax.swing.JLabel nameLabel;
    private javax.swing.JButton newPatientButton;
    private javax.swing.JTextField patientAddressField;
    private javax.swing.JButton patientAppointmentsButton;
    private javax.swing.JTextField patientBirthDateField;
    private javax.swing.JPanel patientDirectoryPanel;
    private javax.swing.JPanel patientFormPanel;
    private javax.swing.JLabel patientFormTitleLabel;
    private javax.swing.JButton patientInvoicesButton;
    private javax.swing.JTextField patientNameField;
    private javax.swing.JTextField patientPhoneField;
    private javax.swing.JScrollPane patientScrollPane;
    private javax.swing.JTable patientsTable;
    private javax.swing.JLabel patientsTitleLabel;
    private javax.swing.JLabel phoneErrorLabel;
    private javax.swing.JLabel phoneLabel;
    private javax.swing.JButton savePatientButton;
    private javax.swing.JComboBox<String> searchFilterComboBox;
    private javax.swing.JTextField searchPatientField;
    // End of variables declaration//GEN-END:variables
}
