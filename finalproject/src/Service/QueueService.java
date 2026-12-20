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
import Model.QueueStatus;
import Repository.FileRepository;
import Patterns.QueueObserver;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class QueueService {

    private FileRepository<QueueEntry> repository;
    private List<QueueObserver> observers = new ArrayList<>();

    public QueueService() {
        repository = new FileRepository<>("queue.dat");
    }

    public void addObserver(QueueObserver observer) {
        if (observer != null && !observers.contains(observer)) {
            observers.add(observer);
        }
    }

    public void removeObserver(QueueObserver observer) {
        observers.remove(observer);
    }

    private void notifyPatientAdded(QueueEntry entry) {
        for (QueueObserver observer : observers) {
            observer.onPatientAdded(entry);
        }
    }

    private void notifyPatientCalled(QueueEntry entry) {
        for (QueueObserver observer : observers) {
            observer.onPatientCalled(entry);
        }
    }

    public String generateNextToken() {

        int highestNumber = 0;

        for (QueueEntry entry : repository.findAll()) {

            String token = entry.getToken();

            if (token != null && token.matches("Q\\d+")) {

                int number = Integer.parseInt(token.substring(1));

                if (number > highestNumber) {
                    highestNumber = number;
                }
            }
        }

        return String.format("Q%03d", highestNumber + 1);
    }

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
        notifyPatientAdded(entry);

        return true;
    }

    public List<QueueEntry> getAllEntries() {
        return repository.findAll();
    }

    public List<QueueEntry> getWaitingPatients() {

        List<QueueEntry> waiting = new ArrayList<>();

        for (QueueEntry entry : repository.findAll()) {
            if (entry.getStatus() == QueueStatus.WAITING) {
                waiting.add(entry);
            }
        }

        waiting.sort(
                Comparator.comparingInt(
                        (QueueEntry entry) -> getPriorityValue(entry.getPriority())
                ).thenComparing(QueueEntry::getCheckInTime)
        );

        return waiting;
    }

    public List<QueueEntry> getCalledPatients() {
        return getEntriesByStatus(QueueStatus.CALLED);
    }

    public List<QueueEntry> getInServicePatients() {
        return getEntriesByStatus(QueueStatus.IN_SERVICE);
    }

    private List<QueueEntry> getEntriesByStatus(QueueStatus status) {

        List<QueueEntry> result = new ArrayList<>();

        for (QueueEntry entry : repository.findAll()) {
            if (entry.getStatus() == status) {
                result.add(entry);
            }
        }

        return result;
    }

    private int getPriorityValue(Priority priority) {

        if (priority == Priority.URGENT) {
            return 1;
        }

        if (priority == Priority.HIGH) {
            return 2;
        }

        return 3;
    }

    public QueueEntry callNextPatient() {

        List<QueueEntry> waiting = getWaitingPatients();

        if (waiting.isEmpty()) {
            return null;
        }

        QueueEntry nextPatient = waiting.get(0);

        nextPatient.callPatient();

        boolean updated = updateEntry(nextPatient);

        if (updated) {
            notifyPatientCalled(nextPatient);
            return nextPatient;
        }

        return null;
    }

    public boolean startService(String token) {

        QueueEntry entry = findEntryByToken(token);

        if (entry == null || entry.getStatus() != QueueStatus.CALLED) {
            return false;
        }

        entry.startService();

        return updateEntry(entry);
    }

    public boolean markNoShow(String token) {

        QueueEntry entry = findEntryByToken(token);

        if (entry == null || entry.getStatus() != QueueStatus.CALLED) {
            return false;
        }

        entry.markNoShow();

        return updateEntry(entry);
    }

    public boolean completeService(String token) {

        QueueEntry entry = findEntryByToken(token);

        if (entry == null || entry.getStatus() != QueueStatus.IN_SERVICE) {
            return false;
        }

        entry.complete();

        return updateEntry(entry);
    }

    public QueueEntry findEntryByToken(String token) {

        if (token == null) {
            return null;
        }

        for (QueueEntry entry : repository.findAll()) {
            if (entry.getToken().equals(token)) {
                return entry;
            }
        }

        return null;
    }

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
