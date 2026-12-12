/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Service;

/**
 *
 * @author lenovo
 */

import Model.QueueEntry;
import Model.Priority;
import Repository.FileRepository;
import Patterns.QueueObserver;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class QueueService {

    private FileRepository<QueueEntry> repository;

    // Observer Pattern
    private List<QueueObserver> observers = new ArrayList<>();

    public QueueService() {
        repository = new FileRepository<>("queue.dat");
    }

    // Add Observer
    public void addObserver(QueueObserver observer) {
        if (observer != null && !observers.contains(observer)) {
            observers.add(observer);
        }
    }

    // Remove Observer
    public void removeObserver(QueueObserver observer) {
        observers.remove(observer);
    }

    // Notify Observers when a patient is added
    private void notifyPatientAdded(QueueEntry entry) {
        for (QueueObserver observer : observers) {
            observer.onPatientAdded(entry);
        }
    }

    // Notify Observers when a patient is called
    private void notifyPatientCalled(QueueEntry entry) {
        for (QueueObserver observer : observers) {
            observer.onPatientCalled(entry);
        }
    }

    // Add Patient to Queue
    public boolean addToQueue(QueueEntry entry) {

        if (entry == null || entry.getToken() == null) {
            return false;
        }

        if (entry.getPatient() == null || entry.getDoctor() == null) {
            return false;
        }

        for (QueueEntry existing : repository.findAll()) {
            if (existing.getToken().equals(entry.getToken())) {
                return false;
            }
        }

        repository.add(entry);

        // Observer notification
        notifyPatientAdded(entry);

        return true;
    }

    // Get All Queue Entries
    public List<QueueEntry> getAllEntries() {
        return repository.findAll();
    }

    // Get Waiting Patients
    public List<QueueEntry> getWaitingPatients() {

        List<QueueEntry> waiting = new ArrayList<>();

        for (QueueEntry entry : repository.findAll()) {
            if (!entry.isCalled()) {
                waiting.add(entry);
            }
        }

        waiting.sort(
                Comparator.comparingInt(
                        (QueueEntry entry) -> getPriorityValue(entry.getPriority())
                ).thenComparing(
                        entry -> entry.getCheckInTime()
                )
        );

        return waiting;
    }

    // Determine Priority
    private int getPriorityValue(Priority priority) {

        if (priority == Priority.URGENT) {
            return 1;
        }

        if (priority == Priority.HIGH) {
            return 2;
        }

        return 3;
    }

    // Call Next Patient
    public QueueEntry callNextPatient() {

        List<QueueEntry> waiting = getWaitingPatients();

        if (waiting.isEmpty()) {
            return null;
        }

        QueueEntry nextPatient = waiting.get(0);

        nextPatient.callPatient();

        boolean updated = updateEntry(nextPatient);

        // Notify Observers only if the update succeeds
        if (updated) {
            notifyPatientCalled(nextPatient);
            return nextPatient;
        }

        return null;
    }

    // Update Queue Entry
    public boolean updateEntry(QueueEntry updatedEntry) {

        if (updatedEntry == null) {
            return false;
        }

        List<QueueEntry> entries = repository.findAll();

        for (int i = 0; i < entries.size(); i++) {

            if (entries.get(i).getToken().equals(updatedEntry.getToken())) {

                entries.set(i, updatedEntry);

                repository.saveAll(entries);

                return true;
            }
        }

        return false;
    }

    // Remove Patient from Queue
    public boolean removeFromQueue(String token) {

        if (token == null) {
            return false;
        }

        List<QueueEntry> entries = repository.findAll();

        boolean removed = entries.removeIf(
                entry -> entry.getToken().equals(token)
        );

        if (removed) {
            repository.saveAll(entries);
        }

        return removed;
    }
}