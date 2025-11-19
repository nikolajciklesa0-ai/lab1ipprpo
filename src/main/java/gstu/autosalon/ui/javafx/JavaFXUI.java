package gstu.autosalon.ui.javafx;

import gstu.autosalon.dao.DAOFactory;
import gstu.autosalon.model.Car;
import gstu.autosalon.model.Client;
import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;

import java.util.List;

public class JavaFXUI extends Application {
    private Stage primaryStage;
    private TableView<Car> carsTable;
    private TableView<Client> clientsTable;
    private TextField searchBrandField;
    private TextField minBudgetField;
    private TextField maxBudgetField;
    private TextArea resultsArea;

    @Override
    public void start(Stage primaryStage) {
        this.primaryStage = primaryStage;
        setupUI();
    }

    private void setupUI() {
        primaryStage.setTitle("Автосалон - JavaFX интерфейс");
        primaryStage.setWidth(1200);
        primaryStage.setHeight(800);

        TabPane tabbedPane = new TabPane();

        // Вкладка автомобилей
        Tab carsTab = new Tab("Автомобили");
        carsTab.setContent(createCarsPanel());
        carsTab.setClosable(false);

        // Вкладка клиентов
        Tab clientsTab = new Tab("Клиенты");
        clientsTab.setContent(createClientsPanel());
        clientsTab.setClosable(false);

        // Вкладка поиска
        Tab searchTab = new Tab("Поиск");
        searchTab.setContent(createSearchPanel());
        searchTab.setClosable(false);

        tabbedPane.getTabs().addAll(carsTab, clientsTab, searchTab);

        Scene scene = new Scene(tabbedPane);
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private BorderPane createCarsPanel() {
        BorderPane panel = new BorderPane();
        panel.setPadding(new Insets(10));

        // Панель поиска
        HBox searchPanel = new HBox(10);
        searchPanel.setPadding(new Insets(10));
        searchPanel.getChildren().add(new Label("Поиск по марке:"));

        searchBrandField = new TextField();
        searchBrandField.setPrefWidth(200);

        Button searchButton = new Button("Найти");
        Button showAllButton = new Button("Все автомобили");
        Button addCarButton = new Button("Добавить автомобиль");
        Button deleteCarButton = new Button("Удалить выбранный");

        searchPanel.getChildren().addAll(searchBrandField, searchButton, showAllButton,
                addCarButton, deleteCarButton);

        // Таблица автомобилей
        carsTable = new TableView<>();
        setupCarsTable();

        panel.setTop(searchPanel);
        panel.setCenter(new ScrollPane(carsTable));

        // Обработчики событий
        searchButton.setOnAction(e -> searchCars());
        showAllButton.setOnAction(e -> loadAllCars());
        addCarButton.setOnAction(e -> showAddCarDialog());
        deleteCarButton.setOnAction(e -> deleteSelectedCar());

        loadAllCars();

        return panel;
    }

    private void setupCarsTable() {
        TableColumn<Car, Long> idColumn = new TableColumn<>("ID");
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));

        TableColumn<Car, String> brandColumn = new TableColumn<>("Марка");
        brandColumn.setCellValueFactory(new PropertyValueFactory<>("brand"));

        TableColumn<Car, String> modelColumn = new TableColumn<>("Модель");
        modelColumn.setCellValueFactory(new PropertyValueFactory<>("model"));

        TableColumn<Car, Integer> yearColumn = new TableColumn<>("Год");
        yearColumn.setCellValueFactory(new PropertyValueFactory<>("year"));

        TableColumn<Car, String> colorColumn = new TableColumn<>("Цвет");
        colorColumn.setCellValueFactory(new PropertyValueFactory<>("color"));

        TableColumn<Car, Double> priceColumn = new TableColumn<>("Цена");
        priceColumn.setCellValueFactory(new PropertyValueFactory<>("price"));

        TableColumn<Car, String> availableColumn = new TableColumn<>("Доступен");
        availableColumn.setCellValueFactory(cellData -> {
            boolean available = cellData.getValue().isAvailable();
            return new javafx.beans.property.SimpleStringProperty(available ? "Да" : "Нет");
        });

        carsTable.getColumns().addAll(idColumn, brandColumn, modelColumn, yearColumn,
                colorColumn, priceColumn, availableColumn);
    }

    private BorderPane createClientsPanel() {
        BorderPane panel = new BorderPane();
        panel.setPadding(new Insets(10));

        // Панель фильтров
        HBox filterPanel = new HBox(10);
        filterPanel.setPadding(new Insets(10));
        filterPanel.getChildren().add(new Label("Бюджет от:"));

        minBudgetField = new TextField();
        minBudgetField.setPrefWidth(100);

        filterPanel.getChildren().add(minBudgetField);
        filterPanel.getChildren().add(new Label("до:"));

        maxBudgetField = new TextField();
        maxBudgetField.setPrefWidth(100);

        Button filterButton = new Button("Фильтровать");
        Button showAllButton = new Button("Все клиенты");
        Button addClientButton = new Button("Добавить клиента");
        Button deleteClientButton = new Button("Удалить выбранного");

        filterPanel.getChildren().addAll(maxBudgetField, filterButton, showAllButton,
                addClientButton, deleteClientButton);

        // Таблица клиентов
        clientsTable = new TableView<>();
        setupClientsTable();

        panel.setTop(filterPanel);
        panel.setCenter(new ScrollPane(clientsTable));

        // Обработчики событий
        filterButton.setOnAction(e -> filterClients());
        showAllButton.setOnAction(e -> loadAllClients());
        addClientButton.setOnAction(e -> showAddClientDialog());
        deleteClientButton.setOnAction(e -> deleteSelectedClient());

        loadAllClients();

        return panel;
    }

    private void setupClientsTable() {
        TableColumn<Client, Long> idColumn = new TableColumn<>("ID");
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));

        TableColumn<Client, String> firstNameColumn = new TableColumn<>("Имя");
        firstNameColumn.setCellValueFactory(new PropertyValueFactory<>("firstName"));

        TableColumn<Client, String> lastNameColumn = new TableColumn<>("Фамилия");
        lastNameColumn.setCellValueFactory(new PropertyValueFactory<>("lastName"));

        TableColumn<Client, String> emailColumn = new TableColumn<>("Email");
        emailColumn.setCellValueFactory(new PropertyValueFactory<>("email"));

        TableColumn<Client, String> phoneColumn = new TableColumn<>("Телефон");
        phoneColumn.setCellValueFactory(new PropertyValueFactory<>("phone"));

        TableColumn<Client, Double> budgetColumn = new TableColumn<>("Бюджет");
        budgetColumn.setCellValueFactory(new PropertyValueFactory<>("budget"));

        clientsTable.getColumns().addAll(idColumn, firstNameColumn, lastNameColumn,
                emailColumn, phoneColumn, budgetColumn);
    }

    private BorderPane createSearchPanel() {
        BorderPane panel = new BorderPane();
        panel.setPadding(new Insets(10));

        resultsArea = new TextArea();
        resultsArea.setEditable(false);
        resultsArea.setPrefHeight(500);

        HBox buttonPanel = new HBox(10);
        buttonPanel.setPadding(new Insets(10));

        Button searchCarsBtn = new Button("Найти автомобили по марке");
        Button searchClientsBtn = new Button("Найти клиентов по бюджету");

        searchCarsBtn.setOnAction(e -> {
            String brand = searchBrandField.getText();
            if (brand.isEmpty()) {
                showAlert("Введите марку для поиска");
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

        searchClientsBtn.setOnAction(e -> {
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

        buttonPanel.getChildren().addAll(searchCarsBtn, searchClientsBtn);

        panel.setTop(buttonPanel);
        panel.setCenter(new ScrollPane(resultsArea));

        return panel;
    }

    private void showAddCarDialog() {
        Dialog<Car> dialog = new Dialog<>();
        dialog.setTitle("Добавить автомобиль");
        dialog.setHeaderText("Введите данные автомобиля");

        // Создаем поля формы
        TextField brandField = new TextField();
        TextField modelField = new TextField();
        TextField yearField = new TextField();
        TextField colorField = new TextField();
        TextField priceField = new TextField();
        CheckBox availableCheckBox = new CheckBox("Доступен");

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));

        grid.add(new Label("Марка:"), 0, 0);
        grid.add(brandField, 1, 0);
        grid.add(new Label("Модель:"), 0, 1);
        grid.add(modelField, 1, 1);
        grid.add(new Label("Год:"), 0, 2);
        grid.add(yearField, 1, 2);
        grid.add(new Label("Цвет:"), 0, 3);
        grid.add(colorField, 1, 3);
        grid.add(new Label("Цена:"), 0, 4);
        grid.add(priceField, 1, 4);
        grid.add(availableCheckBox, 1, 5);

        dialog.getDialogPane().setContent(grid);

        // Добавляем кнопки
        ButtonType addButtonType = new ButtonType("Добавить", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(addButtonType, ButtonType.CANCEL);

        // Обработка результата
        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == addButtonType) {
                try {
                    // Создаем автомобиль с правильным конструктором
                    String brand = brandField.getText();
                    String model = modelField.getText();
                    int year = Integer.parseInt(yearField.getText());
                    String color = colorField.getText();
                    double price = Double.parseDouble(priceField.getText());
                    boolean available = availableCheckBox.isSelected();

                    // Используем конструктор без ID (ID генерируется базой данных)
                    Car car = new Car(brand, model, year, color, price);
                    car.setAvailable(available);
                    return car;
                } catch (NumberFormatException e) {
                    showAlert("Ошибка в формате данных: год и цена должны быть числами");
                    return null;
                }
            }
            return null;
        });

        dialog.showAndWait().ifPresent(car -> {
            try {
                DAOFactory.getCarDAO().addCar(car);
                loadAllCars();
                showInfo("Автомобиль успешно добавлен");
            } catch (Exception e) {
                showAlert("Ошибка при добавлении автомобиля: " + e.getMessage());
            }
        });
    }

    private void showAddClientDialog() {
        Dialog<Client> dialog = new Dialog<>();
        dialog.setTitle("Добавить клиента");
        dialog.setHeaderText("Введите данные клиента");

        // Создаем поля формы
        TextField firstNameField = new TextField();
        TextField lastNameField = new TextField();
        TextField emailField = new TextField();
        TextField phoneField = new TextField();
        TextField budgetField = new TextField();

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));

        grid.add(new Label("Имя:"), 0, 0);
        grid.add(firstNameField, 1, 0);
        grid.add(new Label("Фамилия:"), 0, 1);
        grid.add(lastNameField, 1, 1);
        grid.add(new Label("Email:"), 0, 2);
        grid.add(emailField, 1, 2);
        grid.add(new Label("Телефон:"), 0, 3);
        grid.add(phoneField, 1, 3);
        grid.add(new Label("Бюджет:"), 0, 4);
        grid.add(budgetField, 1, 4);

        dialog.getDialogPane().setContent(grid);

        // Добавляем кнопки
        ButtonType addButtonType = new ButtonType("Добавить", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(addButtonType, ButtonType.CANCEL);

        // Обработка результата
        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == addButtonType) {
                try {
                    // Создаем клиента с правильным конструктором
                    String firstName = firstNameField.getText();
                    String lastName = lastNameField.getText();
                    String email = emailField.getText();
                    String phone = phoneField.getText();
                    double budget = Double.parseDouble(budgetField.getText());

                    // Используем конструктор без ID (ID генерируется базой данных)
                    Client client = new Client(firstName, lastName, email, phone, budget);
                    return client;
                } catch (NumberFormatException e) {
                    showAlert("Ошибка в формате данных: бюджет должен быть числом");
                    return null;
                }
            }
            return null;
        });

        dialog.showAndWait().ifPresent(client -> {
            try {
                DAOFactory.getClientDAO().addClient(client);
                loadAllClients();
                showInfo("Клиент успешно добавлен");
            } catch (Exception e) {
                showAlert("Ошибка при добавлении клиента: " + e.getMessage());
            }
        });
    }

    private void deleteSelectedCar() {
        Car selectedCar = carsTable.getSelectionModel().getSelectedItem();
        if (selectedCar == null) {
            showAlert("Выберите автомобиль для удаления");
            return;
        }

        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.setTitle("Подтверждение удаления");
        confirmation.setHeaderText("Удаление автомобиля");
        confirmation.setContentText("Вы уверены, что хотите удалить автомобиль " +
                selectedCar.getBrand() + " " + selectedCar.getModel() + "?");

        confirmation.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                try {
                    DAOFactory.getCarDAO().deleteCar(selectedCar.getId());
                    loadAllCars();
                    showInfo("Автомобиль успешно удален");
                } catch (Exception e) {
                    showAlert("Ошибка при удалении автомобиля: " + e.getMessage());
                }
            }
        });
    }

    private void deleteSelectedClient() {
        Client selectedClient = clientsTable.getSelectionModel().getSelectedItem();
        if (selectedClient == null) {
            showAlert("Выберите клиента для удаления");
            return;
        }

        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.setTitle("Подтверждение удаления");
        confirmation.setHeaderText("Удаление клиента");
        confirmation.setContentText("Вы уверены, что хотите удалить клиента " +
                selectedClient.getFirstName() + " " + selectedClient.getLastName() + "?");

        confirmation.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                try {
                    DAOFactory.getClientDAO().deleteClient(selectedClient.getId());
                    loadAllClients();
                    showInfo("Клиент успешно удален");
                } catch (Exception e) {
                    showAlert("Ошибка при удалении клиента: " + e.getMessage());
                }
            }
        });
    }

    private void searchCars() {
        try {
            String brand = searchBrandField.getText();
            List<Car> cars = DAOFactory.getCarDAO().getCarsByBrand(brand);
            updateCarsTable(cars);
        } catch (Exception ex) {
            showAlert("Ошибка: " + ex.getMessage());
        }
    }

    private void filterClients() {
        try {
            double minBudget = Double.parseDouble(minBudgetField.getText());
            double maxBudget = Double.parseDouble(maxBudgetField.getText());
            List<Client> clients = DAOFactory.getClientDAO().getClientsByBudgetRange(minBudget, maxBudget);
            updateClientsTable(clients);
        } catch (Exception ex) {
            showAlert("Ошибка: " + ex.getMessage());
        }
    }

    private void loadAllCars() {
        try {
            List<Car> cars = DAOFactory.getCarDAO().getAllCars();
            updateCarsTable(cars);
        } catch (Exception ex) {
            showAlert("Ошибка загрузки автомобилей: " + ex.getMessage());
        }
    }

    private void loadAllClients() {
        try {
            List<Client> clients = DAOFactory.getClientDAO().getAllClients();
            updateClientsTable(clients);
        } catch (Exception ex) {
            showAlert("Ошибка загрузки клиентов: " + ex.getMessage());
        }
    }

    private void updateCarsTable(List<Car> cars) {
        ObservableList<Car> carData = FXCollections.observableArrayList(cars);
        carsTable.setItems(carData);
    }

    private void updateClientsTable(List<Client> clients) {
        ObservableList<Client> clientData = FXCollections.observableArrayList(clients);
        clientsTable.setItems(clientData);
    }

    private void showAlert(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Ошибка");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showInfo(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Информация");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public static void main(String[] args) {
        launch(args);
    }

    public static void launchJavaFX() {
        launch();
    }
}