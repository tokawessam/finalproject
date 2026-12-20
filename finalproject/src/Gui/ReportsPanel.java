/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package Gui;

import Model.*;
import java.util.List;
import java.util.ArrayList;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import javax.swing.table.DefaultTableModel;
import javax.swing.JOptionPane;
import javax.swing.JFileChooser;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;

/**
 *
 * @author moham
 */
public class ReportsPanel extends javax.swing.JPanel {

    private Service.PatientService patientService
            = new Service.PatientService();

    private Service.AppointmentService appointmentService
            = new Service.AppointmentService();

    private Service.InvoiceService invoiceService
            = new Service.InvoiceService();

    private Service.PaymentService paymentService
            = new Service.PaymentService();

    private Service.PharmacyService pharmacyService
            = new Service.PharmacyService();

    /**
     * Creates new form ReportsPanel
     */
    public ReportsPanel() {
        initComponents();

        setupReportTable();
        loadSummaryCards();
    }

    private void setupReportTable() {

        DefaultTableModel model = new DefaultTableModel(
                new Object[][]{},
                new String[]{
                    "ID",
                    "Name / Description",
                    "Category",
                    "Date",
                    "Status",
                    "Amount"
                }
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        reportTable.setModel(model);
    }

    private void loadSummaryCards() {

        // Total registered patients
        int totalPatients = patientService.getAllPatients().size();

        // Total appointments
        int totalAppointments = appointmentService.getAllAppointments().size();

        // Total revenue from recorded payments
        double totalRevenue = 0;

        for (PaymentModel payment : paymentService.getAllPayments()) {
            totalRevenue += payment.getAmount();
        }

        // Total outstanding invoice balances
        double pendingPayments = 0;

        for (Invoice invoice : invoiceService.getAllInvoices()) {
            pendingPayments += invoice.getRemainingBalance();
        }

        // Update dashboard cards
        patientsValueLabel.setText(String.valueOf(totalPatients));

        appointmentsValueLabel.setText(
                String.valueOf(totalAppointments)
        );

        revenueValueLabel.setText(
                String.format(java.util.Locale.US, "EGP %.2f", totalRevenue)
        );

        pendingValueLabel.setText(
                String.format(java.util.Locale.US, "EGP %.2f", pendingPayments)
        );
    }

    private void generateReport() {

        try {

            // Read selected report type
            String reportType
                    = reportTypeComboBox.getSelectedItem().toString();

            // Read date filters
            LocalDate startDate = null;
            LocalDate endDate = null;

            if (!startDateField.getText().trim().isEmpty()
                    && !startDateField.getText().equals("YYYY-MM-DD")) {

                startDate = LocalDate.parse(startDateField.getText().trim());
            }

            if (!endDateField.getText().trim().isEmpty()
                    && !endDateField.getText().equals("YYYY-MM-DD")) {

                endDate = LocalDate.parse(endDateField.getText().trim());
            }

            if (startDate != null && endDate != null
                    && endDate.isBefore(startDate)) {

                JOptionPane.showMessageDialog(
                        this,
                        "The end date cannot be before the start date."
                );
                return;
            }

            DefaultTableModel model
                    = (DefaultTableModel) reportTable.getModel();

            model.setRowCount(0);

            // Patient Report
            if (reportType.equals("All Reports")
                    || reportType.equals("Patient Report")) {

                for (Patient patient : patientService.getAllPatients()) {

                    model.addRow(new Object[]{
                        patient.getId(),
                        patient.getName(),
                        "Patient",
                        "N/A",
                        patient.isActive() ? "Active" : "Inactive",
                        "-"
                    });
                }
            }

            // Appointment Report
            if (reportType.equals("All Reports")
                    || reportType.equals("Appointment Report")) {

                for (Appointment appointment
                        : appointmentService.getAllAppointments()) {

                    LocalDate date
                            = appointment.getDateTime().toLocalDate();

                    if (startDate != null && date.isBefore(startDate)) {
                        continue;
                    }

                    if (endDate != null && date.isAfter(endDate)) {
                        continue;
                    }

                    model.addRow(new Object[]{
                        appointment.getAppointmentId(),
                        appointment.getPatient().getName()
                        + " - Dr. "
                        + appointment.getDoctor().getName(),
                        "Appointment",
                        date.toString(),
                        appointment.getStatus(),
                        "-"
                    });
                }
            }

            // Financial Report
            if (reportType.equals("All Reports")
                    || reportType.equals("Financial Report")) {

                for (Invoice invoice : invoiceService.getAllInvoices()) {

                    LocalDate date = invoice.getInvoiceDate();

                    if (startDate != null && date.isBefore(startDate)) {
                        continue;
                    }

                    if (endDate != null && date.isAfter(endDate)) {
                        continue;
                    }

                    model.addRow(new Object[]{
                        invoice.getInvoiceId(),
                        invoice.getPatient().getName(),
                        "Invoice",
                        date.toString(),
                        invoice.getStatus(),
                        String.format("%.2f", invoice.getTotal())
                    });
                }

                for (PaymentModel payment : paymentService.getAllPayments()) {

                    LocalDate date
                            = payment.getPaymentDate().toLocalDate();

                    if (startDate != null && date.isBefore(startDate)) {
                        continue;
                    }

                    if (endDate != null && date.isAfter(endDate)) {
                        continue;
                    }

                    model.addRow(new Object[]{
                        payment.getPaymentId(),
                        payment.getPaymentMethod(),
                        "Payment",
                        date.toString(),
                        "Recorded",
                        String.format("%.2f", payment.getAmount())
                    });
                }
            }

            // Doctor Report
            if (reportType.equals("All Reports")
                    || reportType.equals("Doctor Report")) {

                Service.DoctorService doctorService
                        = new Service.DoctorService();

                for (Doctor doctor : doctorService.getAllDoctors()) {

                    model.addRow(new Object[]{
                        doctor.getId(),
                        doctor.getName(),
                        doctor.getSpecialty(),
                        "N/A",
                        doctor.isActive() ? "Active" : "Inactive",
                        "-"
                    });
                }
            }

            // Pharmacy Report
            if (reportType.equals("All Reports")
                    || reportType.equals("Pharmacy Report")) {

                for (Medication medication
                        : pharmacyService.getAllMedications()) {

                    model.addRow(new Object[]{
                        medication.getMedicationId(),
                        medication.getName(),
                        "Medication",
                        "N/A",
                        medication.isLowStock()
                        ? "Low Stock" : "Available",
                        medication.getQuantity()
                    });
                }
            }

            tableTitleLabel.setText(
                    "Report Details - " + reportType
            );

            JOptionPane.showMessageDialog(
                    this,
                    "Report generated successfully!"
            );

        } catch (java.time.format.DateTimeParseException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please enter dates in YYYY-MM-DD format."
            );

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Error generating report: " + e.getMessage()
            );
        }
    }

    private void exportReport() {

        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Save Report");
        fileChooser.setSelectedFile(
                new File("Hospital_Report.csv")
        );

        int result = fileChooser.showSaveDialog(this);

        if (result != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File file = fileChooser.getSelectedFile();

        if (!file.getName().toLowerCase().endsWith(".csv")) {
            file = new File(file.getAbsolutePath() + ".csv");
        }

        try (FileWriter writer = new FileWriter(file)) {

            DefaultTableModel model
                    = (DefaultTableModel) reportTable.getModel();

            // Write column headers
            for (int col = 0; col < model.getColumnCount(); col++) {
                writer.append("\"")
                        .append(model.getColumnName(col).replace("\"", "\"\""))
                        .append("\"");

                if (col < model.getColumnCount() - 1) {
                    writer.append(",");
                }
            }

            writer.append("\n");

            // Write table rows
            for (int row = 0; row < model.getRowCount(); row++) {

                for (int col = 0; col < model.getColumnCount(); col++) {

                    Object value = model.getValueAt(row, col);

                    String text = value == null ? "" : value.toString();

                    writer.append("\"")
                            .append(text.replace("\"", "\"\""))
                            .append("\"");

                    if (col < model.getColumnCount() - 1) {
                        writer.append(",");
                    }
                }

                writer.append("\n");
            }

            JOptionPane.showMessageDialog(
                    this,
                    "Report exported successfully!"
            );

        } catch (IOException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Error exporting report: " + e.getMessage()
            );
        }
    }

    private void refreshReports() {

        // Update summary cards
        loadSummaryCards();

        // Clear the report table
        DefaultTableModel model
                = (DefaultTableModel) reportTable.getModel();

        model.setRowCount(0);

        // Reset report title
        tableTitleLabel.setText("Report Details");

        // Clear date filters
        startDateField.setText("");
        endDateField.setText("");

        // Reset report type
        reportTypeComboBox.setSelectedIndex(0);

        JOptionPane.showMessageDialog(
                this,
                "Reports refreshed successfully!"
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

        titleLabel = new javax.swing.JLabel();
        subtitleLabel = new javax.swing.JLabel();
        reportTypeLabel = new javax.swing.JLabel();
        startDateLabel = new javax.swing.JLabel();
        endDateLabel = new javax.swing.JLabel();
        tableTitleLabel = new javax.swing.JLabel();
        reportTypeComboBox = new javax.swing.JComboBox<>();
        startDateField = new javax.swing.JTextField();
        endDateField = new javax.swing.JTextField();
        generateReportButton = new javax.swing.JButton();
        exportReportButton = new javax.swing.JButton();
        refreshButton = new javax.swing.JButton();
        patientsCard = new javax.swing.JPanel();
        patientsCardTitle = new javax.swing.JLabel();
        patientsValueLabel = new javax.swing.JLabel();
        appointmentsCard = new javax.swing.JPanel();
        appointmentsCardTitle = new javax.swing.JLabel();
        appointmentsValueLabel = new javax.swing.JLabel();
        revenueCard = new javax.swing.JPanel();
        revenueCardTitle = new javax.swing.JLabel();
        revenueValueLabel = new javax.swing.JLabel();
        pendingCard = new javax.swing.JPanel();
        pendingCardTitle = new javax.swing.JLabel();
        pendingValueLabel = new javax.swing.JLabel();
        reportScrollPane = new javax.swing.JScrollPane();
        reportTable = new javax.swing.JTable();
        backButton = new javax.swing.JButton();

        setBackground(new java.awt.Color(245, 248, 252));
        setPreferredSize(new java.awt.Dimension(970, 675));
        setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        titleLabel.setFont(new java.awt.Font("Arial", 0, 26)); // NOI18N
        titleLabel.setForeground(new java.awt.Color(25, 55, 85));
        titleLabel.setText("Hospital Reports");
        titleLabel.setPreferredSize(new java.awt.Dimension(500, 40));
        add(titleLabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 20, -1, -1));

        subtitleLabel.setFont(new java.awt.Font("Arial", 0, 13)); // NOI18N
        subtitleLabel.setForeground(new java.awt.Color(100, 115, 135));
        subtitleLabel.setText("View hospital performance and generate reports");
        subtitleLabel.setPreferredSize(new java.awt.Dimension(600, 25));
        add(subtitleLabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 62, -1, -1));

        reportTypeLabel.setFont(new java.awt.Font("Arial", 0, 13)); // NOI18N
        reportTypeLabel.setForeground(new java.awt.Color(60, 70, 85));
        reportTypeLabel.setText("Report Type:\t");
        reportTypeLabel.setPreferredSize(new java.awt.Dimension(100, 30));
        add(reportTypeLabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 110, -1, -1));

        startDateLabel.setFont(new java.awt.Font("Arial", 0, 13)); // NOI18N
        startDateLabel.setForeground(new java.awt.Color(60, 70, 85));
        startDateLabel.setText("From Date:");
        startDateLabel.setPreferredSize(new java.awt.Dimension(90, 30));
        add(startDateLabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(345, 110, -1, -1));

        endDateLabel.setFont(new java.awt.Font("Arial", 0, 13)); // NOI18N
        endDateLabel.setForeground(new java.awt.Color(60, 70, 85));
        endDateLabel.setText("To Date:\t");
        endDateLabel.setPreferredSize(new java.awt.Dimension(75, 30));
        add(endDateLabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(590, 110, -1, -1));

        tableTitleLabel.setFont(new java.awt.Font("Arial", 0, 13)); // NOI18N
        tableTitleLabel.setForeground(new java.awt.Color(60, 70, 85));
        tableTitleLabel.setText("Report Details\t");
        tableTitleLabel.setPreferredSize(new java.awt.Dimension(400, 30));
        add(tableTitleLabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 355, -1, -1));

        reportTypeComboBox.setFont(new java.awt.Font("Arial", 0, 12)); // NOI18N
        reportTypeComboBox.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "All Reports", "Patient Report", "Appointment Report", "Financial Report", "Doctor Report", "Pharmacy Report" }));
        reportTypeComboBox.setPreferredSize(new java.awt.Dimension(190, 32));
        add(reportTypeComboBox, new org.netbeans.lib.awtextra.AbsoluteConstraints(135, 110, -1, -1));

        startDateField.setFont(new java.awt.Font("Arial", 0, 12)); // NOI18N
        startDateField.setText("YYYY-MM-DD");
        startDateField.setPreferredSize(new java.awt.Dimension(140, 32));
        add(startDateField, new org.netbeans.lib.awtextra.AbsoluteConstraints(435, 110, -1, -1));

        endDateField.setFont(new java.awt.Font("Arial", 0, 12)); // NOI18N
        endDateField.setText("YYYY-MM-DD");
        endDateField.setPreferredSize(new java.awt.Dimension(140, 32));
        add(endDateField, new org.netbeans.lib.awtextra.AbsoluteConstraints(665, 110, -1, -1));

        generateReportButton.setBackground(new java.awt.Color(25, 55, 85));
        generateReportButton.setFont(new java.awt.Font("Arial", 1, 13)); // NOI18N
        generateReportButton.setForeground(new java.awt.Color(255, 255, 255));
        generateReportButton.setText("Generate Report");
        generateReportButton.setPreferredSize(new java.awt.Dimension(170, 40));
        generateReportButton.addActionListener(this::generateReportButtonActionPerformed);
        add(generateReportButton, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 160, -1, -1));

        exportReportButton.setBackground(new java.awt.Color(40, 145, 90));
        exportReportButton.setFont(new java.awt.Font("Arial", 1, 13)); // NOI18N
        exportReportButton.setForeground(new java.awt.Color(255, 255, 255));
        exportReportButton.setText("Export Report\t");
        exportReportButton.setPreferredSize(new java.awt.Dimension(150, 40));
        exportReportButton.addActionListener(this::exportReportButtonActionPerformed);
        add(exportReportButton, new org.netbeans.lib.awtextra.AbsoluteConstraints(215, 160, -1, -1));

        refreshButton.setBackground(new java.awt.Color(100, 115, 135));
        refreshButton.setFont(new java.awt.Font("Arial", 1, 13)); // NOI18N
        refreshButton.setForeground(new java.awt.Color(255, 255, 255));
        refreshButton.setText("Refresh");
        refreshButton.setPreferredSize(new java.awt.Dimension(120, 40));
        refreshButton.addActionListener(this::refreshButtonActionPerformed);
        add(refreshButton, new org.netbeans.lib.awtextra.AbsoluteConstraints(380, 160, -1, -1));

        patientsCard.setBackground(new java.awt.Color(255, 255, 255));
        patientsCard.setPreferredSize(new java.awt.Dimension(215, 105));
        patientsCard.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        patientsCardTitle.setFont(new java.awt.Font("Arial", 1, 13)); // NOI18N
        patientsCardTitle.setForeground(new java.awt.Color(100, 115, 135));
        patientsCardTitle.setText("Total Patients\t");
        patientsCardTitle.setPreferredSize(new java.awt.Dimension(185, 25));
        patientsCard.add(patientsCardTitle, new org.netbeans.lib.awtextra.AbsoluteConstraints(15, 15, -1, -1));

        patientsValueLabel.setFont(new java.awt.Font("Arial", 1, 22)); // NOI18N
        patientsValueLabel.setForeground(new java.awt.Color(22, 55, 85));
        patientsValueLabel.setText("0");
        patientsValueLabel.setPreferredSize(new java.awt.Dimension(485, 40));
        patientsCard.add(patientsValueLabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(15, 48, -1, -1));

        add(patientsCard, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 225, -1, -1));

        appointmentsCard.setBackground(new java.awt.Color(255, 255, 255));
        appointmentsCard.setPreferredSize(new java.awt.Dimension(215, 105));
        appointmentsCard.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        appointmentsCardTitle.setFont(new java.awt.Font("Arial", 1, 13)); // NOI18N
        appointmentsCardTitle.setForeground(new java.awt.Color(100, 115, 135));
        appointmentsCardTitle.setText("Total Appointments");
        appointmentsCardTitle.setPreferredSize(new java.awt.Dimension(185, 25));
        appointmentsCard.add(appointmentsCardTitle, new org.netbeans.lib.awtextra.AbsoluteConstraints(15, 15, -1, -1));

        appointmentsValueLabel.setFont(new java.awt.Font("Arial", 1, 22)); // NOI18N
        appointmentsValueLabel.setForeground(new java.awt.Color(22, 55, 85));
        appointmentsValueLabel.setText("0");
        appointmentsValueLabel.setPreferredSize(new java.awt.Dimension(185, 40));
        appointmentsCard.add(appointmentsValueLabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(15, 48, -1, -1));

        add(appointmentsCard, new org.netbeans.lib.awtextra.AbsoluteConstraints(265, 225, -1, -1));

        revenueCard.setBackground(new java.awt.Color(255, 255, 255));
        revenueCard.setPreferredSize(new java.awt.Dimension(215, 105));
        revenueCard.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        revenueCardTitle.setFont(new java.awt.Font("Arial", 1, 13)); // NOI18N
        revenueCardTitle.setForeground(new java.awt.Color(100, 115, 135));
        revenueCardTitle.setText("Total Revenue");
        revenueCardTitle.setPreferredSize(new java.awt.Dimension(185, 25));
        revenueCard.add(revenueCardTitle, new org.netbeans.lib.awtextra.AbsoluteConstraints(15, 15, -1, -1));

        revenueValueLabel.setFont(new java.awt.Font("Arial", 1, 22)); // NOI18N
        revenueValueLabel.setForeground(new java.awt.Color(22, 55, 85));
        revenueValueLabel.setText("EGP 0.00");
        revenueValueLabel.setPreferredSize(new java.awt.Dimension(185, 40));
        revenueCard.add(revenueValueLabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(15, 48, -1, -1));

        add(revenueCard, new org.netbeans.lib.awtextra.AbsoluteConstraints(500, 225, -1, -1));

        pendingCard.setBackground(new java.awt.Color(255, 255, 255));
        pendingCard.setPreferredSize(new java.awt.Dimension(205, 105));
        pendingCard.setRequestFocusEnabled(false);
        pendingCard.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        pendingCardTitle.setFont(new java.awt.Font("Arial", 1, 13)); // NOI18N
        pendingCardTitle.setForeground(new java.awt.Color(100, 115, 135));
        pendingCardTitle.setText("Pending Payments");
        pendingCardTitle.setPreferredSize(new java.awt.Dimension(185, 25));
        pendingCard.add(pendingCardTitle, new org.netbeans.lib.awtextra.AbsoluteConstraints(15, 15, -1, -1));

        pendingValueLabel.setFont(new java.awt.Font("Arial", 1, 22)); // NOI18N
        pendingValueLabel.setForeground(new java.awt.Color(22, 55, 85));
        pendingValueLabel.setText("EGP 0.00");
        pendingValueLabel.setPreferredSize(new java.awt.Dimension(185, 40));
        pendingCard.add(pendingValueLabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(15, 48, -1, -1));

        add(pendingCard, new org.netbeans.lib.awtextra.AbsoluteConstraints(735, 225, -1, -1));

        reportScrollPane.setPreferredSize(new java.awt.Dimension(910, 195));

        reportTable.setFont(new java.awt.Font("Arial", 0, 13)); // NOI18N
        reportTable.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null}
            },
            new String [] {
                "ID", "Name / Description", "Category", "Date", "Status", "Amount"
            }
        ));
        reportTable.setGridColor(new java.awt.Color(225, 230, 238));
        reportTable.setRowHeight(30);
        reportTable.setSelectionBackground(new java.awt.Color(215, 230, 245));
        reportScrollPane.setViewportView(reportTable);

        add(reportScrollPane, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 395, -1, -1));

        backButton.setBackground(new java.awt.Color(190, 55, 55));
        backButton.setFont(new java.awt.Font("Arial", 1, 13)); // NOI18N
        backButton.setForeground(new java.awt.Color(255, 255, 255));
        backButton.setText("Back");
        backButton.setPreferredSize(new java.awt.Dimension(130, 35));
        backButton.addActionListener(this::backButtonActionPerformed);
        add(backButton, new org.netbeans.lib.awtextra.AbsoluteConstraints(810, 595, -1, -1));
    }// </editor-fold>//GEN-END:initComponents

    private void generateReportButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_generateReportButtonActionPerformed
        // TODO add your handling code here:
        generateReport();
    }//GEN-LAST:event_generateReportButtonActionPerformed

    private void exportReportButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_exportReportButtonActionPerformed
        // TODO add your handling code here:
        exportReport();
    }//GEN-LAST:event_exportReportButtonActionPerformed

    private void refreshButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_refreshButtonActionPerformed
        // TODO add your handling code here:
        refreshReports();
    }//GEN-LAST:event_refreshButtonActionPerformed

    private void backButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_backButtonActionPerformed
        // TODO add your handling code here:
        java.awt.Window window
                = javax.swing.SwingUtilities.getWindowAncestor(this);

        if (window instanceof MainFrame) {
            ((MainFrame) window).showDashboard();
        }
    }//GEN-LAST:event_backButtonActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel appointmentsCard;
    private javax.swing.JLabel appointmentsCardTitle;
    private javax.swing.JLabel appointmentsValueLabel;
    private javax.swing.JButton backButton;
    private javax.swing.JTextField endDateField;
    private javax.swing.JLabel endDateLabel;
    private javax.swing.JButton exportReportButton;
    private javax.swing.JButton generateReportButton;
    private javax.swing.JPanel patientsCard;
    private javax.swing.JLabel patientsCardTitle;
    private javax.swing.JLabel patientsValueLabel;
    private javax.swing.JPanel pendingCard;
    private javax.swing.JLabel pendingCardTitle;
    private javax.swing.JLabel pendingValueLabel;
    private javax.swing.JButton refreshButton;
    private javax.swing.JScrollPane reportScrollPane;
    private javax.swing.JTable reportTable;
    private javax.swing.JComboBox<String> reportTypeComboBox;
    private javax.swing.JLabel reportTypeLabel;
    private javax.swing.JPanel revenueCard;
    private javax.swing.JLabel revenueCardTitle;
    private javax.swing.JLabel revenueValueLabel;
    private javax.swing.JTextField startDateField;
    private javax.swing.JLabel startDateLabel;
    private javax.swing.JLabel subtitleLabel;
    private javax.swing.JLabel tableTitleLabel;
    private javax.swing.JLabel titleLabel;
    // End of variables declaration//GEN-END:variables
}
