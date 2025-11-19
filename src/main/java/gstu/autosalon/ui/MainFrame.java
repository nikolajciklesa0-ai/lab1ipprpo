package gstu.autosalon.ui;

import gstu.autosalon.model.Car;
import gstu.autosalon.model.Client;
import gstu.autosalon.dao.DAOFactory;
import gstu.autosalon.dao.CarDAO;
import gstu.autosalon.dao.ClientDAO;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class MainFrame extends JFrame {
    private JTable carTable, clientTable;
    private DefaultTableModel carTableModel, clientTableModel;
    private CarDAO carDAO;
    private ClientDAO clientDAO;

    // Поля для автомобилей
    private JTextField carBrandField, carModelField, carYearField, carColorField, carPriceField;
    private JCheckBox carAvailableCheckBox;

    // Поля для клиентов
    private JTextField clientFirstNameField, clientLastNameField, clientEmailField, clientPhoneField, clientBudgetField;

    // Поля для поиска
    private JTextField searchBrandField, minBudgetField, maxBudgetField;

    public MainFrame() {
        this.carDAO = DAOFactory.getCarDAO();
        this.clientDAO = DAOFactory.getClientDAO();
        initializeUI();
    }

    private void initializeUI() {
        this.setTitle("Автосалон - Управление автомобилями и клиентами");
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        this.setLayout(new BorderLayout(10, 10));
        this.setSize(1200, 800);
        this.setMinimumSize(new Dimension(1000, 600));

        // Создаем вкладки
        JTabbedPane tabbedPane = new JTabbedPane();

        // Вкладка автомобилей
        JPanel carPanel = createCarPanel();
        tabbedPane.addTab("Автомобили", carPanel);

        // Вкладка клиентов
        JPanel clientPanel = createClientPanel();
        tabbedPane.addTab("Клиенты", clientPanel);

        // Вкладка поиска
        JPanel searchPanel = createSearchPanel();
        tabbedPane.addTab("Поиск", searchPanel);

        this.add(tabbedPane, BorderLayout.CENTER);
        this.setLocationRelativeTo(null);
        this.setVisible(true);
    }

    private JPanel createCarPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Панель ввода данных автомобиля
        JPanel inputPanel = new JPanel(new GridLayout(6, 2, 10, 10));
        inputPanel.setBorder(BorderFactory.createTitledBorder("Данные автомобиля"));

        inputPanel.add(new JLabel("Марка:"));
        carBrandField = new JTextField();
        inputPanel.add(carBrandField);

        inputPanel.add(new JLabel("Модель:"));
        carModelField = new JTextField();
        inputPanel.add(carModelField);

        inputPanel.add(new JLabel("Год:"));
        carYearField = new JTextField();
        inputPanel.add(carYearField);

        inputPanel.add(new JLabel("Цвет:"));
        carColorField = new JTextField();
        inputPanel.add(carColorField);

        inputPanel.add(new JLabel("Цена:"));
        carPriceField = new JTextField();
        inputPanel.add(carPriceField);

        inputPanel.add(new JLabel("В наличии:"));
        carAvailableCheckBox = new JCheckBox();
        inputPanel.add(carAvailableCheckBox);

        // Панель кнопок для автомобилей
        JPanel buttonPanel = new JPanel(new FlowLayout());
        JButton addCarButton = new JButton("Добавить автомобиль");
        JButton updateCarButton = new JButton("Обновить автомобиль");
        JButton deleteCarButton = new JButton("Удалить автомобиль");
        JButton refreshCarButton = new JButton("Обновить таблицу");

        addCarButton.addActionListener(e -> addCar());
        updateCarButton.addActionListener(e -> updateCar());
        deleteCarButton.addActionListener(e -> deleteCar());
        refreshCarButton.addActionListener(e -> refreshCarTable());

        buttonPanel.add(addCarButton);
        buttonPanel.add(updateCarButton);
        buttonPanel.add(deleteCarButton);
        buttonPanel.add(refreshCarButton);

        // Таблица автомобилей
        initializeCarTable();

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(inputPanel, BorderLayout.NORTH);
        topPanel.add(buttonPanel, BorderLayout.SOUTH);

        panel.add(topPanel, BorderLayout.NORTH);
        panel.add(new JScrollPane(carTable), BorderLayout.CENTER);

        return panel;
    }

    private JPanel createClientPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Панель ввода данных клиента
        JPanel inputPanel = new JPanel(new GridLayout(5, 2, 10, 10));
        inputPanel.setBorder(BorderFactory.createTitledBorder("Данные клиента"));

        inputPanel.add(new JLabel("Имя:"));
        clientFirstNameField = new JTextField();
        inputPanel.add(clientFirstNameField);

        inputPanel.add(new JLabel("Фамилия:"));
        clientLastNameField = new JTextField();
        inputPanel.add(clientLastNameField);

        inputPanel.add(new JLabel("Email:"));
        clientEmailField = new JTextField();
        inputPanel.add(clientEmailField);

        inputPanel.add(new JLabel("Телефон:"));
        clientPhoneField = new JTextField();
        inputPanel.add(clientPhoneField);

        inputPanel.add(new JLabel("Бюджет:"));
        clientBudgetField = new JTextField();
        inputPanel.add(clientBudgetField);

        // Панель кнопок для клиентов
        JPanel buttonPanel = new JPanel(new FlowLayout());
        JButton addClientButton = new JButton("Добавить клиента");
        JButton updateClientButton = new JButton("Обновить клиента");
        JButton deleteClientButton = new JButton("Удалить клиента");
        JButton refreshClientButton = new JButton("Обновить таблицу");

        addClientButton.addActionListener(e -> addClient());
        updateClientButton.addActionListener(e -> updateClient());
        deleteClientButton.addActionListener(e -> deleteClient());
        refreshClientButton.addActionListener(e -> refreshClientTable());

        buttonPanel.add(addClientButton);
        buttonPanel.add(updateClientButton);
        buttonPanel.add(deleteClientButton);
        buttonPanel.add(refreshClientButton);

        // Таблица клиентов
        initializeClientTable();

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(inputPanel, BorderLayout.NORTH);
        topPanel.add(buttonPanel, BorderLayout.SOUTH);

        panel.add(topPanel, BorderLayout.NORTH);
        panel.add(new JScrollPane(clientTable), BorderLayout.CENTER);

        return panel;
    }

    private JPanel createSearchPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Панель поиска
        JPanel searchInputPanel = new JPanel(new GridLayout(3, 2, 10, 10));
        searchInputPanel.setBorder(BorderFactory.createTitledBorder("Поиск"));

        searchInputPanel.add(new JLabel("Поиск автомобилей по марке:"));
        searchBrandField = new JTextField();
        searchInputPanel.add(searchBrandField);

        searchInputPanel.add(new JLabel("Минимальный бюджет:"));
        minBudgetField = new JTextField();
        searchInputPanel.add(minBudgetField);

        searchInputPanel.add(new JLabel("Максимальный бюджет:"));
        maxBudgetField = new JTextField();
        searchInputPanel.add(maxBudgetField);

        // Кнопки поиска
        JPanel searchButtonPanel = new JPanel(new FlowLayout());
        JButton searchCarsButton = new JButton("Найти автомобили");
        JButton searchClientsButton = new JButton("Найти клиентов по бюджету");

        searchCarsButton.addActionListener(e -> searchCarsByBrand());
        searchClientsButton.addActionListener(e -> searchClientsByBudget());

        searchButtonPanel.add(searchCarsButton);
        searchButtonPanel.add(searchClientsButton);

        // Результаты поиска
        JTextArea searchResultsArea = new JTextArea();
        searchResultsArea.setEditable(false);
        JScrollPane resultsScrollPane = new JScrollPane(searchResultsArea);

        panel.add(searchInputPanel, BorderLayout.NORTH);
        panel.add(searchButtonPanel, BorderLayout.CENTER);
        panel.add(resultsScrollPane, BorderLayout.SOUTH);

        return panel;
    }

    private void initializeCarTable() {
        String[] columnNames = {"ID", "Марка", "Модель", "Год", "Цвет", "Цена", "В наличии"};
        carTableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        carTable = new JTable(carTableModel);
        carTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        carTable.getSelectionModel().addListSelectionListener(e -> {
            int row = carTable.getSelectedRow();
            if (row >= 0) {
                selectCarFromTable(row);
            }
        });

        refreshCarTable();
    }

    private void initializeClientTable() {
        String[] columnNames = {"ID", "Имя", "Фамилия", "Email", "Телефон", "Бюджет"};
        clientTableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        clientTable = new JTable(clientTableModel);
        clientTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        clientTable.getSelectionModel().addListSelectionListener(e -> {
            int row = clientTable.getSelectedRow();
            if (row >= 0) {
                selectClientFromTable(row);
            }
        });

        refreshClientTable();
    }

    // Методы для работы с автомобилями
    private void addCar() {
        if (validateCarInput()) {
            Car car = createCarFromFields();
            if (carDAO.addCar(car)) {
                JOptionPane.showMessageDialog(this, "Автомобиль успешно добавлен!");
                clearCarFields();
                refreshCarTable();
            } else {
                JOptionPane.showMessageDialog(this, "Ошибка при добавлении автомобиля");
            }
        }
    }

    private void updateCar() {
        int selectedRow = carTable.getSelectedRow();
        if (selectedRow >= 0 && validateCarInput()) {
            Car car = createCarFromFields();
            car.setId((int) carTableModel.getValueAt(selectedRow, 0));

            if (carDAO.updateCar(car)) {
                JOptionPane.showMessageDialog(this, "Автомобиль успешно обновлен!");
                clearCarFields();
                refreshCarTable();
            } else {
                JOptionPane.showMessageDialog(this, "Ошибка при обновлении автомобиля");
            }
        } else {
            JOptionPane.showMessageDialog(this, "Выберите автомобиль для обновления!");
        }
    }

    private void deleteCar() {
        int selectedRow = carTable.getSelectedRow();
        if (selectedRow >= 0) {
            int confirm = JOptionPane.showConfirmDialog(this,
                    "Вы уверены, что хотите удалить этот автомобиль?",
                    "Подтверждение удаления", JOptionPane.YES_NO_OPTION);

            if (confirm == JOptionPane.YES_OPTION) {
                int id = (int) carTableModel.getValueAt(selectedRow, 0);
                if (carDAO.deleteCar(id)) {
                    JOptionPane.showMessageDialog(this, "Автомобиль успешно удален!");
                    clearCarFields();
                    refreshCarTable();
                } else {
                    JOptionPane.showMessageDialog(this, "Ошибка при удалении автомобиля");
                }
            }
        } else {
            JOptionPane.showMessageDialog(this, "Выберите автомобиль для удаления!");
        }
    }

    private void refreshCarTable() {
        carTableModel.setRowCount(0);
        List<Car> cars = carDAO.getAllCars();

        for (Car car : cars) {
            carTableModel.addRow(new Object[]{
                    car.getId(),
                    car.getBrand(),
                    car.getModel(),
                    car.getYear(),
                    car.getColor(),
                    String.format("%.2f", car.getPrice()),
                    car.isAvailable() ? "Да" : "Нет"
            });
        }
    }

    // Методы для работы с клиентами
    private void addClient() {
        if (validateClientInput()) {
            Client client = createClientFromFields();
            if (clientDAO.addClient(client)) {
                JOptionPane.showMessageDialog(this, "Клиент успешно добавлен!");
                clearClientFields();
                refreshClientTable();
            } else {
                JOptionPane.showMessageDialog(this, "Ошибка при добавлении клиента");
            }
        }
    }

    private void updateClient() {
        int selectedRow = clientTable.getSelectedRow();
        if (selectedRow >= 0 && validateClientInput()) {
            Client client = createClientFromFields();
            client.setId((int) clientTableModel.getValueAt(selectedRow, 0));

            if (clientDAO.updateClient(client)) {
                JOptionPane.showMessageDialog(this, "Клиент успешно обновлен!");
                clearClientFields();
                refreshClientTable();
            } else {
                JOptionPane.showMessageDialog(this, "Ошибка при обновлении клиента");
            }
        } else {
            JOptionPane.showMessageDialog(this, "Выберите клиента для обновления!");
        }
    }

    private void deleteClient() {
        int selectedRow = clientTable.getSelectedRow();
        if (selectedRow >= 0) {
            int confirm = JOptionPane.showConfirmDialog(this,
                    "Вы уверены, что хотите удалить этого клиента?",
                    "Подтверждение удаления", JOptionPane.YES_NO_OPTION);

            if (confirm == JOptionPane.YES_OPTION) {
                int id = (int) clientTableModel.getValueAt(selectedRow, 0);
                if (clientDAO.deleteClient(id)) {
                    JOptionPane.showMessageDialog(this, "Клиент успешно удален!");
                    clearClientFields();
                    refreshClientTable();
                } else {
                    JOptionPane.showMessageDialog(this, "Ошибка при удалении клиента");
                }
            }
        } else {
            JOptionPane.showMessageDialog(this, "Выберите клиента для удаления!");
        }
    }

    private void refreshClientTable() {
        clientTableModel.setRowCount(0);
        List<Client> clients = clientDAO.getAllClients();

        for (Client client : clients) {
            clientTableModel.addRow(new Object[]{
                    client.getId(),
                    client.getFirstName(),
                    client.getLastName(),
                    client.getEmail(),
                    client.getPhone(),
                    String.format("%.2f", client.getBudget())
            });
        }
    }

    // Методы поиска
    private void searchCarsByBrand() {
        String brand = searchBrandField.getText().trim();
        if (brand.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Введите марку для поиска");
            return;
        }

        List<Car> cars = carDAO.getCarsByBrand(brand);
        StringBuilder result = new StringBuilder("Найденные автомобили:\n\n");

        if (cars.isEmpty()) {
            result.append("Автомобили не найдены");
        } else {
            for (Car car : cars) {
                result.append(car.toString()).append("\n");
            }
        }

        JOptionPane.showMessageDialog(this, result.toString(), "Результаты поиска", JOptionPane.INFORMATION_MESSAGE);
    }

    private void searchClientsByBudget() {
        try {
            double minBudget = Double.parseDouble(minBudgetField.getText());
            double maxBudget = Double.parseDouble(maxBudgetField.getText());

            List<Client> clients = clientDAO.getClientsByBudgetRange(minBudget, maxBudget);
            StringBuilder result = new StringBuilder("Клиенты с бюджетом от " + minBudget + " до " + maxBudget + ":\n\n");

            if (clients.isEmpty()) {
                result.append("Клиенты не найдены");
            } else {
                for (Client client : clients) {
                    result.append(client.toString()).append("\n");
                }
            }

            JOptionPane.showMessageDialog(this, result.toString(), "Результаты поиска", JOptionPane.INFORMATION_MESSAGE);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Введите корректные числовые значения для бюджета");
        }
    }

    // Вспомогательные методы
    private Car createCarFromFields() {
        return new Car(
                carBrandField.getText(),
                carModelField.getText(),
                Integer.parseInt(carYearField.getText()),
                carColorField.getText(),
                Double.parseDouble(carPriceField.getText())
        );
    }

    private Client createClientFromFields() {
        return new Client(
                clientFirstNameField.getText(),
                clientLastNameField.getText(),
                clientEmailField.getText(),
                clientPhoneField.getText(),
                Double.parseDouble(clientBudgetField.getText())
        );
    }

    private void selectCarFromTable(int row) {
        carBrandField.setText(carTableModel.getValueAt(row, 1).toString());
        carModelField.setText(carTableModel.getValueAt(row, 2).toString());
        carYearField.setText(carTableModel.getValueAt(row, 3).toString());
        carColorField.setText(carTableModel.getValueAt(row, 4).toString());
        carPriceField.setText(carTableModel.getValueAt(row, 5).toString().replace(" руб.", ""));
        carAvailableCheckBox.setSelected(carTableModel.getValueAt(row, 6).equals("Да"));
    }

    private void selectClientFromTable(int row) {
        clientFirstNameField.setText(clientTableModel.getValueAt(row, 1).toString());
        clientLastNameField.setText(clientTableModel.getValueAt(row, 2).toString());
        clientEmailField.setText(clientTableModel.getValueAt(row, 3) != null ? clientTableModel.getValueAt(row, 3).toString() : "");
        clientPhoneField.setText(clientTableModel.getValueAt(row, 4) != null ? clientTableModel.getValueAt(row, 4).toString() : "");
        clientBudgetField.setText(clientTableModel.getValueAt(row, 5).toString().replace(" руб.", ""));
    }

    private boolean validateCarInput() {
        if (carBrandField.getText().isEmpty() || carModelField.getText().isEmpty() ||
                carYearField.getText().isEmpty() || carPriceField.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Заполните все обязательные поля для автомобиля!");
            return false;
        }

        try {
            Integer.parseInt(carYearField.getText());
            Double.parseDouble(carPriceField.getText());
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Год и цена должны быть числовыми значениями!");
            return false;
        }

        return true;
    }

    private boolean validateClientInput() {
        if (clientFirstNameField.getText().isEmpty() || clientLastNameField.getText().isEmpty() ||
                clientBudgetField.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Заполните все обязательные поля для клиента!");
            return false;
        }

        try {
            Double.parseDouble(clientBudgetField.getText());
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Бюджет должен быть числовым значением!");
            return false;
        }

        return true;
    }

    private void clearCarFields() {
        carBrandField.setText("");
        carModelField.setText("");
        carYearField.setText("");
        carColorField.setText("");
        carPriceField.setText("");
        carAvailableCheckBox.setSelected(true);
    }

    private void clearClientFields() {
        clientFirstNameField.setText("");
        clientLastNameField.setText("");
        clientEmailField.setText("");
        clientPhoneField.setText("");
        clientBudgetField.setText("");
    }
}