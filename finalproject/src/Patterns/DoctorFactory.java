/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Patterns;

/**
 *
 * @author lenovo
 */

import Model.*;

public class DoctorFactory extends UserFactory {

    @Override
    public User createUser(String id, String username,
                           String password, String name) {

        return new DoctorUser(id, username, password, name);
    }
}
