/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Service;

import Model.*;
import Patterns.*;
import Repository.FileRepository;

import java.util.List;

/**
 *
 * @author moham
 */
public class UserService {

    private FileRepository<User> repository;

    public UserService() {
        repository = new FileRepository<>("users.dat");
    }

    // Create the correct factory according to the selected role
    private UserFactory getFactory(String role) {

        switch (role.toUpperCase()) {

            case "ADMIN":
            case "ADMINISTRATOR":
                return new AdminFactory();

            case "RECEPTIONIST":
                return new ReceptionistFactory();

            case "DOCTOR":
                return new DoctorFactory();

            case "PHARMACIST":
                return new PharmacistFactory();

            case "ACCOUNTANT":
                return new AccountantFactory();

            default:
                return null;
        }
    }

    // Register a new user
    public boolean addUser(
            String id,
            String username,
            String password,
            String fullName,
            String role) {

        if (id == null || username == null
                || password == null || fullName == null
                || role == null) {
            return false;
        }

        if (id.trim().isEmpty()
                || username.trim().isEmpty()
                || password.isEmpty()
                || fullName.trim().isEmpty()) {
            return false;
        }

        if (findUserByUsername(username) != null) {
            return false;
        }

        UserFactory factory = getFactory(role);

        if (factory == null) {
            return false;
        }

        User user = factory.createUser(
                id,
                username.trim(),
                password,
                fullName.trim()
        );

        repository.add(user);

        return true;
    }

    // Find user by username
    public User findUserByUsername(String username) {

        if (username == null) {
            return null;
        }

        for (User user : repository.findAll()) {

            if (user.getUsername().equalsIgnoreCase(
                    username.trim())) {
                return user;
            }
        }

        return null;
    }

    // Authenticate user
    public User authenticate(
            String username, String password, String selectedRole) {

        if (username == null || password == null || selectedRole == null) {
            return null;
        }

        User user = findUserByUsername(username);

        if (user == null) {
            return null;
        }

        if (!user.getPassword().equals(password)) {
            return null;
        }

        UserFactory factory = getFactory(selectedRole);

        if (factory == null) {
            return null;
        }

        // Create a user with the selected role
        return factory.createUser(
                user.getUserId(),
                user.getUsername(),
                user.getPassword(),
                user.getFullName()
        );
    }

    // Get all registered users
    public List<User> getAllUsers() {
        return repository.findAll();
    }
}
