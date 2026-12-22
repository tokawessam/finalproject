/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Service;

import Model.*;
import Patterns.*;
import Repository.Repository;
import Repository.FileRepository;

import java.util.List;

public class UserService {

    private final Repository<User> repository;

    public UserService() {
        this(new FileRepository<>("users.dat"));
    }

    public UserService(Repository<User> repository) {
        if (repository == null) {
            throw new IllegalArgumentException("Repository cannot be null.");
        }
        this.repository = repository;
    }

    // Create the correct factory according to the selected role
    private UserFactory getFactory(String role) {

        if (role == null) {
            return null;
        }

        switch (role.trim().toUpperCase()) {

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

    // Normalize roles for comparison
    private String normalizeRole(String role) {

        if (role == null) {
            return "";
        }

        String normalized = role.trim().toUpperCase();

        if (normalized.equals("ADMINISTRATOR")) {
            return "ADMIN";
        }

        return normalized;
    }

    // Register a new user without a linked doctor record.
    public boolean addUser(
            String id,
            String username,
            String password,
            String fullName,
            String role) {

        return addUser(id, username, password, fullName, role, null);
    }

// Register a user, optionally linking a doctor account to a Doctor record.
    public boolean addUser(
            String id,
            String username,
            String password,
            String fullName,
            String role,
            String doctorId) {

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

        if (findUserByUsername(username) != null
                || findUserById(id) != null) {
            return false;
        }

        UserFactory factory = getFactory(role);

        if (factory == null) {
            return false;
        }

        User user = factory.createUser(
                id.trim(),
                username.trim(),
                password,
                fullName.trim()
        );

        if (user == null) {
            return false;
        }

        if (doctorId != null && !doctorId.trim().isEmpty()) {

            if (!(user instanceof DoctorUser)) {
                return false;
            }

            ((DoctorUser) user).setDoctorId(doctorId.trim());
        }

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

    // Find user by ID
    public User findUserById(String id) {

        if (id == null) {
            return null;
        }

        for (User user : repository.findAll()) {

            if (user.getUserId().equalsIgnoreCase(id.trim())) {
                return user;
            }
        }

        return null;
    }

    // Authenticate user
    public User authenticate(
            String username,
            String password,
            String selectedRole) {

        if (username == null
                || password == null
                || selectedRole == null) {

            return null;
        }

        User user = findUserByUsername(username);

        if (user == null) {
            return null;
        }

        if (!user.getPassword().equals(password)) {
            return null;
        }

        // Verify the actual role of the saved user
        String actualRole = normalizeRole(user.getRole());

        String requestedRole = normalizeRole(selectedRole);

        if (!actualRole.equals(requestedRole)) {
            return null;
        }

        // Return the actual saved user, not a newly created user
        return user;
    }

    // Get all registered users
    public List<User> getAllUsers() {

        return repository.findAll();
    }

    // Delete user
    public boolean deleteUser(String userId) {

        User user = findUserById(userId);

        if (user == null) {
            return false;
        }

        List<User> users = repository.findAll();

        users.removeIf(existing
                -> existing.getUserId().equalsIgnoreCase(userId.trim())
        );

        repository.saveAll(users);

        return true;
    }

    public void ensureDefaultUsers() {

        ensureUserRole("toka", "RECEPTIONIST");
        ensureUserRole("jana", "DOCTOR");
        ensureUserRole("farida", "PHARMACIST");
        ensureUserRole("hossam", "ACCOUNTANT");
    }

    private void ensureUserRole(String username, String correctRole) {

        User existing = findUserByUsername(username);

        if (existing == null) {
            System.out.println("User not found: " + username);
            return;
        }

        if (normalizeRole(existing.getRole()).equals(correctRole)) {
            return;
        }

        // Preserve existing account information.
        String id = existing.getUserId();
        String name = existing.getFullName();
        String password = existing.getPassword();

        // Remove the old account using its unique ID.
        List<User> users = repository.findAll();

        users.removeIf(user
                -> user.getUserId().equalsIgnoreCase(id)
        );

        repository.saveAll(users);

        // Recreate the account with its original information.
        boolean success = addUser(
                id,
                username,
                password,
                name,
                correctRole
        );

        if (success) {
            System.out.println(
                    username + " role changed to " + correctRole
            );
        } else {
            System.out.println(
                    "Could not update role for " + username
            );
        }
    }
}
