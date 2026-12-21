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

public interface QueueObserver {

    void onPatientAdded(QueueEntry entry);

    void onPatientCalled(QueueEntry entry);

    void onPatientCompleted(QueueEntry entry);
}
