package org.example;

import org.example.dao.UserDao;
import org.example.dao.UserDaoImp;
import org.example.model.User;
import org.example.util.HibernateUtil;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

public class Main {
    private static final UserDao userDao = new UserDaoImp();
    private static final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        System.out.println("User Service запущен. Выберите действие:");

        try {
            while (true) {
                printMenu();
                int choice = getUserChoice();

                switch (choice) {
                    case 1 -> createUser();
                    case 2 -> findUserById();
                    case 3 -> showAllUsers();
                    case 4 -> updateUser();
                    case 5 -> deleteUser();
                    case 6 -> {
                        System.out.println("До свидания!");
                        System.exit(0);
                    }
                    default -> System.out.println("Неверный выбор. Попробуйте снова.");
                }
            }
        } finally {
            HibernateUtil.shutdown();
        }
    }

    private static void printMenu() {
        System.out.println("\n1. Создать пользователя");
        System.out.println("2. Найти пользователя по ID");
        System.out.println("3. Показать всех пользователей");
        System.out.println("4. Обновить пользователя");
        System.out.println("5. Удалить пользователя");
        System.out.println("6. Выход");
        System.out.print("Выберите действие: ");
    }

    private static int getUserChoice() {
        try {
            return Integer.parseInt(scanner.nextLine());
        } catch (NumberFormatException e) {
            return -1; // Некорректный ввод
        }
    }

    private static void createUser() {
        System.out.print("Имя: ");
        String name = scanner.nextLine();

        System.out.print("Email: ");
        String email = scanner.nextLine();

        System.out.print("Возраст: ");
        int age = Integer.parseInt(scanner.nextLine());

        User user = new User();
        user.setName(name);
        user.setEmail(email);
        user.setAge(age);
        user.setCreatedAt(LocalDateTime.now());

        userDao.create(user);
        System.out.println("Пользователь создан!");
    }

    private static void findUserById() {
        System.out.print("ID пользователя: ");
        Long id = Long.parseLong(scanner.nextLine());

        Optional<User> user = userDao.findById(id);
        if (user.isPresent()) {
            System.out.println("Найден пользователь: " + user.get());
        } else {
            System.out.println("Пользователь не найден.");
        }
    }

    private static void showAllUsers() {
        List<User> users = userDao.findAll();
        if (users.isEmpty()) {
            System.out.println("Нет пользователей в базе.");
        } else {
            System.out.println("Список пользователей:");
            for (User user : users) {
                System.out.println(user);
            }
        }
    }

    private static void updateUser() {
        System.out.print("ID пользователя для обновления: ");
        Long id = Long.parseLong(scanner.nextLine());

        Optional<User> existingUser = userDao.findById(id);
        if (existingUser.isEmpty()) {
            System.out.println("Пользователь не найден.");
            return;
        }

        System.out.print("Новое имя: ");
        String name = scanner.nextLine();

        System.out.print("Новый email: ");
        String email = scanner.nextLine();

        System.out.print("Новый возраст: ");
        int age = Integer.parseInt(scanner.nextLine());

        User updatedUser = existingUser.get();
        updatedUser.setName(name);
        updatedUser.setEmail(email);
        updatedUser.setAge(age);

        userDao.update(updatedUser);
        System.out.println("Пользователь обновлён!");
    }

    private static void deleteUser() {
        System.out.print("ID пользователя для удаления: ");
        Long id = Long.parseLong(scanner.nextLine());

        userDao.delete(id);
        System.out.println("Пользователь удалён!");
    }
}
