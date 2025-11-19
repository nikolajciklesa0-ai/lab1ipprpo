package gstu.autosalon.ui.javafx.controllers;

import gstu.autosalon.dao.DAOFactory;
import gstu.autosalon.model.Car;
import gstu.autosalon.model.Client;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;

public class MainController implements Initializable {

    // === Автомобили ===
    @FXML private TableView<Car> carsTable;
    @FXML private TableColumn<Car, Long> carIdColumn;
    @FXML private TableColumn<Car, String> carBrandColumn;
    @FXML private TableColumn<Car, String> carModelColumn;
    @FXML private TableColumn<Car, Integer> carYearColumn;
    @FXML private TableColumn<Car, String> carColorColumn;
    @FXML private TableColumn<Car, Double> carPriceColumn;
    @FXML private TableColumn<Car, Boolean> carAvailableColumn;

    @FXML private TextField carBrandField;
    @FXML private TextField carModelField;
    @FXML private TextField carYearField;
    @FXML private TextField carColorField;
    @FXML private TextField carPriceField;
    @FXML private CheckBox carAvailableCheckBox;

    @FXML private TextField searchBrandField;

    // === Клиенты ===
    @FXML private TableView<Client> clientsTable;
    @FXML private TableColumn<Client, Long> clientIdColumn;
    @FXML private TableColumn<Client, String> clientFirstNameColumn;
    @FXML private TableColumn<Client, String> clientLastNameColumn;
    @FXML private TableColumn<Client, String> clientEmailColumn;
    @FXML private TableColumn<Client, String> clientPhoneColumn;
    @FXML private TableColumn<Client, Double> clientBudgetColumn;

    @FXML private TextField clientFirstNameField;
    @FXML private TextField clientLastNameField;
    @FXML private TextField clientEmailField;
    @FXML private TextField clientPhoneField;
    @FXML private TextField clientBudgetField;

    @FXML private TextField minBudgetField;
    @FXML private TextField maxBudgetField;

    private ObservableList<Car> carData = FXCollections.observableArrayList();
    private ObservableList<Client> clientData = FXCollections.observableArrayList();

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        initializeCarsTable();
        initializeClientsTable();
        loadAllData();
    }

    private void initializeCarsTable() {
        // Настройка колонок для автомобилей
        carIdColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        carBrandColumn.setCellValueFactory(new PropertyValueFactory<>("brand"));
        carModelColumn.setCellValueFactory(new PropertyValueFactory<>("model"));
        carYearColumn.setCellValueFactory(new PropertyValueFactory<>("year"));
        carColorColumn.setCellValueFactory(new PropertyValueFactory<>("color"));
        carPriceColumn.setCellValueFactory(new PropertyValueFactory<>("price"));
        carAvailableColumn.setCellValueFactory(new PropertyValueFactory<>("available"));

        // Форматирование цены
        carPriceColumn.setCellFactory(column -> new TableCell<Car, Double>() {
            @Override
            protected void updateItem(Double price, boolean empty) {
                super.updateItem(price, empty);
                if (empty || price == null) {
                    setText(null);
                } else {
                    setText(String.format("%,.2f руб.", price));
                }
            }
        });

        // Форматирование доступности
        carAvailableColumn.setCellFactory(column -> new TableCell<Car, Boolean>() {
            @Override
            protected void updateItem(Boolean available, boolean empty) {
                super.updateItem(available, empty);
                if (empty) {
                    setText(null);
                } else {
                    setText(available ? "✓ В наличии" : "✗ Продано");
                    setStyle(available ? "-fx-text-fill: green;" : "-fx-text-fill: red;");
                }
            }
        });

        carsTable.setItems(carData);

        // Обработчик выбора строки
        carsTable.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            if (newSelection != null) {
                fillCarFields(newSelection);
            }
        });
    }

    private void initializeClientsTable() {
        // Настройка колонок для клиентов
        clientIdColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        clientFirstNameColumn.setCellValueFactory(new PropertyValueFactory<>("firstName"));
        clientLastNameColumn.setCellValueFactory(new PropertyValueFactory<>("lastName"));
        clientEmailColumn.setCellValueFactory(new PropertyValueFactory<>("email"));
        clientPhoneColumn.setCellValueFactory(new PropertyValueFactory<>("phone"));
        clientBudgetColumn.setCellValueFactory(new PropertyValueFactory<>("budget"));

        // Форматирование бюджета
        clientBudgetColumn.setCellFactory(column -> new TableCell<Client, Double>() {
            @Override
            protected void updateItem(Double budget, boolean empty) {
                super.updateItem(budget, empty);
                if (empty || budget == null) {
                    setText(null);
                } else {
                    setText(String.format("%,.2f руб.", budget));
                }
            }
        });

        clientsTable.setItems(clientData);

        // Обработчик выбора строки
        clientsTable.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            if (newSelection != null) {
                fillClientFields(newSelection);
            }
        });
    }

    private void loadAllData() {
        loadAllCars();
        loadAllClients();
    }

    // === Методы для автомобилей ===

    @FXML
    private void loadAllCars() {
        try {
            List<Car> cars = DAOFactory.getCarDAO().getAllCars();
            carData.setAll(cars);
            clearCarFields();
            showAlert(Alert.AlertType.INFORMATION, "Успех", "Данные автомобилей обновлены");
        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, "Ошибка", "Не удалось загрузить автомобили: " + e.getMessage());
        }
    }

    @FXML
    private void searchCarsByBrand() {
        String brand = searchBrandField.getText().trim();
        if (brand.isEmpty()) {
            loadAllCars();
            return;
        }

        try {
            List<Car> cars = DAOFactory.getCarDAO().getCarsByBrand(brand);
            carData.setAll(cars);

            if (cars.isEmpty()) {
                showAlert(Alert.AlertType.INFORMATION, "Результаты поиска",
                        "Автомобили марки '" + brand + "' не найдены");
            }
        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, "Ошибка поиска", e.getMessage());
        }
    }

    @FXML
    private void addCar() {
        if (!validateCarInput()) {
            return;
        }

        try {
            Car car = createCarFromFields();
            boolean success = DAOFactory.getCarDAO().addCar(car);

            if (success) {
                showAlert(Alert.AlertType.INFORMATION, "Успех", "Автомобиль успешно добавлен");
                loadAllCars();
                clearCarFields();
            } else {
                showAlert(Alert.AlertType.ERROR, "Ошибка", "Не удалось добавить автомобиль");
            }
        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, "Ошибка", e.getMessage());
        }
    }

    @FXML
    private void updateCar() {
        Car selectedCar = carsTable.getSelectionModel().getSelectedItem();
        if (selectedCar == null) {
            showAlert(Alert.AlertType.WARNING, "Предупреждение", "Выберите автомобиль для редактирования");
            return;
        }

        if (!validateCarInput()) {
            return;
        }

        try {
            Car updatedCar = createCarFromFields();
            updatedCar.setId(selectedCar.getId());

            boolean success = DAOFactory.getCarDAO().updateCar(updatedCar);

            if (success) {
                showAlert(Alert.AlertType.INFORMATION, "Успех", "Автомобиль успешно обновлен");
                loadAllCars();
                clearCarFields();
            } else {
                showAlert(Alert.AlertType.ERROR, "Ошибка", "Не удалось обновить автомобиль");
            }
        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, "Ошибка", e.getMessage());
        }
    }

    @FXML
    private void deleteCar() {
        Car selectedCar = carsTable.getSelectionModel().getSelectedItem();
        if (selectedCar == null) {
            showAlert(Alert.AlertType.WARNING, "Предупреждение", "Выберите автомобиль для удаления");
            return;
        }

        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.setTitle("Подтверждение удаления");
        confirmation.setHeaderText("Удаление автомобиля");
        confirmation.setContentText("Вы уверены, что хотите удалить автомобиль " +
                selectedCar.getBrand() + " " + selectedCar.getModel() + "?");

        if (confirmation.showAndWait().get() == ButtonType.OK) {
            try {
                boolean success = DAOFactory.getCarDAO().deleteCar(selectedCar.getId());

                if (success) {
                    showAlert(Alert.AlertType.INFORMATION, "Успех", "Автомобиль успешно удален");
                    loadAllCars();
                    clearCarFields();
                } else {
                    showAlert(Alert.AlertType.ERROR, "Ошибка", "Не удалось удалить автомобиль");
                }
            } catch (Exception e) {
                showAlert(Alert.AlertType.ERROR, "Ошибка", e.getMessage());
            }
        }
    }

    // === Методы для клиентов ===

    @FXML
    private void loadAllClients() {
        try {
            List<Client> clients = DAOFactory.getClientDAO().getAllClients();
            clientData.setAll(clients);
            clearClientFields();
            showAlert(Alert.AlertType.INFORMATION, "Успех", "Данные клиентов обновлены");
        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, "Ошибка", "Не удалось загрузить клиентов: " + e.getMessage());
        }
    }

    @FXML
    private void searchClientsByBudget() {
        try {
            double minBudget = Double.parseDouble(minBudgetField.getText());
            double maxBudget = Double.parseDouble(maxBudgetField.getText());

            if (minBudget > maxBudget) {
                showAlert(Alert.AlertType.ERROR, "Ошибка", "Минимальный бюджет не может быть больше максимального");
                return;
            }

            List<Client> clients = DAOFactory.getClientDAO().getClientsByBudgetRange(minBudget, maxBudget);
            clientData.setAll(clients);

            if (clients.isEmpty()) {
                showAlert(Alert.AlertType.INFORMATION, "Результаты поиска",
                        "Клиенты с бюджетом от " + minBudget + " до " + maxBudget + " не найдены");
            }
        } catch (NumberFormatException e) {
            showAlert(Alert.AlertType.ERROR, "Ошибка", "Введите корректные числовые значения для бюджета");
        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, "Ошибка поиска", e.getMessage());
        }
    }

    @FXML
    private void addClient() {
        if (!validateClientInput()) {
            return;
        }

        try {
            Client client = createClientFromFields();
            boolean success = DAOFactory.getClientDAO().addClient(client);

            if (success) {
                showAlert(Alert.AlertType.INFORMATION, "Успех", "Клиент успешно добавлен");
                loadAllClients();
                clearClientFields();
            } else {
                showAlert(Alert.AlertType.ERROR, "Ошибка", "Не удалось добавить клиента");
            }
        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, "Ошибка", e.getMessage());
        }
    }

    @FXML
    private void updateClient() {
        Client selectedClient = clientsTable.getSelectionModel().getSelectedItem();
        if (selectedClient == null) {
            showAlert(Alert.AlertType.WARNING, "Предупреждение", "Выберите клиента для редактирования");
            return;
        }

        if (!validateClientInput()) {
            return;
        }

        try {
            Client updatedClient = createClientFromFields();
            updatedClient.setId(selectedClient.getId());

            boolean success = DAOFactory.getClientDAO().updateClient(updatedClient);

            if (success) {
                showAlert(Alert.AlertType.INFORMATION, "Успех", "Клиент успешно обновлен");
                loadAllClients();
                clearClientFields();
            } else {
                showAlert(Alert.AlertType.ERROR, "Ошибка", "Не удалось обновить клиента");
            }
        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, "Ошибка", e.getMessage());
        }
    }

    @FXML
    private void deleteClient() {
        Client selectedClient = clientsTable.getSelectionModel().getSelectedItem();
        if (selectedClient == null) {
            showAlert(Alert.AlertType.WARNING, "Предупреждение", "Выберите клиента для удаления");
            return;
        }

        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.setTitle("Подтверждение удаления");
        confirmation.setHeaderText("Удаление клиента");
        confirmation.setContentText("Вы уверены, что хотите удалить клиента " +
                selectedClient.getFirstName() + " " + selectedClient.getLastName() + "?");

        if (confirmation.showAndWait().get() == ButtonType.OK) {
            try {
                boolean success = DAOFactory.getClientDAO().deleteClient(selectedClient.getId());

                if (success) {
                    showAlert(Alert.AlertType.INFORMATION, "Успех", "Клиент успешно удален");
                    loadAllClients();
                    clearClientFields();
                } else {
                    showAlert(Alert.AlertType.ERROR, "Ошибка", "Не удалось удалить клиента");
                }
            } catch (Exception e) {
                showAlert(Alert.AlertType.ERROR, "Ошибка", e.getMessage());
            }
        }
    }

    // === Вспомогательные методы ===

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

    private void fillCarFields(Car car) {
        carBrandField.setText(car.getBrand());
        carModelField.setText(car.getModel());
        carYearField.setText(String.valueOf(car.getYear()));
        carColorField.setText(car.getColor());
        carPriceField.setText(String.valueOf(car.getPrice()));
        carAvailableCheckBox.setSelected(car.isAvailable());
    }

    private void fillClientFields(Client client) {
        clientFirstNameField.setText(client.getFirstName());
        clientLastNameField.setText(client.getLastName());
        clientEmailField.setText(client.getEmail() != null ? client.getEmail() : "");
        clientPhoneField.setText(client.getPhone() != null ? client.getPhone() : "");
        clientBudgetField.setText(String.valueOf(client.getBudget()));
    }

    private void clearCarFields() {
        carBrandField.clear();
        carModelField.clear();
        carYearField.clear();
        carColorField.clear();
        carPriceField.clear();
        carAvailableCheckBox.setSelected(true);
        carsTable.getSelectionModel().clearSelection();
    }

    private void clearClientFields() {
        clientFirstNameField.clear();
        clientLastNameField.clear();
        clientEmailField.clear();
        clientPhoneField.clear();
        clientBudgetField.clear();
        clientsTable.getSelectionModel().clearSelection();
    }

    private boolean validateCarInput() {
        if (carBrandField.getText().trim().isEmpty() ||
                carModelField.getText().trim().isEmpty() ||
                carYearField.getText().trim().isEmpty() ||
                carColorField.getText().trim().isEmpty() ||
                carPriceField.getText().trim().isEmpty()) {

            showAlert(Alert.AlertType.ERROR, "Ошибка", "Заполните все поля для автомобиля");
            return false;
        }

        try {
            Integer.parseInt(carYearField.getText());
            Double.parseDouble(carPriceField.getText());
        } catch (NumberFormatException e) {
            showAlert(Alert.AlertType.ERROR, "Ошибка", "Год и цена должны быть числовыми значениями");
            return false;
        }

        return true;
    }

    private boolean validateClientInput() {
        if (clientFirstNameField.getText().trim().isEmpty() ||
                clientLastNameField.getText().trim().isEmpty() ||
                clientBudgetField.getText().trim().isEmpty()) {

            showAlert(Alert.AlertType.ERROR, "Ошибка", "Заполните обязательные поля для клиента (Имя, Фамилия, Бюджет)");
            return false;
        }

        try {
            Double.parseDouble(clientBudgetField.getText());
        } catch (NumberFormatException e) {
            showAlert(Alert.AlertType.ERROR, "Ошибка", "Бюджет должен быть числовым значением");
            return false;
        }

        return true;
    }

    private void showAlert(Alert.AlertType alertType, String title, String message) {
        Alert alert = new Alert(alertType);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}