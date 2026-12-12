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

public class ReceptionistFactory extends UserFactory {

    @Override
    public User createUser(String id, String username,
                           String password, String name) {

        return new ReceptionistUser(id, username, password, name);
    }
}