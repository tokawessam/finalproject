/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Model;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 *
 * @author moham
 */

public class ActivityLog implements Serializable {

    private String activity;
    private String details;
    private LocalDateTime dateTime;

    public ActivityLog(String activity, String details) {
        this.activity = activity;
        this.details = details;
        this.dateTime = LocalDateTime.now();
    }

    public String getActivity() {
        return activity;
    }

    public String getDetails() {
        return details;
    }

    public LocalDateTime getDateTime() {
        return dateTime;
    }
}
