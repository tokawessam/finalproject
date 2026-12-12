/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Model;

/**
 *
 * @author lenovo
 */

import java.io.Serializable;

public interface AppointmentState extends Serializable {

    AppointmentStatus getStatus();

    void checkIn(Appointment appointment);

    void startConsultation(Appointment appointment);

    void complete(Appointment appointment);

    void cancel(Appointment appointment);

    void markNoShow(Appointment appointment);
}