package gstu.autosalon;

import gstu.autosalon.ui.console.ConsoleUI;
import gstu.autosalon.ui.MainFrame;
import gstu.autosalon.ui.awt.AWTUI;
import gstu.autosalon.ui.javafx.JavaFXUI;
import gstu.autosalon.util.AppProperties;

import javax.swing.*;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        try {
            System.out.println("=== АВТОСАЛОН - СИСТЕМА УПРАВЛЕНИЯ ===");

            // Загрузка конфигурации - используем конструктор
            AppProperties appProperties = new AppProperties();
            appProperties.load();
            System.out.println("✅ Конфигурация загружена успешно");

            String uiType;

            if (args.length == 0) {
                uiType = showUISelectionMenu();
            } else {
                uiType = args[0].toLowerCase();
            }

            launchSelectedUI(uiType);

        } catch (Exception e) {
            System.err.println("❌ Критическая ошибка: " + e.getMessage());
            e.printStackTrace();
            JOptionPane.showMessageDialog(null,
                    "Ошибка при запуске: " + e.getMessage(),
                    "Ошибка", JOptionPane.ERROR_MESSAGE);
        }
    }

    private static String showUISelectionMenu() {
        Scanner scanner = new Scanner(System.in);

        while (true) {
            System.out.println("\n=== ВЫБЕРИТЕ ИНТЕРФЕЙС ===");
            System.out.println("1. 🖥️  Консольный интерфейс (Console)");
            System.out.println("2. 🎨 AWT интерфейс (простой)");
            System.out.println("3. 💻 Swing интерфейс (продвинутый)");
            System.out.println("4. 🚀 JavaFX интерфейс (современный)");
            System.out.println("0. ❌ Выход");
            System.out.print("Ваш выбор (0-4): ");

            String choice = scanner.nextLine();

            switch (choice) {
                case "1":
                    System.out.println("Запуск консольного интерфейса...");
                    return "console";
                case "2":
                    System.out.println("Запуск AWT интерфейса...");
                    return "awt";
                case "3":
                    System.out.println("Запуск Swing интерфейса...");
                    return "swing";
                case "4":
                    System.out.println("Запуск JavaFX интерфейса...");
                    return "javafx";
                case "0":
                    System.out.println("Выход из программы...");
                    System.exit(0);
                default:
                    System.out.println("❌ Неверный выбор! Попробуйте снова.");
            }
        }
    }

    private static void launchSelectedUI(String uiType) {
        switch (uiType) {
            case "console":
                launchConsole();
                break;
            case "awt":
                launchAWT();
                break;
            case "swing":
                launchSwing();
                break;
            case "javafx":
                launchJavaFX();
                break;
            default:
                System.out.println("❌ Неизвестный тип интерфейса: " + uiType);
                System.out.println("Доступные варианты: console, awt, swing, javafx");
                break;
        }
    }

    public static void launchConsole() {
        ConsoleUI consoleUI = new ConsoleUI();
        consoleUI.run();
    }

    public static void launchAWT() {
        AWTUI awtUI = new AWTUI();
        awtUI.showUI();
    }

    public static void launchSwing() {
        SwingUtilities.invokeLater(() -> {
            try {
                new MainFrame();
                System.out.println("✅ Swing интерфейс запущен");
            } catch (Exception e) {
                System.err.println("❌ Ошибка Swing: " + e.getMessage());
            }
        });
    }

    public static void launchJavaFX() {
        try {
            JavaFXUI.launchJavaFX();
        } catch (Exception e) {
            System.err.println("❌ Ошибка JavaFX: " + e.getMessage());
            System.out.println("🔄 Переход на Swing интерфейс...");
            launchSwing();
        }
    }

    public static void shutdown() {
        System.out.println("Завершение работы приложения...");
        System.exit(0);
    }
}