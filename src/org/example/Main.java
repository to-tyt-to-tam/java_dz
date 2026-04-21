package org.example;

import org.example.controller.ATM;
import org.example.domain.User;
import org.example.exception.*;
import org.example.repository.UserRepository;
import org.example.service.AccountService;
import org.example.service.UserService;

import java.util.Scanner;

/**
 * Точка входа в приложение.
 * Запрашивает у пользователя авторизацию или регистрацию,
 * после успешного входа запускает банкомат для данного пользователя.
 */

public class Main {

    public static void main(String[] args) {
        // Инициализация зависимостей
        UserRepository userRepository = new UserRepository();
        UserService userService = new UserService(userRepository);
        Scanner scanner = new Scanner(System.in);

        User currentUser = null;

        // Цикл авторизации/регистрации (после регистрации возврат к этому циклу, при успешной авторизации - вход в меню
        while (currentUser == null) {
            System.out.println("\n=== Welcome to ATM System ===");
            System.out.println("1. Sign in");
            System.out.println("2. Sign up");
            System.out.print("Choose option: ");

            int choice = readInt(scanner);
            scanner.nextLine(); // consume newline

            switch (choice) {
                case 1 -> {
                    System.out.print("Login: ");
                    String login = scanner.nextLine();
                    System.out.print("Password: ");
                    String password = scanner.nextLine();
                    try {
                        currentUser = userService.authenticate(login, password);
                        System.out.println("Login successful! Welcome, " + login + ".");
                    } catch (UserLoginNotFoundException | InvalidPasswordException e) {
                        System.out.println("Authentication failed: " + e.getMessage());
                    }
                }
                case 2 -> {
                    System.out.print("Choose login: ");
                    String login = scanner.nextLine();
                    System.out.print("Choose password: ");
                    String password = scanner.nextLine();
                    try {
                        userService.register(login, password);
                        System.out.println("Registration successful! You can now sign in.");
                        // Не присваиваем currentUser, остаёмся в цикле
                    } catch (UserAlreadyExistsException | InvalidLoginOrPasswordException e) {
                        System.out.println("Registration failed: " + e.getMessage());
                    }
                }
                default -> System.out.println("Invalid option. Please enter 1 or 2.");
            }
        }

        // scanner.close(); если удалить сканер, ATM не сможет работать в той же консоли

        AccountService accountService = new AccountService();
        ATM atm = new ATM(currentUser, accountService);
        atm.showMenu();
    }

    private static int readInt(Scanner scanner) {
        while (!scanner.hasNextInt()) {
            System.out.print("Please enter a number: ");
            scanner.next();
        }
        return scanner.nextInt();
    }
}
// v.2