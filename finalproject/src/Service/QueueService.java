/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Service;

import Model.QueueEntry;
import Model.Priority;
import Model.QueueStatus;
import Repository.Repository;
import Repository.FileRepository;
import Patterns.QueueObserver;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class QueueService {

    private final Repository<QueueEntry> repository;
private List<QueueObserver> observers = new ArrayList<>();

public QueueService() {
    this(new FileRepository<>("queue.dat"));
}

public QueueService(Repository<QueueEntry> repository) {
    if (repository == null) {
        throw new IllegalArgumentException("Repository cannot be null.");
    }
    this.repository = repository;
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

private void notifyPatientCompleted(QueueEntry entry) {
    for (QueueObserver observer : observers) {
        observer.onPatientCompleted(entry);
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

        if (entry == null || entry.getToken() == null
                || entry.getPatient() == null
                || entry.getDoctor() == null) {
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
        return getWaitingPatients(null);
    }

    public List<QueueEntry> getWaitingPatients(String doctorId) {

        List<QueueEntry> waiting = new ArrayList<>();

        for (QueueEntry entry : repository.findAll()) {

            if (entry.getStatus() == QueueStatus.WAITING
                    && belongsToDoctor(entry, doctorId)) {

                waiting.add(entry);
            }
        }

        waiting.sort(
                Comparator.comparingInt(
                        (QueueEntry entry) ->
                                getPriorityValue(entry.getPriority())
                ).thenComparing(QueueEntry::getCheckInTime)
        );

        return waiting;
    }

    public List<QueueEntry> getCalledPatients() {
        return getCalledPatients(null);
    }

    public List<QueueEntry> getCalledPatients(String doctorId) {

        return getEntriesByStatus(QueueStatus.CALLED, doctorId);
    }

    public List<QueueEntry> getInServicePatients() {
        return getInServicePatients(null);
    }

    public List<QueueEntry> getInServicePatients(String doctorId) {

        return getEntriesByStatus(QueueStatus.IN_SERVICE, doctorId);
    }

    private List<QueueEntry> getEntriesByStatus(QueueStatus status) {
        return getEntriesByStatus(status, null);
    }

    private List<QueueEntry> getEntriesByStatus(
            QueueStatus status,
            String doctorId) {

        List<QueueEntry> result = new ArrayList<>();

        for (QueueEntry entry : repository.findAll()) {

            if (entry.getStatus() == status
                    && belongsToDoctor(entry, doctorId)) {

                result.add(entry);
            }
        }

        return result;
    }

    private boolean belongsToDoctor(
            QueueEntry entry,
            String doctorId) {

        if (doctorId == null) {
            return true;
        }

        return entry != null
                && entry.getDoctor() != null
                && doctorId.equals(entry.getDoctor().getId());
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
        return callNextPatient(null);
    }

    public QueueEntry callNextPatient(String doctorId) {

        List<QueueEntry> waiting = getWaitingPatients(doctorId);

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

    boolean updated = updateEntry(entry);

    if (updated) {
        notifyPatientCompleted(entry);
    }

    return updated;
}


    public QueueEntry findActiveEntry(
            String patientId,
            String doctorId) {

        if (patientId == null || doctorId == null) {
            return null;
        }

        for (QueueEntry entry : repository.findAll()) {

            if (entry == null
                    || entry.getPatient() == null
                    || entry.getDoctor() == null) {
                continue;
            }

            boolean samePatient =
                    patientId.equals(entry.getPatient().getId());

            boolean sameDoctor =
                    doctorId.equals(entry.getDoctor().getId());

            QueueStatus status = entry.getStatus();

            if (samePatient && sameDoctor
                    && (status == QueueStatus.CALLED
                    || status == QueueStatus.IN_SERVICE)) {

                return entry;
            }
        }

        return null;
    }

    public boolean completeForPatientAndDoctor(
            String patientId,
            String doctorId) {

        QueueEntry entry =
                findActiveEntry(patientId, doctorId);

        if (entry == null) {
            return true;
        }

        if (entry.getStatus() == QueueStatus.CALLED) {

            if (!startService(entry.getToken())) {
                return false;
            }
        }

        return completeService(entry.getToken());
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

            if (entries.get(i).getToken()
                    .equals(updatedEntry.getToken())) {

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