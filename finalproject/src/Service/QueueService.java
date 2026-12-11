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

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class QueueService {

    private FileRepository<QueueEntry> repository;

    public QueueService() {
        repository = new FileRepository<>("queue.dat");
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
        return true;
    }

    public List<QueueEntry> getAllEntries() {
        return repository.findAll();
    }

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

        updateEntry(nextPatient);

        return nextPatient;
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
