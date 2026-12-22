/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package Patterns;

import Model.QueueEntry;
import javax.swing.SwingUtilities;

public class DashboardObserver implements QueueObserver {

    private final Runnable dashboardRefresh;

    public DashboardObserver(Runnable dashboardRefresh) {
        if (dashboardRefresh == null) {
            throw new IllegalArgumentException(
                "Dashboard refresh callback cannot be null."
            );
        }

        this.dashboardRefresh = dashboardRefresh;
    }

    private void refreshDashboard() {
        SwingUtilities.invokeLater(dashboardRefresh);
    }

    @Override
    public void onPatientAdded(QueueEntry entry) {
        refreshDashboard();
    }

    @Override
    public void onPatientCalled(QueueEntry entry) {
        refreshDashboard();
    }

    @Override
    public void onPatientCompleted(QueueEntry entry) {
        refreshDashboard();
    }
}
