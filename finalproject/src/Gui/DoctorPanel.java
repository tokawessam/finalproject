/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package Gui;

import javax.swing.table.DefaultTableModel;

/**
 *
 * @author moham
 */
public class DoctorPanel extends javax.swing.JPanel {

    private Service.DoctorService doctorService
            = new Service.DoctorService();

    private Service.DepartmentService departmentService
            = new Service.DepartmentService();

    /**
     * Creates new form DoctorPanel
     */
    public DoctorPanel() {
        initComponents();
        doctorsTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                updateToggleDoctorButtonText();
            }
        });

        searchDoctorField.getDocument().addDocumentListener(
                new javax.swing.event.DocumentListener() {
            @Override
            public void insertUpdate(javax.swing.event.DocumentEvent e) {
                searchDoctors();
            }

            @Override
            public void removeUpdate(javax.swing.event.DocumentEvent e) {
                searchDoctors();
            }

            @Override
            public void changedUpdate(javax.swing.event.DocumentEvent e) {
                searchDoctors();
            }
        }
        );

        loadDoctors();
    }

    public void loadDoctors() {

        javax.swing.table.DefaultTableModel model
                = (javax.swing.table.DefaultTableModel) doctorsTable.getModel();

        model.setRowCount(0);

        for (Model.Doctor doctor : doctorService.getAllDoctors()) {

            String departmentName = "Not Assigned";

            if (doctor.getDepartmentId() != null) {

                Model.Department department
                        = departmentService.findDepartmentById(
                                doctor.getDepartmentId()
                        );

                if (department != null) {
                    departmentName = department.getDepartmentName();
                }
            }

            String status = doctor.isActive() ? "Active" : "Inactive";

            model.addRow(new Object[]{
                doctor.getId(),
                doctor.getName(),
                doctor.getPhone(),
                departmentName,
                doctor.getSpecialty(),
                doctor.getConsultationFee(),
                doctor.getAppointmentDuration(),
                status
            });
        }
        updateToggleDoctorButtonText();
    }

    private void updateToggleDoctorButtonText() {

        int selectedRow = doctorsTable.getSelectedRow();

        if (selectedRow == -1) {
            toggleDoctorStatusButton.setText("Select a Doctor");
            toggleDoctorStatusButton.setBackground(
                    new java.awt.Color(85, 100, 115)
            );
            return;
        }

        int modelRow = doctorsTable.convertRowIndexToModel(selectedRow);

        String doctorId = doctorsTable.getModel()
                .getValueAt(modelRow, 0).toString();

        Model.Doctor doctor = doctorService.findDoctorById(doctorId);

        if (doctor != null) {

            if (doctor.isActive()) {

                toggleDoctorStatusButton.setText("Deactivate Doctor");

                // Red button
                toggleDoctorStatusButton.setBackground(
                        new java.awt.Color(190, 55, 55)
                );

            } else {

                toggleDoctorStatusButton.setText("Activate Doctor");

                // Green button
                toggleDoctorStatusButton.setBackground(
                        new java.awt.Color(40, 145, 90)
                );
            }
        }
    }

    private void searchDoctors() {

        String keyword = searchDoctorField.getText().trim().toLowerCase();

        DefaultTableModel model
                = (DefaultTableModel) doctorsTable.getModel();

        model.setRowCount(0);

        for (Model.Doctor doctor : doctorService.getAllDoctors()) {

            String departmentName = "Not Assigned";

            if (doctor.getDepartmentId() != null) {
                Model.Department department
                        = departmentService.findDepartmentById(
                                doctor.getDepartmentId()
                        );

                if (department != null) {
                    departmentName = department.getDepartmentName();
                }
            }

            String status = doctor.isActive() ? "Active" : "Inactive";

            boolean matches
                    = doctor.getId().toLowerCase().contains(keyword)
                    || doctor.getName().toLowerCase().contains(keyword)
                    || doctor.getPhone().toLowerCase().contains(keyword)
                    || departmentName.toLowerCase().contains(keyword)
                    || doctor.getSpecialty().toLowerCase().contains(keyword)
                    || status.toLowerCase().contains(keyword);

            if (matches) {
                model.addRow(new Object[]{
                    doctor.getId(),
                    doctor.getName(),
                    doctor.getPhone(),
                    departmentName,
                    doctor.getSpecialty(),
                    doctor.getConsultationFee(),
                    doctor.getAppointmentDuration(),
                    status
                });
            }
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

        doctorTitleLabel = new javax.swing.JLabel();
        searchDoctorLabel = new javax.swing.JLabel();
        searchDoctorField = new javax.swing.JTextField();
        addDoctorButton = new javax.swing.JButton();
        doctorScrollPane = new javax.swing.JScrollPane();
        jScrollPane1 = new javax.swing.JScrollPane();
        doctorsTable = new javax.swing.JTable();
        editDoctorButton = new javax.swing.JButton();
        toggleDoctorStatusButton = new javax.swing.JButton();
        viewDoctorScheduleButton = new javax.swing.JButton();

        setBackground(new java.awt.Color(245, 248, 252));
        setPreferredSize(new java.awt.Dimension(970, 675));
        setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        doctorTitleLabel.setFont(new java.awt.Font("Arial", 1, 28)); // NOI18N
        doctorTitleLabel.setForeground(new java.awt.Color(25, 55, 85));
        doctorTitleLabel.setText("Doctor Management ");
        doctorTitleLabel.setPreferredSize(new java.awt.Dimension(600, 45));
        add(doctorTitleLabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(25, 20, -1, -1));

        searchDoctorLabel.setFont(new java.awt.Font("Arial", 1, 13)); // NOI18N
        searchDoctorLabel.setForeground(new java.awt.Color(65, 80, 100));
        searchDoctorLabel.setText("Search Doctors ");
        searchDoctorLabel.setPreferredSize(new java.awt.Dimension(250, 20));
        add(searchDoctorLabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(25, 70, -1, -1));

        searchDoctorField.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        searchDoctorField.setForeground(new java.awt.Color(45, 55, 70));
        searchDoctorField.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(210, 220, 230)));
        searchDoctorField.setPreferredSize(new java.awt.Dimension(350, 40));
        add(searchDoctorField, new org.netbeans.lib.awtextra.AbsoluteConstraints(25, 95, -1, -1));

        addDoctorButton.setBackground(new java.awt.Color(25, 55, 85));
        addDoctorButton.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        addDoctorButton.setForeground(new java.awt.Color(255, 255, 255));
        addDoctorButton.setText("\t+ Add Doctor");
        addDoctorButton.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 1, 1, 1));
        addDoctorButton.setOpaque(true);
        addDoctorButton.setPreferredSize(new java.awt.Dimension(185, 40));
        addDoctorButton.addActionListener(this::addDoctorButtonActionPerformed);
        add(addDoctorButton, new org.netbeans.lib.awtextra.AbsoluteConstraints(760, 95, -1, -1));

        doctorScrollPane.setBackground(new java.awt.Color(255, 255, 255));
        doctorScrollPane.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(210, 220, 230)));
        doctorScrollPane.setPreferredSize(new java.awt.Dimension(920, 380));

        doctorsTable.setFont(new java.awt.Font("Arial", 0, 13)); // NOI18N
        doctorsTable.setForeground(new java.awt.Color(45, 55, 70));
        doctorsTable.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null}
            },
            new String [] {
                "Doctor ID	", "Name", "Phone", "Department	", "Specialty", "Fee	", "Duration (min)	", "Status	"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.Double.class, java.lang.Integer.class, java.lang.String.class
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }
        });
        doctorsTable.setAutoResizeMode(javax.swing.JTable.AUTO_RESIZE_ALL_COLUMNS);
        doctorsTable.setRowHeight(30);
        doctorsTable.setSelectionBackground(new java.awt.Color(220, 232, 245));
        doctorsTable.setSelectionForeground(new java.awt.Color(25, 55, 85));
        jScrollPane1.setViewportView(doctorsTable);

        doctorScrollPane.setViewportView(jScrollPane1);

        add(doctorScrollPane, new org.netbeans.lib.awtextra.AbsoluteConstraints(25, 165, -1, -1));

        editDoctorButton.setBackground(new java.awt.Color(25, 55, 85));
        editDoctorButton.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        editDoctorButton.setForeground(new java.awt.Color(255, 255, 255));
        editDoctorButton.setText("Edit Doctor ");
        editDoctorButton.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 1, 1, 1));
        editDoctorButton.setFocusable(false);
        editDoctorButton.setOpaque(true);
        editDoctorButton.setPreferredSize(new java.awt.Dimension(185, 42));
        editDoctorButton.addActionListener(this::editDoctorButtonActionPerformed);
        add(editDoctorButton, new org.netbeans.lib.awtextra.AbsoluteConstraints(25, 575, -1, -1));

        toggleDoctorStatusButton.setBackground(new java.awt.Color(85, 100, 155));
        toggleDoctorStatusButton.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        toggleDoctorStatusButton.setForeground(new java.awt.Color(255, 255, 255));
        toggleDoctorStatusButton.setText("Deactivate Doctor ");
        toggleDoctorStatusButton.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 1, 1, 1));
        toggleDoctorStatusButton.setFocusable(false);
        toggleDoctorStatusButton.setOpaque(true);
        toggleDoctorStatusButton.setPreferredSize(new java.awt.Dimension(210, 42));
        toggleDoctorStatusButton.addActionListener(this::toggleDoctorStatusButtonActionPerformed);
        add(toggleDoctorStatusButton, new org.netbeans.lib.awtextra.AbsoluteConstraints(220, 575, -1, -1));

        viewDoctorScheduleButton.setBackground(new java.awt.Color(85, 100, 155));
        viewDoctorScheduleButton.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        viewDoctorScheduleButton.setForeground(new java.awt.Color(255, 255, 255));
        viewDoctorScheduleButton.setText("View Schedule");
        viewDoctorScheduleButton.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 1, 1, 1));
        viewDoctorScheduleButton.setFocusable(false);
        viewDoctorScheduleButton.setOpaque(true);
        viewDoctorScheduleButton.setPreferredSize(new java.awt.Dimension(200, 42));
        viewDoctorScheduleButton.addActionListener(this::viewDoctorScheduleButtonActionPerformed);
        add(viewDoctorScheduleButton, new org.netbeans.lib.awtextra.AbsoluteConstraints(445, 575, -1, -1));
    }// </editor-fold>//GEN-END:initComponents

    private void addDoctorButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_addDoctorButtonActionPerformed
        // TODO add your handling code here:

        javax.swing.JDialog dialog = new javax.swing.JDialog(
                javax.swing.SwingUtilities.getWindowAncestor(this),
                "Add New Doctor",
                java.awt.Dialog.ModalityType.APPLICATION_MODAL
        );

        AddDoctorForm form = new AddDoctorForm();

        form.setDialog(dialog);
        form.setDoctorPanel(this);

        dialog.setContentPane(form);
        dialog.pack();
        dialog.setResizable(false);
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);

    }//GEN-LAST:event_addDoctorButtonActionPerformed

    private void editDoctorButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_editDoctorButtonActionPerformed
        // TODO add your handling code here:
        int selectedRow = doctorsTable.getSelectedRow();

        if (selectedRow == -1) {
            javax.swing.JOptionPane.showMessageDialog(
                    this,
                    "Please select a doctor to edit."
            );
            return;
        }

        int modelRow = doctorsTable.convertRowIndexToModel(selectedRow);

        String doctorId = doctorsTable.getModel()
                .getValueAt(modelRow, 0).toString();

        Model.Doctor doctor = doctorService.findDoctorById(doctorId);

        if (doctor == null) {
            javax.swing.JOptionPane.showMessageDialog(
                    this,
                    "Doctor not found."
            );
            return;
        }

        javax.swing.JDialog editDialog = new javax.swing.JDialog(
                javax.swing.SwingUtilities.getWindowAncestor(this),
                "Edit Doctor",
                java.awt.Dialog.ModalityType.APPLICATION_MODAL
        );

        EditDoctorForm form = new EditDoctorForm();

        form.setDialog(editDialog);
        form.setDoctorPanel(this);
        form.setSelectedDoctor(doctorId);

        editDialog.setContentPane(form);
        editDialog.pack();
        editDialog.setResizable(false);
        editDialog.setLocationRelativeTo(this);
        editDialog.setVisible(true);
    }//GEN-LAST:event_editDoctorButtonActionPerformed

    private void toggleDoctorStatusButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_toggleDoctorStatusButtonActionPerformed
        // TODO add your handling code here:
        int selectedRow = doctorsTable.getSelectedRow();

        if (selectedRow == -1) {
            javax.swing.JOptionPane.showMessageDialog(
                    this,
                    "Please select a doctor first."
            );
            return;
        }

        int modelRow = doctorsTable.convertRowIndexToModel(selectedRow);

        String doctorId = doctorsTable.getModel()
                .getValueAt(modelRow, 0).toString();

        Model.Doctor doctor = doctorService.findDoctorById(doctorId);

        if (doctor == null) {
            javax.swing.JOptionPane.showMessageDialog(
                    this,
                    "Doctor not found."
            );
            return;
        }

        String action = doctor.isActive() ? "deactivate" : "activate";

        int confirm = javax.swing.JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to " + action + " Dr. "
                + doctor.getName() + "?",
                "Confirm Doctor Status",
                javax.swing.JOptionPane.YES_NO_OPTION
        );

        if (confirm != javax.swing.JOptionPane.YES_OPTION) {
            return;
        }

        boolean success;

        if (doctor.isActive()) {
            success = doctorService.deactivateDoctor(doctorId);
        } else {
            success = doctorService.activateDoctor(doctorId);
        }

        if (success) {
            loadDoctors();

            javax.swing.JOptionPane.showMessageDialog(
                    this,
                    "Doctor " + action + "d successfully!"
            );
        } else {
            javax.swing.JOptionPane.showMessageDialog(
                    this,
                    "Could not update doctor status."
            );
        }
    }//GEN-LAST:event_toggleDoctorStatusButtonActionPerformed

    private void viewDoctorScheduleButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_viewDoctorScheduleButtonActionPerformed
        // TODO add your handling code here:
        javax.swing.JDialog scheduleDialog = new javax.swing.JDialog(
                javax.swing.SwingUtilities.getWindowAncestor(this),
                "Doctor Schedule Management",
                java.awt.Dialog.ModalityType.APPLICATION_MODAL
        );

        DoctorSchedulePanel schedulePanel = new DoctorSchedulePanel();

        scheduleDialog.setContentPane(schedulePanel);
        scheduleDialog.setSize(1000, 730);
        scheduleDialog.setLocationRelativeTo(this);
        scheduleDialog.setResizable(false);
        scheduleDialog.setVisible(true);
    }//GEN-LAST:event_viewDoctorScheduleButtonActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton addDoctorButton;
    private javax.swing.JScrollPane doctorScrollPane;
    private javax.swing.JLabel doctorTitleLabel;
    private javax.swing.JTable doctorsTable;
    private javax.swing.JButton editDoctorButton;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTextField searchDoctorField;
    private javax.swing.JLabel searchDoctorLabel;
    private javax.swing.JButton toggleDoctorStatusButton;
    private javax.swing.JButton viewDoctorScheduleButton;
    // End of variables declaration//GEN-END:variables
}
