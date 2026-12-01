package com.example.demo1;

import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.sql.*;
import java.time.LocalDate;

public class HelloController {

    @FXML private TableView<Expense> table;
    @FXML private TableColumn<Expense, Integer> idColumn;
    @FXML private TableColumn<Expense, Double> priceColumn;
    @FXML private TableColumn<Expense, LocalDate> dateColumn;
    @FXML private TableColumn<Expense, String> shopColumn;
    @FXML private TableColumn<Expense, String> categoryColumn;

    @FXML private TextField searchField;
    @FXML private TextField priceField;
    @FXML private DatePicker datePicker;
    @FXML private ComboBox<Shop> shopCombo;
    @FXML private ComboBox<Category> categoryCombo;
    @FXML private Label statusLabel;

    private final ObservableList<Category> categoryData = FXCollections.observableArrayList();
    private final ObservableList<Shop> shopData = FXCollections.observableArrayList();
    private final ObservableList<Expense> expenseData = FXCollections.observableArrayList();
    private FilteredList<Expense> filteredExpenses;

    private final String URL = "jdbc:mysql://localhost/expenses_db";
    private final String USERNAME = "root";
    private final String PASSWORD = "";

    @FXML
    private void initialize() {
        shopCombo.setItems(shopData);
        categoryCombo.setItems(categoryData);

        idColumn.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getId()));
        priceColumn.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getPrice()));
        dateColumn.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getDate()));
        shopColumn.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getShop().getName()));
        categoryColumn.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getCategory().getName()));

        filteredExpenses = new FilteredList<>(expenseData, p -> true);
        table.setItems(filteredExpenses);

        searchField.textProperty().addListener((obs, oldVal, newVal) -> filterByCategory(newVal));

        table.setOnMousePressed(e -> {
            Expense selected = table.getSelectionModel().getSelectedItem();
            if (selected != null) {
                priceField.setText(String.valueOf(selected.getPrice()));
                datePicker.setValue(selected.getDate());
                shopCombo.setValue(selected.getShop());
                categoryCombo.setValue(selected.getCategory());
            }
        });

        refresh();
    }

    private void filterByCategory(String query) {
        if (query == null || query.isBlank()) {
            filteredExpenses.setPredicate(expense -> true);
        } else {
            String lower = query.toLowerCase().trim();
            filteredExpenses.setPredicate(expense ->
                    expense.getCategory() != null &&
                            expense.getCategory().getName().toLowerCase().contains(lower)
            );
        }
    }

    @FXML
    public void refresh() {
        try (Connection con = DriverManager.getConnection(URL, USERNAME, PASSWORD)) {

            categoryData.clear();
            try (Statement st = con.createStatement();
                 ResultSet rs = st.executeQuery("SELECT id, name FROM category ORDER BY name")) {
                while (rs.next()) {
                    categoryData.add(new Category(rs.getInt("id"), rs.getString("name")));
                }
            }

            shopData.clear();
            try (Statement st = con.createStatement();
                 ResultSet rs = st.executeQuery("SELECT id, name FROM shop ORDER BY name")) {
                while (rs.next()) {
                    shopData.add(new Shop(rs.getInt("id"), rs.getString("name")));
                }
            }

            expenseData.clear();
            try (Statement st = con.createStatement();
                 ResultSet rs = st.executeQuery(
                         "SELECT id, price, date, shop_id, category_id FROM expense ORDER BY id")) {
                while (rs.next()) {
                    int shopId = rs.getInt("shop_id");
                    int categoryId = rs.getInt("category_id");

                    Shop shop = shopData.stream()
                            .filter(s -> s.getId() == shopId)
                            .findFirst()
                            .orElse(null);

                    Category category = categoryData.stream()
                            .filter(c -> c.getId() == categoryId)
                            .findFirst()
                            .orElse(null);

                    Date sqlDate = rs.getDate("date");
                    LocalDate localDate = (sqlDate != null) ? sqlDate.toLocalDate() : null;

                    if (shop != null && category != null) {
                        expenseData.add(new Expense(
                                rs.getInt("id"),
                                rs.getDouble("price"),
                                localDate,
                                shop,
                                category
                        ));
                    }
                }
            }

            clearFields();
            filterByCategory(searchField.getText());
            setStatus("Výdavky načítané.");

        } catch (SQLException e) {
            e.printStackTrace();
            setStatus("Chyba DB: " + e.getMessage());
        }
    }

    @FXML
    public void addNew() {
        if (!validateInputs()) return;

        String sql = "INSERT INTO expense (price, date, shop_id, category_id) VALUES (?, ?, ?, ?)";

        try (Connection con = DriverManager.getConnection(URL, USERNAME, PASSWORD);
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setDouble(1, Double.parseDouble(priceField.getText().replace(",", ".")));
            ps.setDate(2, Date.valueOf(datePicker.getValue()));
            ps.setInt(3, shopCombo.getValue().getId());
            ps.setInt(4, categoryCombo.getValue().getId());
            ps.executeUpdate();

            refresh();
            setStatus("Výdavok pridaný.");

        } catch (SQLException | IllegalArgumentException e) {
            e.printStackTrace();
            setStatus("Chyba pri pridávaní: " + e.getMessage());
        }
    }

    @FXML
    public void save() {
        Expense selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            addNew();
            return;
        }

        if (!validateInputs()) return;

        String sql = "UPDATE expense SET price=?, date=?, shop_id=?, category_id=? WHERE id=?";

        try (Connection con = DriverManager.getConnection(URL, USERNAME, PASSWORD);
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setDouble(1, Double.parseDouble(priceField.getText().replace(",", ".")));
            ps.setDate(2, Date.valueOf(datePicker.getValue()));
            ps.setInt(3, shopCombo.getValue().getId());
            ps.setInt(4, categoryCombo.getValue().getId());
            ps.setInt(5, selected.getId());
            ps.executeUpdate();

            refresh();
            setStatus("Výdavok upravený.");

        } catch (SQLException | IllegalArgumentException e) {
            e.printStackTrace();
            setStatus("Chyba pri úprave: " + e.getMessage());
        }
    }

    @FXML
    public void delete() {
        Expense selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            setStatus("Vyber výdavok v tabuľke.");
            return;
        }

        Alert alert = new Alert(
                Alert.AlertType.CONFIRMATION,
                "Naozaj chcete zmazať výdavok v sume " + selected.getPrice() + " (" + selected.getCategory().getName() + ")?",
                ButtonType.YES,
                ButtonType.NO
        );
        alert.setTitle("Potvrdenie vymazania");
        alert.setHeaderText(null);

        if (alert.showAndWait().orElse(ButtonType.NO) != ButtonType.YES) {
            return;
        }

        try (Connection con = DriverManager.getConnection(URL, USERNAME, PASSWORD);
             PreparedStatement ps = con.prepareStatement("DELETE FROM expense WHERE id=?")) {

            ps.setInt(1, selected.getId());
            ps.executeUpdate();

            refresh();
            setStatus("Výdavok vymazaný.");

        } catch (SQLException e) {
            e.printStackTrace();
            setStatus("Chyba DB: " + e.getMessage());
        }
    }

    private boolean validateInputs() {
        if (priceField.getText().isBlank() || datePicker.getValue() == null
                || shopCombo.getValue() == null || categoryCombo.getValue() == null) {
            setStatus("Vyplň všetky polia (Price, Date, Shop, Category).");
            return false;
        }
        try {
            Double.parseDouble(priceField.getText().replace(",", "."));
        } catch (NumberFormatException e) {
            setStatus("Suma (Price) musí byť číslo.");
            return false;
        }
        return true;
    }

    private void clearFields() {
        table.getSelectionModel().clearSelection();
        priceField.clear();
        datePicker.setValue(null);
        shopCombo.setValue(null);
        categoryCombo.setValue(null);
    }

    private void setStatus(String text) {
        if (statusLabel != null) {
            statusLabel.setText(text);
        }
    }
}
