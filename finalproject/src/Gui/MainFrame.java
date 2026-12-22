/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package Gui;

/**
 *
 * @author moham
 */
public class MainFrame extends javax.swing.JFrame {

    private Model.User loggedInUser;
    private PatientPanel patientPanel;
    private DepartmentPanel departmentPanel;
    private DoctorPanel doctorPanel;
    private AppointmentPanel appointmentPanel;
    private QueuePanel queuePanel;
    private MedicalRecordPanel medicalRecordPanel;
    private ConsultationPanel consultationPanel;
    private CreatePrescriptionPanel createPrescriptionPanel;
    private MedicalTestsPanel medicalTestsPanel;
    private PharmacyPanel pharmacyPanel;
    private AddMedicationForm addMedicationForm;
    private EditMedicationForm editMedicationForm;
    private BillingPanel billingPanel;
    private ReportsPanel reportsPanel;
    private UserPanel userPanel;
    private Patterns.HospitalFacade hospitalFacade;
    private Patterns.DashboardObserver dashboardObserver;
    private Service.DoctorScheduleService doctorScheduleService
            = new Service.DoctorScheduleService();
    private Service.ActivityLogService activityLogService
            = new Service.ActivityLogService();

    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(MainFrame.class.getName());

    /**
     * Creates new form MainFrame
     */
    public MainFrame(Model.User user) {

        if (user == null) {
            throw new IllegalArgumentException(
                    "A logged-in user is required."
            );
        }

        this.loggedInUser = user;

        // FACADE PATTERN
        hospitalFacade = new Patterns.HospitalFacade();

        initComponents();

        patientPanel = new PatientPanel(hospitalFacade);
        departmentPanel = new DepartmentPanel();
        doctorPanel = new DoctorPanel();
        appointmentPanel = new AppointmentPanel(hospitalFacade);
        queuePanel = new QueuePanel(hospitalFacade);
        medicalRecordPanel = new MedicalRecordPanel();
        consultationPanel = new ConsultationPanel();
        medicalTestsPanel = new MedicalTestsPanel();
        pharmacyPanel = new PharmacyPanel();
        billingPanel = new BillingPanel(hospitalFacade);
        reportsPanel = new ReportsPanel();
        dashboardObserver
                = new Patterns.DashboardObserver(this::refreshDashboard);

        hospitalFacade.addQueueObserver(dashboardObserver);

        userLabel.setText(
                loggedInUser.getFullName()
                + " | "
                + loggedInUser.getRole()
        );

        configureRoleNavigation();

        showDashboard();
    }

    public void showDashboard() {

        refreshDashboard();

        contentPanel.removeAll();

        contentPanel.setLayout(new java.awt.BorderLayout());

        contentPanel.add(dashboardPanel, java.awt.BorderLayout.CENTER);

        contentPanel.revalidate();
        contentPanel.repaint();
    }

    private void refreshDashboard() {

        // Total Patients
        patientsCountLabel.setText(
                String.valueOf(
                        hospitalFacade.getPatientService()
                                .getAllPatients().size()
                )
        );

        // Total Doctors
        doctorsCountLabel.setText(
                String.valueOf(
                        hospitalFacade.getDoctorService()
                                .getAllDoctors().size()
                )
        );

        // Appointments Today
        long appointmentsToday
                = hospitalFacade.getAppointmentService()
                        .getAllAppointments()
                        .stream()
                        .filter(appointment
                                -> appointment != null
                                && appointment.getDateTime() != null
                                && appointment.getDateTime()
                                        .toLocalDate()
                                        .equals(java.time.LocalDate.now())
                        )
                        .count();

        appointmentsCountLabel.setText(
                String.valueOf(appointmentsToday)
        );

        // Pending Payments
        paymentsCountLabel.setText(
                String.valueOf(
                        hospitalFacade.getInvoiceService()
                                .getUnpaidInvoices().size()
                )
        );
        // Waiting Patients
        waitingCountLabel.setText(
                String.valueOf(
                        hospitalFacade.getQueueService()
                                .getWaitingPatients().size()
                )
        );
        // Completed Consultations
        long completedConsultations
                = hospitalFacade.getAppointmentService()
                        .getAllAppointments()
                        .stream()
                        .filter(appointment
                                -> appointment != null
                                && appointment.getStatus()
                                == Model.AppointmentStatus.COMPLETED
                        )
                        .count();

        completedCountLabel.setText(
                String.valueOf(completedConsultations)
        );
        // Cancelled Appointments
        long cancelledAppointments
                = hospitalFacade.getAppointmentService()
                        .getAllAppointments()
                        .stream()
                        .filter(appointment
                                -> appointment != null
                                && appointment.getStatus()
                                == Model.AppointmentStatus.CANCELLED
                        )
                        .count();

        cancellationsCountLabel.setText(
                String.valueOf(cancelledAppointments)
        );
        // Total Revenue
        double totalRevenue
                = hospitalFacade.getPaymentService()
                        .getAllPayments()
                        .stream()
                        .filter(payment -> payment != null)
                        .mapToDouble(Model.PaymentModel::getAmount)
                        .sum();

        revenueCountLabel.setText(
                String.format(java.util.Locale.US, "EGP %.2f", totalRevenue)
        );
        // Low-Stock Medications
        lowStockCountLabel.setText(
                String.valueOf(
                        hospitalFacade.getPharmacyService()
                                .getLowStockMedications().size()
                )
        );

        lowStockCountLabel.setText(
                String.valueOf(
                        hospitalFacade.getPharmacyService()
                                .getLowStockMedications().size()
                )
        );

        // Doctor Schedules
        javax.swing.table.DefaultTableModel scheduleModel
                = new javax.swing.table.DefaultTableModel(
                        new Object[]{"Doctor", "Day", "Start Time", "End Time"}, 0
                ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        java.util.List<Model.DoctorSchedule> schedules
                = doctorScheduleService.getAllSchedules();

        for (Model.DoctorSchedule schedule : schedules) {

            for (Model.Doctor doctor
                    : hospitalFacade.getDoctorService().getAllDoctors()) {

                if (doctor.getId().equals(schedule.getDoctorId())) {

                    scheduleModel.addRow(new Object[]{
                        doctor.getName(),
                        schedule.getDay(),
                        schedule.getStartTime(),
                        schedule.getEndTime()
                    });

                    break;
                }
            }
        }

        doctorSchedulesTable.setModel(scheduleModel);

        // Recent Activity
        javax.swing.table.DefaultTableModel activityModel
                = new javax.swing.table.DefaultTableModel(
                        new Object[]{"Activity", "Date", "Details"}, 0
                ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        java.util.List<Model.ActivityLog> activities
                = activityLogService.getRecentActivities();

        for (Model.ActivityLog activity : activities) {

            activityModel.addRow(new Object[]{
                activity.getActivity(),
                activity.getDateTime().toLocalDate().toString()
                + " "
                + activity.getDateTime().toLocalTime()
                .withSecond(0).withNano(0),
                activity.getDetails()
            });
        }

        recentActivityTable.setModel(activityModel);

    }

    private void showPatientPanel() {

        contentPanel.removeAll();

        contentPanel.setLayout(new java.awt.BorderLayout());
        contentPanel.add(patientPanel, java.awt.BorderLayout.CENTER);

        contentPanel.revalidate();
        contentPanel.repaint();
    }

    private void showDepartmentPanel() {
        contentPanel.removeAll();
        contentPanel.setLayout(new java.awt.BorderLayout());
        contentPanel.add(departmentPanel, java.awt.BorderLayout.CENTER);
        contentPanel.revalidate();
        contentPanel.repaint();
    }

    private void showDoctorPanel() {
        contentPanel.removeAll();
        contentPanel.setLayout(new java.awt.BorderLayout());
        contentPanel.add(doctorPanel, java.awt.BorderLayout.CENTER);
        contentPanel.revalidate();
        contentPanel.repaint();
    }

    private void showAppointmentPanel() {

        contentPanel.removeAll();

        contentPanel.setLayout(new java.awt.BorderLayout());

        contentPanel.add(appointmentPanel, java.awt.BorderLayout.CENTER);

        contentPanel.revalidate();
        contentPanel.repaint();
    }

    public void showPatientAppointments(String patientId, String patientName) {
        appointmentPanel.showPatientAppointments(patientId, patientName);
        showAppointmentPanel();
    }

    public void showPatientInvoices(String patientId, String patientName) {

        billingPanel.showPatientInvoices(patientId, patientName);

        contentPanel.removeAll();
        contentPanel.setLayout(new java.awt.BorderLayout());

        contentPanel.add(billingPanel, java.awt.BorderLayout.CENTER);

        contentPanel.revalidate();
        contentPanel.repaint();
    }

    private void showQueuePanel() {
        contentPanel.removeAll();
        contentPanel.setLayout(new java.awt.BorderLayout());
        contentPanel.add(queuePanel, java.awt.BorderLayout.CENTER);
        contentPanel.revalidate();
        contentPanel.repaint();
    }

    private void showMedicalRecordPanel() {

        contentPanel.removeAll();

        contentPanel.setLayout(new java.awt.BorderLayout());

        contentPanel.add(medicalRecordPanel, java.awt.BorderLayout.CENTER);

        contentPanel.revalidate();
        contentPanel.repaint();
    }

    public void showPatientMedicalHistory(String patientId, String patientName) {

        medicalRecordPanel.showPatientRecords(patientId, patientName);

        showMedicalRecordPanel();
    }

    public void showConsultationPanel() {

        contentPanel.removeAll();

        contentPanel.setLayout(new java.awt.BorderLayout());

        contentPanel.add(
                consultationPanel,
                java.awt.BorderLayout.CENTER
        );

        contentPanel.revalidate();
        contentPanel.repaint();
    }

    public void showMedicalTestsPanel() {

        medicalTestsPanel = new MedicalTestsPanel();

        contentPanel.removeAll();

        contentPanel.setLayout(new java.awt.BorderLayout());

        contentPanel.add(
                medicalTestsPanel,
                java.awt.BorderLayout.CENTER
        );

        contentPanel.revalidate();
        contentPanel.repaint();
    }

    public void showCreatePrescriptionPanel(
            Model.Patient patient,
            Model.Doctor doctor,
            ConsultationPanel consultation) {

        createPrescriptionPanel
                = new CreatePrescriptionPanel(
                        patient,
                        doctor,
                        consultation
                );

        contentPanel.removeAll();

        contentPanel.setLayout(new java.awt.BorderLayout());

        contentPanel.add(
                createPrescriptionPanel,
                java.awt.BorderLayout.CENTER
        );

        contentPanel.revalidate();
        contentPanel.repaint();
    }

    private void showBillingPanel() {

        contentPanel.removeAll();

        contentPanel.setLayout(new java.awt.BorderLayout());

        contentPanel.add(billingPanel, java.awt.BorderLayout.CENTER);

        contentPanel.revalidate();
        contentPanel.repaint();
    }

    private void showReportsPanel() {
        contentPanel.removeAll();
        contentPanel.setLayout(new java.awt.BorderLayout());
        contentPanel.add(reportsPanel, java.awt.BorderLayout.CENTER);
        contentPanel.revalidate();
        contentPanel.repaint();
    }

    public void showPharmacyPanel() {
        pharmacyPanel.refreshInventory();

        contentPanel.removeAll();
        contentPanel.setLayout(new java.awt.BorderLayout());

        contentPanel.add(pharmacyPanel, java.awt.BorderLayout.CENTER);

        contentPanel.revalidate();
        contentPanel.repaint();
    }

    public void showEditMedicationForm(Model.Medication medication) {
        editMedicationForm = new EditMedicationForm(medication);

        contentPanel.removeAll();
        contentPanel.setLayout(new java.awt.BorderLayout());

        contentPanel.add(editMedicationForm, java.awt.BorderLayout.CENTER);

        contentPanel.revalidate();
        contentPanel.repaint();
    }

    public void showAddMedicationForm() {
        addMedicationForm = new AddMedicationForm();

        contentPanel.removeAll();
        contentPanel.setLayout(new java.awt.BorderLayout());

        contentPanel.add(addMedicationForm, java.awt.BorderLayout.CENTER);

        contentPanel.revalidate();
        contentPanel.repaint();
    }

    private void configureRoleNavigation() {

        String role = loggedInUser.getRole();

        // Hide all role-specific buttons first
        patientsButton.setVisible(false);
        doctorsButton.setVisible(false);
        departmentsButton.setVisible(false);
        appointmentsButton.setVisible(false);
        queueButton.setVisible(false);
        medicalRecordsButton.setVisible(false);
        consultationButton.setVisible(false);
        pharmacyButton.setVisible(false);
        billingButton.setVisible(false);
        reportsButton.setVisible(false);
        usersButton.setVisible(false);

        // Show buttons according to the logged-in user's role
        switch (role) {

            case "ADMIN":
                doctorsButton.setVisible(true);
                departmentsButton.setVisible(true);
                reportsButton.setVisible(true);
                usersButton.setVisible(true);
                break;

            case "RECEPTIONIST":
                patientsButton.setVisible(true);
                appointmentsButton.setVisible(true);
                queueButton.setVisible(true);
                break;

            case "DOCTOR":
                appointmentsButton.setVisible(true);
                medicalRecordsButton.setVisible(true);
                consultationButton.setVisible(true);
                break;

            case "PHARMACIST":
                pharmacyButton.setVisible(true);
                break;

            case "ACCOUNTANT":
                billingButton.setVisible(true);
                reportsButton.setVisible(true);
                break;
        }

        // These are always available
        dashboardButton.setVisible(true);
        logoutButton.setVisible(true);
    }

    private void showUserPanel() {

        userPanel = new UserPanel();

        contentPanel.removeAll();
        contentPanel.setLayout(new java.awt.BorderLayout());
        contentPanel.add(userPanel, java.awt.BorderLayout.CENTER);

        contentPanel.revalidate();
        contentPanel.repaint();
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        sidebarPanel = new javax.swing.JPanel();
        hospitalTitleLabel = new javax.swing.JLabel();
        dashboardButton = new javax.swing.JButton();
        patientsButton = new javax.swing.JButton();
        doctorsButton = new javax.swing.JButton();
        billingButton = new javax.swing.JButton();
        reportsButton = new javax.swing.JButton();
        consultationButton = new javax.swing.JButton();
        pharmacyButton = new javax.swing.JButton();
        appointmentsButton = new javax.swing.JButton();
        queueButton = new javax.swing.JButton();
        medicalRecordsButton = new javax.swing.JButton();
        departmentsButton = new javax.swing.JButton();
        logoutButton = new javax.swing.JButton();
        usersButton = new javax.swing.JButton();
        headerPanel = new javax.swing.JPanel();
        headerTitle = new javax.swing.JLabel();
        userLabel = new javax.swing.JLabel();
        contentPanel = new javax.swing.JPanel();
        dashboardPanel = new javax.swing.JPanel();
        dashboardTitle = new javax.swing.JLabel();
        patientsCard = new javax.swing.JPanel();
        patientsTitleLabel = new javax.swing.JLabel();
        patientsCountLabel = new javax.swing.JLabel();
        Doctors = new javax.swing.JPanel();
        doctorsTitleLabel = new javax.swing.JLabel();
        doctorsCountLabel = new javax.swing.JLabel();
        Appointments = new javax.swing.JPanel();
        appointmentsTitleLabel = new javax.swing.JLabel();
        appointmentsCountLabel = new javax.swing.JLabel();
        Payments = new javax.swing.JPanel();
        paymentsTitleLabel = new javax.swing.JLabel();
        paymentsCountLabel = new javax.swing.JLabel();
        Waiting = new javax.swing.JPanel();
        waitingTitleLabel = new javax.swing.JLabel();
        waitingCountLabel = new javax.swing.JLabel();
        Completed = new javax.swing.JPanel();
        completedTitleLabel = new javax.swing.JLabel();
        completedCountLabel = new javax.swing.JLabel();
        Cancellations = new javax.swing.JPanel();
        cancellationsTitleLabel = new javax.swing.JLabel();
        cancellationsCountLabel = new javax.swing.JLabel();
        Revenue = new javax.swing.JPanel();
        revenueTitleLabel = new javax.swing.JLabel();
        revenueCountLabel = new javax.swing.JLabel();
        LowStock = new javax.swing.JPanel();
        lowStockTitleLabel = new javax.swing.JLabel();
        lowStockCountLabel = new javax.swing.JLabel();
        doctorSchedulesPanel = new javax.swing.JPanel();
        doctorSchedulesTitleLabel = new javax.swing.JLabel();
        doctorSchedulesDataLabel = new javax.swing.JLabel();
        doctorSchedulesScrollPane = new javax.swing.JScrollPane();
        doctorSchedulesTable = new javax.swing.JTable();
        recentActivityPanel = new javax.swing.JPanel();
        recentActivityTitleLabel = new javax.swing.JLabel();
        recentActivityDataLabel = new javax.swing.JLabel();
        recentActivityScrollPane = new javax.swing.JScrollPane();
        recentActivityTable = new javax.swing.JTable();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Smart Hospital Management System");
        setPreferredSize(new java.awt.Dimension(1200, 750));
        setResizable(false);
        getContentPane().setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        sidebarPanel.setBackground(new java.awt.Color(25, 55, 85));
        sidebarPanel.setPreferredSize(new java.awt.Dimension(200, 713));
        sidebarPanel.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        hospitalTitleLabel.setFont(new java.awt.Font("Arial", 1, 18)); // NOI18N
        hospitalTitleLabel.setForeground(new java.awt.Color(255, 255, 255));
        hospitalTitleLabel.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        hospitalTitleLabel.setText("\tSMART HOSPITAL");
        hospitalTitleLabel.setPreferredSize(new java.awt.Dimension(180, 50));
        sidebarPanel.add(hospitalTitleLabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 18, 189, -1));

        dashboardButton.setBackground(new java.awt.Color(25, 55, 85));
        dashboardButton.setFont(new java.awt.Font("Arial", 0, 15)); // NOI18N
        dashboardButton.setForeground(new java.awt.Color(255, 255, 255));
        dashboardButton.setText("Dashboard");
        dashboardButton.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 1, 1, 1));
        dashboardButton.setFocusable(false);
        dashboardButton.setPreferredSize(new java.awt.Dimension(160, 30));
        dashboardButton.addActionListener(this::dashboardButtonActionPerformed);
        sidebarPanel.add(dashboardButton, new org.netbeans.lib.awtextra.AbsoluteConstraints(15, 110, -1, -1));

        patientsButton.setBackground(new java.awt.Color(25, 55, 85));
        patientsButton.setFont(new java.awt.Font("Arial", 0, 15)); // NOI18N
        patientsButton.setForeground(new java.awt.Color(255, 255, 255));
        patientsButton.setText("Patients");
        patientsButton.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 1, 1, 1));
        patientsButton.setFocusable(false);
        patientsButton.setPreferredSize(new java.awt.Dimension(160, 30));
        patientsButton.addActionListener(this::patientsButtonActionPerformed);
        sidebarPanel.add(patientsButton, new org.netbeans.lib.awtextra.AbsoluteConstraints(15, 154, -1, -1));

        doctorsButton.setBackground(new java.awt.Color(25, 55, 85));
        doctorsButton.setFont(new java.awt.Font("Arial", 0, 15)); // NOI18N
        doctorsButton.setForeground(new java.awt.Color(255, 255, 255));
        doctorsButton.setText("Doctors");
        doctorsButton.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 1, 1, 1));
        doctorsButton.setFocusable(false);
        doctorsButton.setPreferredSize(new java.awt.Dimension(160, 30));
        doctorsButton.addActionListener(this::doctorsButtonActionPerformed);
        sidebarPanel.add(doctorsButton, new org.netbeans.lib.awtextra.AbsoluteConstraints(15, 154, -1, -1));

        billingButton.setBackground(new java.awt.Color(25, 55, 85));
        billingButton.setFont(new java.awt.Font("Arial", 0, 15)); // NOI18N
        billingButton.setForeground(new java.awt.Color(255, 255, 255));
        billingButton.setText("Billing");
        billingButton.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 1, 1, 1));
        billingButton.setFocusable(false);
        billingButton.setPreferredSize(new java.awt.Dimension(160, 30));
        billingButton.addActionListener(this::billingButtonActionPerformed);
        sidebarPanel.add(billingButton, new org.netbeans.lib.awtextra.AbsoluteConstraints(15, 154, -1, -1));

        reportsButton.setBackground(new java.awt.Color(25, 55, 85));
        reportsButton.setFont(new java.awt.Font("Arial", 0, 15)); // NOI18N
        reportsButton.setForeground(new java.awt.Color(255, 255, 255));
        reportsButton.setText("Reports");
        reportsButton.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 1, 1, 1));
        reportsButton.setFocusable(false);
        reportsButton.setPreferredSize(new java.awt.Dimension(160, 30));
        reportsButton.addActionListener(this::reportsButtonActionPerformed);
        sidebarPanel.add(reportsButton, new org.netbeans.lib.awtextra.AbsoluteConstraints(15, 198, -1, -1));

        consultationButton.setBackground(new java.awt.Color(25, 55, 85));
        consultationButton.setFont(new java.awt.Font("Arial", 0, 15)); // NOI18N
        consultationButton.setForeground(new java.awt.Color(255, 255, 255));
        consultationButton.setText("Consultations");
        consultationButton.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 1, 1, 1));
        consultationButton.setFocusable(false);
        consultationButton.setPreferredSize(new java.awt.Dimension(160, 30));
        consultationButton.addActionListener(this::consultationButtonActionPerformed);
        sidebarPanel.add(consultationButton, new org.netbeans.lib.awtextra.AbsoluteConstraints(15, 242, -1, -1));

        pharmacyButton.setBackground(new java.awt.Color(25, 55, 85));
        pharmacyButton.setFont(new java.awt.Font("Arial", 0, 15)); // NOI18N
        pharmacyButton.setForeground(new java.awt.Color(255, 255, 255));
        pharmacyButton.setText("Pharmacy");
        pharmacyButton.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 1, 1, 1));
        pharmacyButton.setFocusable(false);
        pharmacyButton.setPreferredSize(new java.awt.Dimension(160, 30));
        pharmacyButton.addActionListener(this::pharmacyButtonActionPerformed);
        sidebarPanel.add(pharmacyButton, new org.netbeans.lib.awtextra.AbsoluteConstraints(15, 154, -1, -1));

        appointmentsButton.setBackground(new java.awt.Color(25, 55, 85));
        appointmentsButton.setFont(new java.awt.Font("Arial", 0, 15)); // NOI18N
        appointmentsButton.setForeground(new java.awt.Color(255, 255, 255));
        appointmentsButton.setText("Appointments");
        appointmentsButton.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 1, 1, 1));
        appointmentsButton.setFocusable(false);
        appointmentsButton.setPreferredSize(new java.awt.Dimension(160, 30));
        appointmentsButton.addActionListener(this::appointmentsButtonActionPerformed);
        sidebarPanel.add(appointmentsButton, new org.netbeans.lib.awtextra.AbsoluteConstraints(15, 198, -1, -1));

        queueButton.setBackground(new java.awt.Color(25, 55, 85));
        queueButton.setFont(new java.awt.Font("Arial", 0, 15)); // NOI18N
        queueButton.setForeground(new java.awt.Color(255, 255, 255));
        queueButton.setText("Queue");
        queueButton.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 1, 1, 1));
        queueButton.setFocusable(false);
        queueButton.setPreferredSize(new java.awt.Dimension(160, 30));
        queueButton.addActionListener(this::queueButtonActionPerformed);
        sidebarPanel.add(queueButton, new org.netbeans.lib.awtextra.AbsoluteConstraints(15, 242, -1, -1));

        medicalRecordsButton.setBackground(new java.awt.Color(25, 55, 85));
        medicalRecordsButton.setFont(new java.awt.Font("Arial", 0, 15)); // NOI18N
        medicalRecordsButton.setForeground(new java.awt.Color(255, 255, 255));
        medicalRecordsButton.setText("Medical Records");
        medicalRecordsButton.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 1, 1, 1));
        medicalRecordsButton.setFocusable(false);
        medicalRecordsButton.setPreferredSize(new java.awt.Dimension(160, 30));
        medicalRecordsButton.addActionListener(this::medicalRecordsButtonActionPerformed);
        sidebarPanel.add(medicalRecordsButton, new org.netbeans.lib.awtextra.AbsoluteConstraints(15, 154, -1, -1));

        departmentsButton.setBackground(new java.awt.Color(25, 55, 85));
        departmentsButton.setFont(new java.awt.Font("Arial", 0, 15)); // NOI18N
        departmentsButton.setForeground(new java.awt.Color(255, 255, 255));
        departmentsButton.setText("Departments");
        departmentsButton.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 1, 1, 1));
        departmentsButton.setFocusable(false);
        departmentsButton.setPreferredSize(new java.awt.Dimension(160, 30));
        departmentsButton.addActionListener(this::departmentsButtonActionPerformed);
        sidebarPanel.add(departmentsButton, new org.netbeans.lib.awtextra.AbsoluteConstraints(15, 242, -1, -1));

        logoutButton.setBackground(new java.awt.Color(25, 55, 85));
        logoutButton.setFont(new java.awt.Font("Arial", 0, 15)); // NOI18N
        logoutButton.setForeground(new java.awt.Color(255, 255, 255));
        logoutButton.setText("Logout");
        logoutButton.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 1, 1, 1));
        logoutButton.setFocusable(false);
        logoutButton.setPreferredSize(new java.awt.Dimension(160, 30));
        logoutButton.addActionListener(this::logoutButtonActionPerformed);
        sidebarPanel.add(logoutButton, new org.netbeans.lib.awtextra.AbsoluteConstraints(15, 640, -1, -1));

        usersButton.setBackground(new java.awt.Color(25, 55, 85));
        usersButton.setFont(new java.awt.Font("Arial", 0, 15)); // NOI18N
        usersButton.setForeground(new java.awt.Color(255, 255, 255));
        usersButton.setText("User Management ");
        usersButton.setBorderPainted(false);
        usersButton.setFocusable(false);
        usersButton.setOpaque(true);
        usersButton.setPreferredSize(new java.awt.Dimension(160, 30));
        usersButton.addActionListener(this::usersButtonActionPerformed);
        sidebarPanel.add(usersButton, new org.netbeans.lib.awtextra.AbsoluteConstraints(15, 286, -1, -1));

        getContentPane().add(sidebarPanel, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, -1, -1));

        headerPanel.setBackground(new java.awt.Color(255, 255, 255));
        headerPanel.setName("headerPanel"); // NOI18N
        headerPanel.setPreferredSize(new java.awt.Dimension(984, 85));
        headerPanel.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        headerTitle.setFont(new java.awt.Font("Arial", 1, 22)); // NOI18N
        headerTitle.setForeground(new java.awt.Color(102, 102, 102));
        headerTitle.setText("Hospital Management Dashboard");
        headerTitle.setPreferredSize(new java.awt.Dimension(500, 45));
        headerPanel.add(headerTitle, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 20, -1, -1));

        userLabel.setFont(new java.awt.Font("Arial", 0, 15)); // NOI18N
        userLabel.setText("Administrator");
        userLabel.setPreferredSize(new java.awt.Dimension(250, 35));
        headerPanel.add(userLabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(730, 25, -1, -1));

        getContentPane().add(headerPanel, new org.netbeans.lib.awtextra.AbsoluteConstraints(200, 0, -1, -1));

        contentPanel.setBackground(new java.awt.Color(245, 248, 252));
        contentPanel.setPreferredSize(new java.awt.Dimension(970, 675));

        dashboardPanel.setBackground(new java.awt.Color(245, 248, 252));
        dashboardPanel.setPreferredSize(new java.awt.Dimension(984, 628));
        dashboardPanel.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        dashboardTitle.setFont(new java.awt.Font("Arial", 1, 28)); // NOI18N
        dashboardTitle.setForeground(new java.awt.Color(25, 55, 85));
        dashboardTitle.setText("Dashboard Overview");
        dashboardTitle.setPreferredSize(new java.awt.Dimension(900, 50));
        dashboardPanel.add(dashboardTitle, new org.netbeans.lib.awtextra.AbsoluteConstraints(16, 20, 951, -1));

        patientsCard.setBackground(new java.awt.Color(255, 255, 255));
        patientsCard.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 1, 1, 1));
        patientsCard.setPreferredSize(new java.awt.Dimension(290, 120));
        patientsCard.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        patientsTitleLabel.setFont(new java.awt.Font("Arial", 1, 18)); // NOI18N
        patientsTitleLabel.setForeground(new java.awt.Color(102, 102, 102));
        patientsTitleLabel.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        patientsTitleLabel.setText("\tTotal Patients");
        patientsTitleLabel.setPreferredSize(new java.awt.Dimension(300, 35));
        patientsCard.add(patientsTitleLabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(5, 12, 280, 30));

        patientsCountLabel.setBackground(new java.awt.Color(25, 55, 85));
        patientsCountLabel.setFont(new java.awt.Font("Arial", 1, 30)); // NOI18N
        patientsCountLabel.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        patientsCountLabel.setText("0");
        patientsCountLabel.setPreferredSize(new java.awt.Dimension(150, 55));
        patientsCard.add(patientsCountLabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(5, 55, 280, 40));

        dashboardPanel.add(patientsCard, new org.netbeans.lib.awtextra.AbsoluteConstraints(32, 100, -1, -1));

        Doctors.setBackground(new java.awt.Color(255, 255, 255));
        Doctors.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 1, 1, 1));
        Doctors.setToolTipText("Total Doctors");
        Doctors.setPreferredSize(new java.awt.Dimension(290, 120));
        Doctors.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        doctorsTitleLabel.setFont(new java.awt.Font("Arial", 1, 18)); // NOI18N
        doctorsTitleLabel.setForeground(new java.awt.Color(102, 102, 102));
        doctorsTitleLabel.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        doctorsTitleLabel.setText("Total Doctors");
        doctorsTitleLabel.setPreferredSize(new java.awt.Dimension(300, 35));
        Doctors.add(doctorsTitleLabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(5, 12, 280, 30));

        doctorsCountLabel.setBackground(new java.awt.Color(25, 55, 85));
        doctorsCountLabel.setFont(new java.awt.Font("Arial", 1, 30)); // NOI18N
        doctorsCountLabel.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        doctorsCountLabel.setText("0");
        doctorsCountLabel.setPreferredSize(new java.awt.Dimension(150, 55));
        Doctors.add(doctorsCountLabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(5, 55, 280, 40));

        dashboardPanel.add(Doctors, new org.netbeans.lib.awtextra.AbsoluteConstraints(340, 100, -1, -1));

        Appointments.setBackground(new java.awt.Color(255, 255, 255));
        Appointments.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 1, 1, 1));
        Appointments.setToolTipText("Appointments Today");
        Appointments.setPreferredSize(new java.awt.Dimension(290, 120));
        Appointments.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        appointmentsTitleLabel.setFont(new java.awt.Font("Arial", 1, 18)); // NOI18N
        appointmentsTitleLabel.setForeground(new java.awt.Color(102, 102, 102));
        appointmentsTitleLabel.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        appointmentsTitleLabel.setText(" Appointments Today");
        appointmentsTitleLabel.setPreferredSize(new java.awt.Dimension(300, 35));
        Appointments.add(appointmentsTitleLabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(5, 12, 280, 30));

        appointmentsCountLabel.setBackground(new java.awt.Color(25, 55, 85));
        appointmentsCountLabel.setFont(new java.awt.Font("Arial", 1, 30)); // NOI18N
        appointmentsCountLabel.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        appointmentsCountLabel.setText("0");
        appointmentsCountLabel.setPreferredSize(new java.awt.Dimension(150, 55));
        Appointments.add(appointmentsCountLabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(5, 55, 280, 40));

        dashboardPanel.add(Appointments, new org.netbeans.lib.awtextra.AbsoluteConstraints(648, 100, -1, -1));

        Payments.setBackground(new java.awt.Color(255, 255, 255));
        Payments.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 1, 1, 1));
        Payments.setPreferredSize(new java.awt.Dimension(290, 120));
        Payments.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        paymentsTitleLabel.setFont(new java.awt.Font("Arial", 1, 18)); // NOI18N
        paymentsTitleLabel.setForeground(new java.awt.Color(102, 102, 102));
        paymentsTitleLabel.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        paymentsTitleLabel.setText("Pending Payments");
        paymentsTitleLabel.setPreferredSize(new java.awt.Dimension(300, 35));
        Payments.add(paymentsTitleLabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(5, 12, 280, 30));

        paymentsCountLabel.setBackground(new java.awt.Color(25, 55, 85));
        paymentsCountLabel.setFont(new java.awt.Font("Arial", 1, 30)); // NOI18N
        paymentsCountLabel.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        paymentsCountLabel.setText("0");
        paymentsCountLabel.setPreferredSize(new java.awt.Dimension(150, 55));
        Payments.add(paymentsCountLabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(5, 55, 280, 40));

        dashboardPanel.add(Payments, new org.netbeans.lib.awtextra.AbsoluteConstraints(32, 240, -1, -1));

        Waiting.setBackground(new java.awt.Color(255, 255, 255));
        Waiting.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 1, 1, 1));
        Waiting.setPreferredSize(new java.awt.Dimension(290, 120));
        Waiting.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        waitingTitleLabel.setFont(new java.awt.Font("Arial", 1, 18)); // NOI18N
        waitingTitleLabel.setForeground(new java.awt.Color(102, 102, 102));
        waitingTitleLabel.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        waitingTitleLabel.setText("Waiting Patients");
        waitingTitleLabel.setPreferredSize(new java.awt.Dimension(300, 35));
        Waiting.add(waitingTitleLabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(5, 12, 280, 30));

        waitingCountLabel.setBackground(new java.awt.Color(25, 55, 85));
        waitingCountLabel.setFont(new java.awt.Font("Arial", 1, 30)); // NOI18N
        waitingCountLabel.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        waitingCountLabel.setText("0");
        waitingCountLabel.setPreferredSize(new java.awt.Dimension(150, 55));
        Waiting.add(waitingCountLabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(5, 55, 280, 40));

        dashboardPanel.add(Waiting, new org.netbeans.lib.awtextra.AbsoluteConstraints(340, 240, -1, -1));

        Completed.setBackground(new java.awt.Color(255, 255, 255));
        Completed.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 1, 1, 1));
        Completed.setPreferredSize(new java.awt.Dimension(290, 120));
        Completed.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        completedTitleLabel.setFont(new java.awt.Font("Arial", 1, 18)); // NOI18N
        completedTitleLabel.setForeground(new java.awt.Color(102, 102, 102));
        completedTitleLabel.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        completedTitleLabel.setText("Completed Consultations");
        completedTitleLabel.setPreferredSize(new java.awt.Dimension(300, 35));
        Completed.add(completedTitleLabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(5, 12, 280, 30));

        completedCountLabel.setBackground(new java.awt.Color(25, 55, 85));
        completedCountLabel.setFont(new java.awt.Font("Arial", 1, 30)); // NOI18N
        completedCountLabel.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        completedCountLabel.setText("0");
        completedCountLabel.setPreferredSize(new java.awt.Dimension(150, 55));
        Completed.add(completedCountLabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(5, 55, 280, 40));

        dashboardPanel.add(Completed, new org.netbeans.lib.awtextra.AbsoluteConstraints(648, 240, -1, -1));

        Cancellations.setBackground(new java.awt.Color(255, 255, 255));
        Cancellations.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 1, 1, 1));
        Cancellations.setPreferredSize(new java.awt.Dimension(290, 120));
        Cancellations.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        cancellationsTitleLabel.setFont(new java.awt.Font("Arial", 1, 18)); // NOI18N
        cancellationsTitleLabel.setForeground(new java.awt.Color(102, 102, 102));
        cancellationsTitleLabel.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        cancellationsTitleLabel.setText("Cancelled Appointments");
        cancellationsTitleLabel.setPreferredSize(new java.awt.Dimension(300, 35));
        Cancellations.add(cancellationsTitleLabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(5, 12, 280, 30));

        cancellationsCountLabel.setBackground(new java.awt.Color(25, 55, 85));
        cancellationsCountLabel.setFont(new java.awt.Font("Arial", 1, 30)); // NOI18N
        cancellationsCountLabel.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        cancellationsCountLabel.setText("0");
        cancellationsCountLabel.setPreferredSize(new java.awt.Dimension(150, 55));
        Cancellations.add(cancellationsCountLabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(5, 55, 280, 30));

        dashboardPanel.add(Cancellations, new org.netbeans.lib.awtextra.AbsoluteConstraints(32, 380, -1, -1));

        Revenue.setBackground(new java.awt.Color(255, 255, 255));
        Revenue.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 1, 1, 1));
        Revenue.setPreferredSize(new java.awt.Dimension(290, 120));
        Revenue.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        revenueTitleLabel.setFont(new java.awt.Font("Arial", 1, 18)); // NOI18N
        revenueTitleLabel.setForeground(new java.awt.Color(102, 102, 102));
        revenueTitleLabel.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        revenueTitleLabel.setText("Total Revenue\t");
        revenueTitleLabel.setPreferredSize(new java.awt.Dimension(300, 35));
        Revenue.add(revenueTitleLabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(5, 12, 280, 30));

        revenueCountLabel.setBackground(new java.awt.Color(25, 55, 85));
        revenueCountLabel.setFont(new java.awt.Font("Arial", 1, 30)); // NOI18N
        revenueCountLabel.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        revenueCountLabel.setText("0");
        revenueCountLabel.setPreferredSize(new java.awt.Dimension(150, 55));
        Revenue.add(revenueCountLabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(5, 55, 280, 40));

        dashboardPanel.add(Revenue, new org.netbeans.lib.awtextra.AbsoluteConstraints(340, 380, -1, -1));

        LowStock.setBackground(new java.awt.Color(255, 255, 255));
        LowStock.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 1, 1, 1));
        LowStock.setPreferredSize(new java.awt.Dimension(290, 120));
        LowStock.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        lowStockTitleLabel.setFont(new java.awt.Font("Arial", 1, 18)); // NOI18N
        lowStockTitleLabel.setForeground(new java.awt.Color(102, 102, 102));
        lowStockTitleLabel.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lowStockTitleLabel.setText("Low-Stock Medications");
        lowStockTitleLabel.setPreferredSize(new java.awt.Dimension(300, 35));
        LowStock.add(lowStockTitleLabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(5, 12, 280, 30));

        lowStockCountLabel.setBackground(new java.awt.Color(25, 55, 85));
        lowStockCountLabel.setFont(new java.awt.Font("Arial", 1, 30)); // NOI18N
        lowStockCountLabel.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lowStockCountLabel.setText("0");
        lowStockCountLabel.setPreferredSize(new java.awt.Dimension(150, 55));
        LowStock.add(lowStockCountLabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(5, 55, 280, 40));

        dashboardPanel.add(LowStock, new org.netbeans.lib.awtextra.AbsoluteConstraints(648, 380, -1, -1));

        doctorSchedulesPanel.setBackground(new java.awt.Color(255, 255, 255));
        doctorSchedulesPanel.setPreferredSize(new java.awt.Dimension(440, 108));
        doctorSchedulesPanel.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        doctorSchedulesTitleLabel.setFont(new java.awt.Font("Arial", 1, 18)); // NOI18N
        doctorSchedulesTitleLabel.setForeground(new java.awt.Color(102, 102, 102));
        doctorSchedulesTitleLabel.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        doctorSchedulesTitleLabel.setText("DOCTOR SCHEDULES ");
        doctorSchedulesTitleLabel.setPreferredSize(new java.awt.Dimension(300, 35));
        doctorSchedulesPanel.add(doctorSchedulesTitleLabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 5, 420, 25));

        doctorSchedulesDataLabel.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        doctorSchedulesDataLabel.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        doctorSchedulesDataLabel.setText("Loading schedules... ");
        doctorSchedulesPanel.add(doctorSchedulesDataLabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 32, 420, 68));

        doctorSchedulesScrollPane.setPreferredSize(new java.awt.Dimension(420, 90));

        doctorSchedulesTable.setFont(new java.awt.Font("Arial", 0, 12)); // NOI18N
        doctorSchedulesTable.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Doctor", "Day", "Start Time", "End Time"
            }
        ));
        doctorSchedulesTable.setEnabled(false);
        doctorSchedulesScrollPane.setViewportView(doctorSchedulesTable);

        doctorSchedulesPanel.add(doctorSchedulesScrollPane, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 10, -1, -1));

        dashboardPanel.add(doctorSchedulesPanel, new org.netbeans.lib.awtextra.AbsoluteConstraints(32, 510, 440, 108));

        recentActivityPanel.setBackground(new java.awt.Color(255, 255, 255));
        recentActivityPanel.setPreferredSize(new java.awt.Dimension(440, 108));
        recentActivityPanel.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        recentActivityTitleLabel.setFont(new java.awt.Font("Arial", 1, 18)); // NOI18N
        recentActivityTitleLabel.setForeground(new java.awt.Color(102, 102, 102));
        recentActivityTitleLabel.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        recentActivityTitleLabel.setText("RECENT ACTIVITY ");
        recentActivityTitleLabel.setPreferredSize(new java.awt.Dimension(300, 35));
        recentActivityPanel.add(recentActivityTitleLabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 5, 420, 25));

        recentActivityDataLabel.setFont(new java.awt.Font("Arial", 0, 11)); // NOI18N
        recentActivityDataLabel.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        recentActivityDataLabel.setText("No recent activity ");
        recentActivityPanel.add(recentActivityDataLabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 32, 420, 68));

        recentActivityScrollPane.setPreferredSize(new java.awt.Dimension(420, 90));

        recentActivityTable.setFont(new java.awt.Font("Arial", 0, 12)); // NOI18N
        recentActivityTable.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null},
                {null, null, null},
                {null, null, null},
                {null, null, null}
            },
            new String [] {
                "Activity", "Date", "Details"
            }
        ));
        recentActivityTable.setEnabled(false);
        recentActivityScrollPane.setViewportView(recentActivityTable);

        recentActivityPanel.add(recentActivityScrollPane, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 10, -1, -1));

        dashboardPanel.add(recentActivityPanel, new org.netbeans.lib.awtextra.AbsoluteConstraints(512, 510, 440, 108));

        javax.swing.GroupLayout contentPanelLayout = new javax.swing.GroupLayout(contentPanel);
        contentPanel.setLayout(contentPanelLayout);
        contentPanelLayout.setHorizontalGroup(
            contentPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, contentPanelLayout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(dashboardPanel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(118, 118, 118))
        );
        contentPanelLayout.setVerticalGroup(
            contentPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, contentPanelLayout.createSequentialGroup()
                .addContainerGap(29, Short.MAX_VALUE)
                .addComponent(dashboardPanel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18))
        );

        getContentPane().add(contentPanel, new org.netbeans.lib.awtextra.AbsoluteConstraints(200, 80, -1, -1));

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void departmentsButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_departmentsButtonActionPerformed
        // TODO add your handling code here:
        showDepartmentPanel();
    }//GEN-LAST:event_departmentsButtonActionPerformed

    private void appointmentsButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_appointmentsButtonActionPerformed
        // TODO add your handling code here:
        showAppointmentPanel();
    }//GEN-LAST:event_appointmentsButtonActionPerformed

    private void queueButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_queueButtonActionPerformed
        // TODO add your handling code here:
        showQueuePanel();
    }//GEN-LAST:event_queueButtonActionPerformed

    private void medicalRecordsButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_medicalRecordsButtonActionPerformed
        // TODO add your handling code here:
        showMedicalRecordPanel();
    }//GEN-LAST:event_medicalRecordsButtonActionPerformed

    private void logoutButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_logoutButtonActionPerformed
        // TODO add your handling code here:
        int choice = javax.swing.JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to log out?",
                "Confirm Logout",
                javax.swing.JOptionPane.YES_NO_OPTION,
                javax.swing.JOptionPane.QUESTION_MESSAGE
        );

        if (choice == javax.swing.JOptionPane.YES_OPTION) {

            LoginFrame loginFrame = new LoginFrame();
            loginFrame.setLocationRelativeTo(null);
            loginFrame.setVisible(true);

            this.dispose();
        }
    }//GEN-LAST:event_logoutButtonActionPerformed

    private void billingButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_billingButtonActionPerformed
        // TODO add your handling code here:
        showBillingPanel();
    }//GEN-LAST:event_billingButtonActionPerformed

    private void reportsButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_reportsButtonActionPerformed
        // TODO add your handling code here:
        showReportsPanel();
    }//GEN-LAST:event_reportsButtonActionPerformed

    private void pharmacyButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_pharmacyButtonActionPerformed
        // TODO add your handling code here:
        showPharmacyPanel();
    }//GEN-LAST:event_pharmacyButtonActionPerformed

    private void consultationButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_consultationButtonActionPerformed
        // TODO add your handling code here:
        showConsultationPanel();

    }//GEN-LAST:event_consultationButtonActionPerformed

    private void usersButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_usersButtonActionPerformed
        // TODO add your handling code here:
        showUserPanel();
    }//GEN-LAST:event_usersButtonActionPerformed

    private void dashboardButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_dashboardButtonActionPerformed
        // TODO add your handling code here:
        showDashboard();
    }//GEN-LAST:event_dashboardButtonActionPerformed

    private void patientsButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_patientsButtonActionPerformed
        // TODO add your handling code here:
        showPatientPanel();
    }//GEN-LAST:event_patientsButtonActionPerformed

    private void doctorsButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_doctorsButtonActionPerformed
        // TODO add your handling code here:
        showDoctorPanel();
    }//GEN-LAST:event_doctorsButtonActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
            logger.log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(() -> new LoginFrame().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel Appointments;
    private javax.swing.JPanel Cancellations;
    private javax.swing.JPanel Completed;
    private javax.swing.JPanel Doctors;
    private javax.swing.JPanel LowStock;
    private javax.swing.JPanel Payments;
    private javax.swing.JPanel Revenue;
    private javax.swing.JPanel Waiting;
    private javax.swing.JButton appointmentsButton;
    private javax.swing.JLabel appointmentsCountLabel;
    private javax.swing.JLabel appointmentsTitleLabel;
    private javax.swing.JButton billingButton;
    private javax.swing.JLabel cancellationsCountLabel;
    private javax.swing.JLabel cancellationsTitleLabel;
    private javax.swing.JLabel completedCountLabel;
    private javax.swing.JLabel completedTitleLabel;
    private javax.swing.JButton consultationButton;
    private javax.swing.JPanel contentPanel;
    private javax.swing.JButton dashboardButton;
    private javax.swing.JPanel dashboardPanel;
    private javax.swing.JLabel dashboardTitle;
    private javax.swing.JButton departmentsButton;
    private javax.swing.JLabel doctorSchedulesDataLabel;
    private javax.swing.JPanel doctorSchedulesPanel;
    private javax.swing.JScrollPane doctorSchedulesScrollPane;
    private javax.swing.JTable doctorSchedulesTable;
    private javax.swing.JLabel doctorSchedulesTitleLabel;
    private javax.swing.JButton doctorsButton;
    private javax.swing.JLabel doctorsCountLabel;
    private javax.swing.JLabel doctorsTitleLabel;
    private javax.swing.JPanel headerPanel;
    private javax.swing.JLabel headerTitle;
    private javax.swing.JLabel hospitalTitleLabel;
    private javax.swing.JButton logoutButton;
    private javax.swing.JLabel lowStockCountLabel;
    private javax.swing.JLabel lowStockTitleLabel;
    private javax.swing.JButton medicalRecordsButton;
    private javax.swing.JButton patientsButton;
    private javax.swing.JPanel patientsCard;
    private javax.swing.JLabel patientsCountLabel;
    private javax.swing.JLabel patientsTitleLabel;
    private javax.swing.JLabel paymentsCountLabel;
    private javax.swing.JLabel paymentsTitleLabel;
    private javax.swing.JButton pharmacyButton;
    private javax.swing.JButton queueButton;
    private javax.swing.JLabel recentActivityDataLabel;
    private javax.swing.JPanel recentActivityPanel;
    private javax.swing.JScrollPane recentActivityScrollPane;
    private javax.swing.JTable recentActivityTable;
    private javax.swing.JLabel recentActivityTitleLabel;
    private javax.swing.JButton reportsButton;
    private javax.swing.JLabel revenueCountLabel;
    private javax.swing.JLabel revenueTitleLabel;
    private javax.swing.JPanel sidebarPanel;
    private javax.swing.JLabel userLabel;
    private javax.swing.JButton usersButton;
    private javax.swing.JLabel waitingCountLabel;
    private javax.swing.JLabel waitingTitleLabel;
    // End of variables declaration//GEN-END:variables
}
