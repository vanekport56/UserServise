package controller;

import service.UserService;
import until.HibernateUtil;

import java.util.Scanner;

public class UserController {
    private final UserService userService;
    private final Scanner scanner = new Scanner(System.in);

    public UserController(UserService userService) {
        this.userService = userService;
    }

    public void run() {
        boolean run = true;
        while (run) {
            printMenu();
            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1" -> userService.createUser(scanner);
                case "2" -> userService.listUsers();
                case "3" -> userService.getUser(scanner);
                case "4" -> userService.updateUser(scanner);
                case "5" -> userService.deleteUser(scanner);
                case "6" -> userService.openUI();
                case "0" -> run = false;
                default -> System.out.println("Unknown option");
            }
        }
        HibernateUtil.shutdown();
        scanner.close();
        System.out.println("Application stopped.");
    }

    private void printMenu() {
        System.out.println("\n--- User Service ---");
        System.out.println("1. Create user");
        System.out.println("2. List users");
        System.out.println("3. Get user by id");
        System.out.println("4. Update user");
        System.out.println("5. Delete user");
        System.out.println("6. Open in app");
        System.out.println("0. Exit");
        System.out.print("Select: ");
    }
}