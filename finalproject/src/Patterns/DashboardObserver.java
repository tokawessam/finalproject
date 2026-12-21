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

public class DashboardObserver implements QueueObserver {

    @Override
    public void onPatientAdded(QueueEntry entry) {

        System.out.println("Dashboard: Patient added to queue: "
                + entry.getPatient().getName());
    }

    @Override
    public void onPatientCalled(QueueEntry entry) {

        System.out.println("Dashboard: Patient called: "
                + entry.getPatient().getName());
    }
    @Override
public void onPatientCompleted(Model.QueueEntry entry) {
    // Refresh the queue display here
}
}