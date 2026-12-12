/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Model;

/**
 *
 * @author lenovo
 */


public class ReceptionistUser extends User {

    private static final long serialVersionUID = 1L;

    public ReceptionistUser(String id, String username,
                            String password, String name) {
        super(id, username, password, name);
    }

    @Override
    public String getRole() {
        return "RECEPTIONIST";
    }
}