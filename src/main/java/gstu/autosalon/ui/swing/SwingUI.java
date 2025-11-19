package gstu.autosalon.ui.swing;

import gstu.autosalon.dao.DAOFactory;
import gstu.autosalon.model.Car;
import gstu.autosalon.model.Client;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class SwingUI {
    private JFrame frame;
    private JTable carsTable;
    private JTable clientsTable;
    private JTextField searchBrandField;
    private JTextField minBudgetField;
    private JTextField maxBudgetField;

    public SwingUI() {
        setupUI();
    }

    private void setupUI() {
        frame = new JFrame("Автосалон - Swing интерфейс");
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.setSize(1000, 700);
        frame.setLayout(new BorderLayout());

        // Создаем вкладки
        JTabbedPane tabbedPane = new JTabbedPane();

        // Вкладка автомобилей
        tabbedPane.addTab("Автомобили", createCarsPanel());

        // Вкладка клиентов
        tabbedPane.addTab("Клиенты", createClientsPanel());

        // Вкладка поиска
        tabbedPane.addTab("Поиск", createSearchPanel());

        frame.add(tabbedPane, BorderLayout.CENTER);
    }

    private JPanel createCarsPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        // Панель поиска
        JPanel searchPanel = new JPanel(new FlowLayout());
        searchPanel.add(new JLabel("Поиск по марке:"));
        searchBrandField = new JTextField(20);
        searchPanel.add(searchBrandField);

        JButton searchButton = new JButton("Найти");
        JButton showAllButton = new JButton("Все автомобили");

        searchPanel.add(searchButton);
        searchPanel.add(showAllButton);

        // Таблица автомобилей
        String[] columnNames = {"ID", "Марка", "Модель", "Год", "Цвет", "Цена", "Доступен"};
        DefaultTableModel tableModel = new DefaultTableModel(columnNames, 0);
        carsTable = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(carsTable);

        panel.add(searchPanel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);

        // Обработчики событий
        searchButton.addActionListener(e -> searchCars());
        showAllButton.addActionListener(e -> loadAllCars());

        // Загружаем данные при открытии
        loadAllCars();

        return panel;
    }

    private JPanel createClientsPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        // Панель фильтров
        JPanel filterPanel = new JPanel(new FlowLayout());
        filterPanel.add(new JLabel("Бюджет от:"));
        minBudgetField = new JTextField(10);
        filterPanel.add(minBudgetField);
        filterPanel.add(new JLabel("до:"));
        maxBudgetField = new JTextField(10);
        filterPanel.add(maxBudgetField);

        JButton filterButton = new JButton("Фильтровать");
        JButton showAllButton = new JButton("Все клиенты");

        filterPanel.add(filterButton);
        filterPanel.add(showAllButton);

        // Таблица клиентов
        String[] columnNames = {"ID", "Имя", "Фамилия", "Email", "Телефон", "Бюджет"};
        DefaultTableModel tableModel = new DefaultTableModel(columnNames, 0);
        clientsTable = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(clientsTable);

        panel.add(filterPanel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);

        // Обработчики событий
        filterButton.addActionListener(e -> filterClients());
        showAllButton.addActionListener(e -> loadAllClients());

        // Загружаем данные при открытии
        loadAllClients();

        return panel;
    }

    private JPanel createSearchPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        JTextArea resultsArea = new JTextArea();
        resultsArea.setEditable(false);

        JPanel buttonPanel = new JPanel(new FlowLayout());
        JButton searchCarsBtn = new JButton("Найти автомобили по марке");
        JButton searchClientsBtn = new JButton("Найти клиентов по бюджету");

        searchCarsBtn.addActionListener(e -> {
            String brand = searchBrandField.getText();
            if (brand.isEmpty()) {
                JOptionPane.showMessageDialog(frame, "Введите марку для поиска");
                return;
            }

            try {
                List<Car> cars = DAOFactory.getCarDAO().getCarsByBrand(brand);
                StringBuilder result = new StringBuilder("Найденные автомобили:\n\n");

                if (cars.isEmpty()) {
                    result.append("Автомобили не найдены");
                } else {
                    for (Car car : cars) {
                        result.append(car.toString()).append("\n");
                    }
                }

                resultsArea.setText(result.toString());
            } catch (Exception ex) {
                resultsArea.setText("Ошибка: " + ex.getMessage());
            }
        });

        searchClientsBtn.addActionListener(e -> {
            try {
                double minBudget = Double.parseDouble(minBudgetField.getText());
                double maxBudget = Double.parseDouble(maxBudgetField.getText());

                List<Client> clients = DAOFactory.getClientDAO().getClientsByBudgetRange(minBudget, maxBudget);
                StringBuilder result = new StringBuilder("Клиенты с бюджетом от " + minBudget + " до " + maxBudget + ":\n\n");

                if (clients.isEmpty()) {
                    result.append("Клиенты не найдены");
                } else {
                    for (Client client : clients) {
                        result.append(client.toString()).append("\n");
                    }
                }

                resultsArea.setText(result.toString());
            } catch (Exception ex) {
                resultsArea.setText("Ошибка: " + ex.getMessage());
            }
        });

        buttonPanel.add(searchCarsBtn);
        buttonPanel.add(searchClientsBtn);

        panel.add(buttonPanel, BorderLayout.NORTH);
        panel.add(new JScrollPane(resultsArea), BorderLayout.CENTER);

        return panel;
    }

    private void searchCars() {
        try {
            String brand = searchBrandField.getText();
            List<Car> cars = DAOFactory.getCarDAO().getCarsByBrand(brand);
            updateCarsTable(cars);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(frame, "Ошибка: " + ex.getMessage(), "Ошибка", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void filterClients() {
        try {
            double minBudget = Double.parseDouble(minBudgetField.getText());
            double maxBudget = Double.parseDouble(maxBudgetField.getText());
            List<Client> clients = DAOFactory.getClientDAO().getClientsByBudgetRange(minBudget, maxBudget);
            updateClientsTable(clients);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(frame, "Ошибка: " + ex.getMessage(), "Ошибка", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadAllCars() {
        try {
            List<Car> cars = DAOFactory.getCarDAO().getAllCars();
            updateCarsTable(cars);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(frame, "Ошибка загрузки автомобилей: " + ex.getMessage(), "Ошибка", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadAllClients() {
        try {
            List<Client> clients = DAOFactory.getClientDAO().getAllClients();
            updateClientsTable(clients);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(frame, "Ошибка загрузки клиентов: " + ex.getMessage(), "Ошибка", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateCarsTable(List<Car> cars) {
        DefaultTableModel model = (DefaultTableModel) carsTable.getModel();
        model.setRowCount(0);

        for (Car car : cars) {
            model.addRow(new Object[]{
                    car.getId(),
                    car.getBrand(),
                    car.getModel(),
                    car.getYear(),
                    car.getColor(),
                    car.getPrice(),
                    car.isAvailable() ? "Да" : "Нет"
            });
        }
    }

    private void updateClientsTable(List<Client> clients) {
        DefaultTableModel model = (DefaultTableModel) clientsTable.getModel();
        model.setRowCount(0);

        for (Client client : clients) {
            model.addRow(new Object[]{
                    client.getId(),
                    client.getFirstName(),
                    client.getLastName(),
                    client.getEmail(),
                    client.getPhone(),
                    client.getBudget()
            });
        }
    }

    public void showUI() {
        frame.setVisible(true);
    }
}