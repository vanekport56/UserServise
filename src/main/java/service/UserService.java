package service;

import app.UserApp;
import repository.UserRepository;
import lombok.extern.slf4j.Slf4j;
import model.User;

import java.util.List;
import java.util.Optional;
import java.util.Scanner;

@Slf4j
public class UserService {
    private final UserRepository userRepository;
    private final UserValidator validator;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
        this.validator = new UserValidator(userRepository);
    }

    public void createUser(Scanner scanner) {
        try {
            System.out.print("Name: ");
            String name = scanner.nextLine();
            validator.validateName(name);

            String email;
            while (true) {
                System.out.print("Email: ");
                email = scanner.nextLine();
                try {
                    validator.validateEmail(email);
                    break;
                } catch (IllegalArgumentException e) {
                    System.out.println(e.getMessage());
                    log.warn(e.getMessage());
                }
            }

            Integer age = readIntegerInput(scanner, "Age: ");
            validator.validateAge(age);

            User user = new User(name, email, age);
            userRepository.save(user);
            System.out.println("Created: " + user);
            log.info("User created: {}", user);
        } catch (Exception e) {
            log.error("Failed to create user", e);
            System.out.println("Failed to create user: " + e.getMessage());
        }
    }

    private Integer readIntegerInput(Scanner scanner, String prompt) {
        Integer value = null;
        while (value == null) {
            System.out.print(prompt);
            String input = scanner.nextLine();
            try {
                value = Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Age must be a number!");
                log.warn("Invalid number input: {}", input);
            }
        }
        return value;
    }

    public void listUsers() {
        try {
            List<User> users = userRepository.findAll();
            if (users.isEmpty()) {
                System.out.println("No users found.");
                log.info("No users found in the database.");
            } else {
                users.forEach(System.out::println);
                log.info("Listed {} users.", users.size());
            }
        } catch (Exception e) {
            log.error("Failed to list users", e);
            System.out.println("Failed to list users: " + e.getMessage());
        }
    }

    public void getUser(Scanner scanner) {
        try {
            Long id = readLong(scanner, "Id: ");
            Optional<User> user = userRepository.findById(id);
            if (user.isPresent()) {
                System.out.println(user.get());
                log.info("Retrieved user: {}", user.get());
            } else {
                System.out.println("User not found.");
                log.warn("User with id {} not found.", id);
            }
        } catch (Exception e) {
            log.error("Failed to get user", e);
            System.out.println("Failed to get user: " + e.getMessage());
        }
    }

    public void updateUser(Scanner scanner) {
        try {
            Long id = readLong(scanner, "Id: ");
            Optional<User> opt = userRepository.findById(id);
            if (opt.isEmpty()) {
                System.out.println("User not found.");
                log.warn("Attempted to update user with id {} but it does not exist.", id);
                return;
            }

            User user = opt.get();

            System.out.print("New name (empty to skip): ");
            String name = scanner.nextLine();
            if (!name.isBlank()) {
                validator.validateName(name);
                user.setName(name);
            }

            System.out.print("New email (empty to skip): ");
            String email = scanner.nextLine();
            if (!email.isBlank()) {
                validator.validateEmail(email, user.getId());
                user.setEmail(email);
            }

            System.out.print("New age (empty to skip): ");
            String ageInput = scanner.nextLine();
            if (!ageInput.isBlank()) {
                try {
                    Integer age = Integer.parseInt(ageInput);
                    validator.validateAge(age);
                    user.setAge(age);
                } catch (NumberFormatException e) {
                    System.out.println("Error: Please enter a number for age.");
                    log.warn("Invalid age input during update: {}", ageInput);
                    return;
                }
            }

            userRepository.update(user);
            System.out.println("Updated: " + user);
            log.info("User updated: {}", user);
        } catch (Exception e) {
            log.error("Failed to update user", e);
            System.out.println("Failed to update user: " + e.getMessage());
        }
    }

    public void deleteUser(Scanner scanner) {
        try {
            Long id = readLong(scanner, "Id: ");
            boolean deleted = userRepository.delete(id);
            if (deleted) {
                System.out.println("Deleted.");
                log.info("User with id {} deleted.", id);
            } else {
                System.out.println("User not found.");
                log.warn("Attempted to delete user with id {} but it was not found.", id);
            }
        } catch (Exception e) {
            log.error("Failed to delete user", e);
            System.out.println("Failed to delete user: " + e.getMessage());
        }
    }

    public void openUI() {
        try {
            UserApp.open();
        } catch (Exception e) {
            log.error("Failed to open GUI", e);
            System.out.println("Failed to open GUI: " + e.getMessage());
        }
    }

    private Long readLong(Scanner scanner, String prompt) {
        Long value = null;
        while (value == null) {
            System.out.print(prompt);
            String input = scanner.nextLine();
            try {
                value = Long.parseLong(input);
            } catch (NumberFormatException e) {
                System.out.println("Error: Please enter a number.");
                log.warn("Invalid number input: {}", input);
            }
        }
        return value;
    }
}
