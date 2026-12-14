/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package Gui;

/**
 *
 * @author moham
 */
public class DepartmentPanel extends javax.swing.JPanel {

    /**
     * Creates new form DepartmentPanel
     */
    public DepartmentPanel() {
        initComponents();
        loadDepartments();

        searchDepartmentField.getDocument().addDocumentListener(
                new javax.swing.event.DocumentListener() {

            @Override
            public void insertUpdate(javax.swing.event.DocumentEvent e) {
                searchDepartments();
            }

            @Override
            public void removeUpdate(javax.swing.event.DocumentEvent e) {
                searchDepartments();
            }

            @Override
            public void changedUpdate(javax.swing.event.DocumentEvent e) {
                searchDepartments();
            }
        }
        );
    }
    private Service.DepartmentService departmentService
            = new Service.DepartmentService();

    private void openAddDepartmentDialog() {

        java.awt.Window owner
                = javax.swing.SwingUtilities.getWindowAncestor(this);

        javax.swing.JDialog dialog = new javax.swing.JDialog(
                owner,
                "Add New Department",
                java.awt.Dialog.ModalityType.APPLICATION_MODAL
        );

        AddDepartmentForm form = new AddDepartmentForm();
        form.setDepartmentPanel(this);

        // IMPORTANT: Connect the form to its dialog
        form.setDialog(dialog);

        dialog.setContentPane(form);
        dialog.pack();
        dialog.setResizable(false);
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private void openEditDepartmentDialog() {

        int selectedRow = departmentsTable.getSelectedRow();

        // Check whether a department is selected
        if (selectedRow == -1) {
            javax.swing.JOptionPane.showMessageDialog(
                    this,
                    "Please select a department to edit.",
                    "No Department Selected",
                    javax.swing.JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        // Get the selected department ID
        String departmentId = departmentsTable
                .getValueAt(selectedRow, 0).toString();

        // Find the department in the backend
        Model.Department department
                = departmentService.findDepartmentById(departmentId);

        if (department == null) {
            javax.swing.JOptionPane.showMessageDialog(
                    this,
                    "Department not found.",
                    "Error",
                    javax.swing.JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        // Create the dialog
        java.awt.Window owner
                = javax.swing.SwingUtilities.getWindowAncestor(this);

        javax.swing.JDialog dialog = new javax.swing.JDialog(
                owner,
                "Edit Department",
                java.awt.Dialog.ModalityType.APPLICATION_MODAL
        );

        // Create and configure the form
        EditDepartmentForm form = new EditDepartmentForm();

        form.setDialog(dialog);
        form.setDepartmentPanel(this);
        form.setDepartment(department);

        dialog.setContentPane(form);
        dialog.pack();
        dialog.setResizable(false);
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    public void loadDepartments() {

        javax.swing.table.DefaultTableModel model
                = (javax.swing.table.DefaultTableModel) departmentsTable.getModel();

        model.setRowCount(0);

        for (Model.Department department : departmentService.getAllDepartments()) {

            String status = department.isActive() ? "Active" : "Inactive";

            model.addRow(new Object[]{
                department.getDepartmentId(),
                department.getDepartmentName(),
                department.getDescription(),
                status
            });
        }
    }

    private void searchDepartments() {

        String searchText
                = searchDepartmentField.getText().trim().toLowerCase();

        javax.swing.table.DefaultTableModel model
                = (javax.swing.table.DefaultTableModel) departmentsTable.getModel();

        model.setRowCount(0);

        for (Model.Department department : departmentService.getAllDepartments()) {

            String id = department.getDepartmentId().toLowerCase();
            String name = department.getDepartmentName().toLowerCase();

            String description = department.getDescription() == null
                    ? ""
                    : department.getDescription().toLowerCase();

            String status = department.isActive() ? "Active" : "Inactive";

            if (id.contains(searchText)
                    || name.contains(searchText)
                    || description.contains(searchText)
                    || status.toLowerCase().contains(searchText)) {

                model.addRow(new Object[]{
                    department.getDepartmentId(),
                    department.getDepartmentName(),
                    department.getDescription(),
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

        departmentTitleLabel = new javax.swing.JLabel();
        searchDepartmentField = new javax.swing.JTextField();
        searchLabel = new javax.swing.JLabel();
        addDepartmentButton = new javax.swing.JButton();
        jScrollPane2 = new javax.swing.JScrollPane();
        departmentsTable = new javax.swing.JTable();
        editDepartmentButton = new javax.swing.JButton();
        toggleDepartmentStatusButton = new javax.swing.JButton();

        setBackground(new java.awt.Color(245, 248, 252));
        setPreferredSize(new java.awt.Dimension(970, 675));
        setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        departmentTitleLabel.setFont(new java.awt.Font("Arial", 1, 28)); // NOI18N
        departmentTitleLabel.setForeground(new java.awt.Color(25, 55, 85));
        departmentTitleLabel.setText("\tDepartment Management");
        departmentTitleLabel.setPreferredSize(new java.awt.Dimension(600, 45));
        add(departmentTitleLabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(25, 20, -1, -1));

        searchDepartmentField.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        searchDepartmentField.setPreferredSize(new java.awt.Dimension(350, 40));
        add(searchDepartmentField, new org.netbeans.lib.awtextra.AbsoluteConstraints(25, 95, -1, -1));

        searchLabel.setFont(new java.awt.Font("Arial", 1, 13)); // NOI18N
        searchLabel.setForeground(new java.awt.Color(90, 100, 110));
        searchLabel.setText("Search Departments");
        searchLabel.setPreferredSize(new java.awt.Dimension(250, 20));
        add(searchLabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(25, 70, -1, -1));

        addDepartmentButton.setBackground(new java.awt.Color(25, 55, 85));
        addDepartmentButton.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        addDepartmentButton.setForeground(new java.awt.Color(255, 255, 255));
        addDepartmentButton.setText("\t+ Add Department");
        addDepartmentButton.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 1, 1, 1));
        addDepartmentButton.setFocusable(false);
        addDepartmentButton.setPreferredSize(new java.awt.Dimension(185, 40));
        addDepartmentButton.addActionListener(this::addDepartmentButtonActionPerformed);
        add(addDepartmentButton, new org.netbeans.lib.awtextra.AbsoluteConstraints(760, 95, -1, -1));

        jScrollPane2.setPreferredSize(new java.awt.Dimension(920, 380));

        departmentsTable.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        departmentsTable.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Department ID", "	Department Name", "Description", "Status"
            }
        ));
        departmentsTable.setGridColor(new java.awt.Color(220, 225, 230));
        departmentsTable.setRowHeight(32);
        departmentsTable.setSelectionBackground(new java.awt.Color(220, 225, 248));
        departmentsTable.setShowGrid(true);
        jScrollPane2.setViewportView(departmentsTable);

        add(jScrollPane2, new org.netbeans.lib.awtextra.AbsoluteConstraints(25, 165, -1, -1));

        editDepartmentButton.setBackground(new java.awt.Color(25, 55, 85));
        editDepartmentButton.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        editDepartmentButton.setForeground(new java.awt.Color(255, 255, 255));
        editDepartmentButton.setText("Edit Department");
        editDepartmentButton.setPreferredSize(new java.awt.Dimension(180, 42));
        editDepartmentButton.addActionListener(this::editDepartmentButtonActionPerformed);
        add(editDepartmentButton, new org.netbeans.lib.awtextra.AbsoluteConstraints(25, 575, -1, -1));

        toggleDepartmentStatusButton.setBackground(new java.awt.Color(190, 65, 65));
        toggleDepartmentStatusButton.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        toggleDepartmentStatusButton.setForeground(new java.awt.Color(255, 255, 255));
        toggleDepartmentStatusButton.setText("\tDeactivate Department");
        toggleDepartmentStatusButton.setPreferredSize(new java.awt.Dimension(210, 42));
        toggleDepartmentStatusButton.addActionListener(this::toggleDepartmentStatusButtonActionPerformed);
        add(toggleDepartmentStatusButton, new org.netbeans.lib.awtextra.AbsoluteConstraints(220, 575, -1, -1));
    }// </editor-fold>//GEN-END:initComponents

    private void addDepartmentButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_addDepartmentButtonActionPerformed
        // TODO add your handling code here:
        openAddDepartmentDialog();
    }//GEN-LAST:event_addDepartmentButtonActionPerformed

    private void editDepartmentButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_editDepartmentButtonActionPerformed
        // TODO add your handling code here:
        openEditDepartmentDialog();
    }//GEN-LAST:event_editDepartmentButtonActionPerformed

    private void toggleDepartmentStatusButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_toggleDepartmentStatusButtonActionPerformed
        // TODO add your handling code here
        int selectedRow = departmentsTable.getSelectedRow();

        // Check whether a department is selected
        if (selectedRow == -1) {
            javax.swing.JOptionPane.showMessageDialog(
                    this,
                    "Please select a department first.",
                    "No Department Selected",
                    javax.swing.JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        // Get department ID
        String departmentId
                = departmentsTable.getValueAt(selectedRow, 0).toString();

        // Toggle status
        boolean updated
                = departmentService.toggleDepartmentStatus(departmentId);

        if (updated) {

            // Refresh table
            loadDepartments();

            // Get updated department status
            Model.Department department
                    = departmentService.findDepartmentById(departmentId);

            toggleDepartmentStatusButton.setText(
                    department.isActive()
                    ? "Deactivate Department"
                    : "Activate Department"
            );

        } else {
            javax.swing.JOptionPane.showMessageDialog(
                    this,
                    "Could not update department status.",
                    "Error",
                    javax.swing.JOptionPane.ERROR_MESSAGE
            );
        }

    }//GEN-LAST:event_toggleDepartmentStatusButtonActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton addDepartmentButton;
    private javax.swing.JLabel departmentTitleLabel;
    private javax.swing.JTable departmentsTable;
    private javax.swing.JButton editDepartmentButton;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JTextField searchDepartmentField;
    private javax.swing.JLabel searchLabel;
    private javax.swing.JButton toggleDepartmentStatusButton;
    // End of variables declaration//GEN-END:variables
}
