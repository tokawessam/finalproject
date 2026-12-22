/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Service;

import Model.ActivityLog;
import Repository.FileRepository;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author moham
 */
public class ActivityLogService {

    private final FileRepository<ActivityLog> repository
            = new FileRepository<>("activity_logs.dat");

    public void logActivity(String activity, String details) {
        List<ActivityLog> logs = repository.findAll();

        logs.add(new ActivityLog(activity, details));

        repository.saveAll(logs);
    }

    public List<ActivityLog> getRecentActivities() {
        List<ActivityLog> logs = repository.findAll();

        List<ActivityLog> recent = new ArrayList<>(logs);

        recent.sort((a, b)
                -> b.getDateTime().compareTo(a.getDateTime())
        );

        return recent;
    }
}
