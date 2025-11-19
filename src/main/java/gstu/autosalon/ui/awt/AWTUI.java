package gstu.autosalon.ui.awt;

import gstu.autosalon.dao.DAOFactory;
import gstu.autosalon.model.Car;
import gstu.autosalon.model.Client;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.List;

public class AWTUI extends Frame {
    private TextArea outputArea;
    private TextField searchField;
    private TextField minBudgetField;
    private TextField maxBudgetField;

    public AWTUI() {
        setupUI();
    }

    private void setupUI() {
        setTitle("Автосалон - AWT интерфейс");
        setSize(800, 600);
        setLayout(new BorderLayout());

        // Панель управления
        Panel controlPanel = new Panel(new GridLayout(2, 1));

        // Поиск автомобилей
        Panel carSearchPanel = new Panel(new FlowLayout());
        carSearchPanel.add(new Label("Марка автомобиля:"));
        searchField = new TextField(20);
        carSearchPanel.add(searchField);
        Button searchButton = new Button("Найти автомобили");
        carSearchPanel.add(searchButton);

        // Фильтр клиентов по бюджету
        Panel clientFilterPanel = new Panel(new FlowLayout());
        clientFilterPanel.add(new Label("Бюджет от:"));
        minBudgetField = new TextField(10);
        clientFilterPanel.add(minBudgetField);
        clientFilterPanel.add(new Label("до:"));
        maxBudgetField = new TextField(10);
        clientFilterPanel.add(maxBudgetField);
        Button filterButton = new Button("Найти клиентов");
        clientFilterPanel.add(filterButton);

        controlPanel.add(carSearchPanel);
        controlPanel.add(clientFilterPanel);

        // Область вывода
        outputArea = new TextArea();
        outputArea.setEditable(false);

        // Дополнительные кнопки
        Panel buttonPanel = new Panel(new FlowLayout());
        Button showAllCarsButton = new Button("Все автомобили");
        Button showAllClientsButton = new Button("Все клиенты");

        buttonPanel.add(showAllCarsButton);
        buttonPanel.add(showAllClientsButton);

        add(controlPanel, BorderLayout.NORTH);
        add(outputArea, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);

        // Обработчики событий
        searchButton.addActionListener(new SearchCarsListener());
        filterButton.addActionListener(new FilterClientsListener());
        showAllCarsButton.addActionListener(e -> showAllCars());
        showAllClientsButton.addActionListener(e -> showAllClients());

        // Обработчик закрытия окна
        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent we) {
                dispose();
                System.exit(0);
            }
        });
    }

    public void showUI() {
        setVisible(true);
    }

    private class SearchCarsListener implements ActionListener {
        public void actionPerformed(ActionEvent e) {
            try {
                String brand = searchField.getText();
                List<Car> cars = DAOFactory.getCarDAO().getCarsByBrand(brand);

                StringBuilder sb = new StringBuilder();
                sb.append("=== АВТОМОБИЛИ МАРКИ '").append(brand).append("' ===\n\n");

                if (cars.isEmpty()) {
                    sb.append("Автомобили не найдены\n");
                } else {
                    for (Car car : cars) {
                        sb.append(car.toString()).append("\n");
                    }
                }

                outputArea.setText(sb.toString());
            } catch (Exception ex) {
                outputArea.setText("Ошибка: " + ex.getMessage());
            }
        }
    }

    private class FilterClientsListener implements ActionListener {
        public void actionPerformed(ActionEvent e) {
            try {
                double minBudget = Double.parseDouble(minBudgetField.getText());
                double maxBudget = Double.parseDouble(maxBudgetField.getText());

                List<Client> clients = DAOFactory.getClientDAO().getClientsByBudgetRange(minBudget, maxBudget);

                StringBuilder sb = new StringBuilder();
                sb.append("=== КЛИЕНТЫ С БЮДЖЕТОМ ОТ ")
                        .append(minBudget).append(" ДО ").append(maxBudget).append(" ===\n\n");

                if (clients.isEmpty()) {
                    sb.append("Клиенты не найдены\n");
                } else {
                    for (Client client : clients) {
                        sb.append(client.toString()).append("\n");
                    }
                }

                outputArea.setText(sb.toString());
            } catch (Exception ex) {
                outputArea.setText("Ошибка: " + ex.getMessage());
            }
        }
    }

    private void showAllCars() {
        try {
            List<Car> cars = DAOFactory.getCarDAO().getAllCars();
            StringBuilder sb = new StringBuilder("=== ВСЕ АВТОМОБИЛИ ===\n\n");

            for (Car car : cars) {
                sb.append(car.toString()).append("\n");
            }

            outputArea.setText(sb.toString());
        } catch (Exception ex) {
            outputArea.setText("Ошибка: " + ex.getMessage());
        }
    }

    private void showAllClients() {
        try {
            List<Client> clients = DAOFactory.getClientDAO().getAllClients();
            StringBuilder sb = new StringBuilder("=== ВСЕ КЛИЕНТЫ ===\n\n");

            for (Client client : clients) {
                sb.append(client.toString()).append("\n");
            }

            outputArea.setText(sb.toString());
        } catch (Exception ex) {
            outputArea.setText("Ошибка: " + ex.getMessage());
        }
    }
}