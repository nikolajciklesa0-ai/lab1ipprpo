package gstu.autosalon.ui.console;

import gstu.autosalon.dao.DAOFactory;
import gstu.autosalon.model.Car;
import gstu.autosalon.model.Client;

import java.util.List;
import java.util.Scanner;

public class ConsoleUI {
    private Scanner scanner;

    public ConsoleUI() {
        this.scanner = new Scanner(System.in);
    }

    public void run() {
        System.out.println("=== АВТОСАЛОН - КОНСОЛЬНЫЙ ИНТЕРФЕЙС ===");

        while (true) {
            printMenu();
            int choice = getIntInput("Выберите действие: ");

            try {
                switch (choice) {
                    case 1:
                        showAllCars();
                        break;
                    case 2:
                        showAllClients();
                        break;
                    case 3:
                        searchCarsByBrand();
                        break;
                    case 4:
                        searchClientsByBudget();
                        break;
                    case 5:
                        addNewCar();
                        break;
                    case 6:
                        addNewClient();
                        break;
                    case 0:
                        System.out.println("Выход из программы...");
                        return;
                    default:
                        System.out.println("Неверный выбор!");
                }
            } catch (Exception e) {
                System.out.println("Ошибка: " + e.getMessage());
            }

            System.out.println("\nНажмите Enter для продолжения...");
            scanner.nextLine();
        }
    }

    private void printMenu() {
        System.out.println("\n=== ГЛАВНОЕ МЕНЮ ===");
        System.out.println("1. Показать все автомобили");
        System.out.println("2. Показать всех клиентов");
        System.out.println("3. Поиск автомобилей по марке");
        System.out.println("4. Поиск клиентов по бюджету");
        System.out.println("5. Добавить новый автомобиль");
        System.out.println("6. Добавить нового клиента");
        System.out.println("0. Выход");
    }

    private void showAllCars() {
        try {
            List<Car> cars = DAOFactory.getCarDAO().getAllCars();

            System.out.println("\n=== ВСЕ АВТОМОБИЛИ ===");
            if (cars.isEmpty()) {
                System.out.println("Автомобили не найдены");
            } else {
                System.out.printf("%-4s %-15s %-15s %-6s %-10s %-12s %s%n",
                        "ID", "Марка", "Модель", "Год", "Цвет", "Цена", "В наличии");
                System.out.println("--------------------------------------------------------------------------------");

                for (Car car : cars) {
                    System.out.printf("%-4d %-15s %-15s %-6d %-10s %-11.2f %s%n",
                            car.getId(),
                            car.getBrand(),
                            car.getModel(),
                            car.getYear(),
                            car.getColor(),
                            car.getPrice(),
                            car.isAvailable() ? "Да" : "Нет");
                }
            }
        } catch (Exception e) {
            System.out.println("Ошибка при загрузке автомобилей: " + e.getMessage());
        }
    }

    private void showAllClients() {
        try {
            List<Client> clients = DAOFactory.getClientDAO().getAllClients();

            System.out.println("\n=== ВСЕ КЛИЕНТЫ ===");
            if (clients.isEmpty()) {
                System.out.println("Клиенты не найдены");
            } else {
                System.out.printf("%-4s %-15s %-15s %-20s %-15s %s%n",
                        "ID", "Имя", "Фамилия", "Email", "Телефон", "Бюджет");
                System.out.println("----------------------------------------------------------------------------------------");

                for (Client client : clients) {
                    System.out.printf("%-4d %-15s %-15s %-20s %-15s %.2f%n",
                            client.getId(),
                            client.getFirstName(),
                            client.getLastName(),
                            client.getEmail() != null ? client.getEmail() : "-",
                            client.getPhone() != null ? client.getPhone() : "-",
                            client.getBudget());
                }
            }
        } catch (Exception e) {
            System.out.println("Ошибка при загрузке клиентов: " + e.getMessage());
        }
    }

    private void searchCarsByBrand() {
        System.out.print("\nВведите марку автомобиля для поиска: ");
        String brand = scanner.nextLine();

        if (brand.trim().isEmpty()) {
            System.out.println("Марка не может быть пустой!");
            return;
        }

        try {
            List<Car> cars = DAOFactory.getCarDAO().getCarsByBrand(brand);

            System.out.println("\n=== РЕЗУЛЬТАТЫ ПОИСКА АВТОМОБИЛЕЙ ===");
            if (cars.isEmpty()) {
                System.out.println("Автомобили марки '" + brand + "' не найдены");
            } else {
                System.out.printf("%-4s %-15s %-15s %-6s %-10s %-12s %s%n",
                        "ID", "Марка", "Модель", "Год", "Цвет", "Цена", "В наличии");
                System.out.println("--------------------------------------------------------------------------------");

                for (Car car : cars) {
                    System.out.printf("%-4d %-15s %-15s %-6d %-10s %-11.2f %s%n",
                            car.getId(),
                            car.getBrand(),
                            car.getModel(),
                            car.getYear(),
                            car.getColor(),
                            car.getPrice(),
                            car.isAvailable() ? "Да" : "Нет");
                }
            }
        } catch (Exception e) {
            System.out.println("Ошибка при поиске автомобилей: " + e.getMessage());
        }
    }

    private void searchClientsByBudget() {
        try {
            double minBudget = getDoubleInput("Введите минимальный бюджет: ");
            double maxBudget = getDoubleInput("Введите максимальный бюджет: ");

            if (minBudget > maxBudget) {
                System.out.println("Минимальный бюджет не может быть больше максимального!");
                return;
            }

            List<Client> clients = DAOFactory.getClientDAO().getClientsByBudgetRange(minBudget, maxBudget);

            System.out.println("\n=== КЛИЕНТЫ С БЮДЖЕТОМ ОТ " + minBudget + " ДО " + maxBudget + " ===");
            if (clients.isEmpty()) {
                System.out.println("Клиенты не найдены");
            } else {
                System.out.printf("%-4s %-15s %-15s %-20s %-15s %s%n",
                        "ID", "Имя", "Фамилия", "Email", "Телефон", "Бюджет");
                System.out.println("----------------------------------------------------------------------------------------");

                for (Client client : clients) {
                    System.out.printf("%-4d %-15s %-15s %-20s %-15s %.2f%n",
                            client.getId(),
                            client.getFirstName(),
                            client.getLastName(),
                            client.getEmail() != null ? client.getEmail() : "-",
                            client.getPhone() != null ? client.getPhone() : "-",
                            client.getBudget());
                }
            }
        } catch (Exception e) {
            System.out.println("Ошибка при поиске клиентов: " + e.getMessage());
        }
    }

    private void addNewCar() {
        System.out.println("\n=== ДОБАВЛЕНИЕ НОВОГО АВТОМОБИЛЯ ===");

        System.out.print("Марка: ");
        String brand = scanner.nextLine();

        System.out.print("Модель: ");
        String model = scanner.nextLine();

        int year = getIntInput("Год выпуска: ");

        System.out.print("Цвет: ");
        String color = scanner.nextLine();

        double price = getDoubleInput("Цена: ");

        if (brand.trim().isEmpty() || model.trim().isEmpty() || color.trim().isEmpty()) {
            System.out.println("Все поля должны быть заполнены!");
            return;
        }

        try {
            Car newCar = new Car(brand, model, year, color, price);
            boolean success = DAOFactory.getCarDAO().addCar(newCar);

            if (success) {
                System.out.println("Автомобиль успешно добавлен!");
            } else {
                System.out.println("Ошибка при добавлении автомобиля");
            }
        } catch (Exception e) {
            System.out.println("Ошибка при добавлении автомобиля: " + e.getMessage());
        }
    }

    private void addNewClient() {
        System.out.println("\n=== ДОБАВЛЕНИЕ НОВОГО КЛИЕНТА ===");

        System.out.print("Имя: ");
        String firstName = scanner.nextLine();

        System.out.print("Фамилия: ");
        String lastName = scanner.nextLine();

        System.out.print("Email: ");
        String email = scanner.nextLine();

        System.out.print("Телефон: ");
        String phone = scanner.nextLine();

        double budget = getDoubleInput("Бюджет: ");

        if (firstName.trim().isEmpty() || lastName.trim().isEmpty()) {
            System.out.println("Имя и фамилия обязательны для заполнения!");
            return;
        }

        try {
            Client newClient = new Client(firstName, lastName, email, phone, budget);
            boolean success = DAOFactory.getClientDAO().addClient(newClient);

            if (success) {
                System.out.println("Клиент успешно добавлен!");
            } else {
                System.out.println("Ошибка при добавлении клиента");
            }
        } catch (Exception e) {
            System.out.println("Ошибка при добавлении клиента: " + e.getMessage());
        }
    }

    private int getIntInput(String prompt) {
        while (true) {
            System.out.print(prompt);
            if (scanner.hasNextInt()) {
                int value = scanner.nextInt();
                scanner.nextLine(); // consume newline
                return value;
            } else {
                System.out.println("Пожалуйста, введите целое число!");
                scanner.next(); // clear invalid input
            }
        }
    }

    private double getDoubleInput(String prompt) {
        while (true) {
            System.out.print(prompt);
            if (scanner.hasNextDouble()) {
                double value = scanner.nextDouble();
                scanner.nextLine(); // consume newline
                return value;
            } else {
                System.out.println("Пожалуйста, введите число!");
                scanner.next(); // clear invalid input
            }
        }
    }
}