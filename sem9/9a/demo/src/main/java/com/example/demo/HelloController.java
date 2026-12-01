package com.example.demo;

import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.sql.*;

public class HelloController {

    @FXML private TableColumn<Product, String> categoryColumn;
    @FXML private ComboBox<Category> categoryCombo;
    @FXML private TableColumn<Product, String> nameColumn;
    @FXML private TextField nameField;
    @FXML private TableColumn<Product, Double> priceColumn;
    @FXML private TextField priceField;
    @FXML private TableColumn<Product, Integer> quantityColumn;
    @FXML private Spinner<Integer> quantitySpin;
    @FXML private Label statusLabel;
    @FXML private TableView<Product> table;

    private ObservableList<Category> categoryData = FXCollections.observableArrayList();
    private ObservableList<Product> productData = FXCollections.observableArrayList();

    private final String URL = "jdbc:mysql://localhost/test9a";
    private final String USERNAME = "root";
    private final String PASSWORD = "";

    @FXML private void initialize() {
        table.setItems(productData);
        categoryCombo.setItems(categoryData);
        quantitySpin.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(0, 1000000, 0));
        nameColumn.setCellValueFactory(c ->
                new ReadOnlyStringWrapper(c.getValue().getName()));
        priceColumn.setCellValueFactory(c ->
                new ReadOnlyObjectWrapper<>(c.getValue().getPrice()));
        quantityColumn.setCellValueFactory(c ->
                new ReadOnlyObjectWrapper<>(c.getValue().getQuantity()));
        categoryColumn.setCellValueFactory(c ->
                new ReadOnlyStringWrapper(c.getValue().getCategory().getName()));

        table.setOnMousePressed(e->{
            Product p = table.getSelectionModel().getSelectedItem();
            if (p != null) {
                nameField.setText(p.getName());
                priceField.setText(p.getPrice().toString());
                quantitySpin.getValueFactory()
                        .setValue(p.getQuantity());
                categoryCombo.setValue(p.getCategory());
            }
        });
        refresh();
    }

    @FXML public void refresh() {
        try (Connection con = DriverManager.getConnection(URL, USERNAME, PASSWORD)) {

            categoryData.clear();

            try (Statement st = con.createStatement();
                 ResultSet rs = st.executeQuery(
                         "SELECT id, name FROM category ORDER BY name")) {
                while (rs.next()) {
                    categoryData.add(new Category(
                            rs.getInt("id"),
                            rs.getString("name")
                    ));
                }
            }

            productData.clear();

            try (Statement st = con.createStatement();
                 ResultSet rs = st.executeQuery(
                         "SELECT id, name, price, quantity, " +
                                 "category_id FROM product ORDER BY id")) {
                while (rs.next()) {
                    Category category = null;
                    int categoryId = rs.getInt("category_id");

                    for (Category c : categoryData) {
                        if (c.getId() == categoryId) {
                            category = c;
                            break;
                        }
                    }

                    if (category != null) {
                        productData.add(new Product(
                                rs.getInt("id"),
                                rs.getString("name"),
                                rs.getDouble("price"),
                                rs.getInt("quantity"),
                                category
                        ));
                    }
                }
            }

            clearFields();
            statusLabel.setText("Produkty načítané.");

        } catch (SQLException e) {
            statusLabel.setText("Chyba DB: " + e.getMessage());
        }
    }

    @FXML public void add() {
        String sql = "INSERT INTO product " +
                "(name, price, quantity, category_id, " +
                "created_at, updated_at) " +
                "VALUES (?, ?, ?, ?, NOW(), NOW())";

        try (Connection con = DriverManager.getConnection(
                URL, USERNAME, PASSWORD);
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, nameField.getText());
            ps.setDouble(2, Double.parseDouble(priceField.getText()));
            ps.setInt(3, quantitySpin.getValue());
            ps.setInt(4, categoryCombo.getValue().getId());
            ps.executeUpdate();
            refresh();
            statusLabel.setText("Produkt pridaný.");

        } catch (SQLException | IllegalArgumentException e) {
            statusLabel.setText("Chyba: " + e.getMessage());
        }
    }

    @FXML public void save() {
        Product selected = table.getSelectionModel().getSelectedItem();

        if (selected == null) {
            statusLabel.setText("Vyber produkt v tabuľke.");
            return;
        }

        String sql = "UPDATE product SET name=?, price=?, " +
                "quantity=?, category_id=?, updated_at=NOW() " +
                "WHERE id=?";

        try (Connection con = DriverManager.getConnection(URL, USERNAME, PASSWORD);
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, nameField.getText());
            ps.setDouble(2, Double.parseDouble(priceField.getText()));
            ps.setInt(3, quantitySpin.getValue());
            ps.setInt(4, categoryCombo.getValue().getId());
            ps.setInt(5, selected.getId());
            ps.executeUpdate();

            refresh();
            statusLabel.setText("Produkt uložený.");

        } catch (SQLException | IllegalArgumentException e) {
            statusLabel.setText("Chyba: " + e.getMessage());
        }
    }

    @FXML public void delete() {
        Product selected = table.getSelectionModel().getSelectedItem();

        if (selected == null) {
            statusLabel.setText("Vyber produkt v tabuľke.");
            return;
        }

        Alert alert = new Alert(
                Alert.AlertType.CONFIRMATION,
                "Naozaj zmazať produkt " + selected.getName() + "?",
                ButtonType.YES,
                ButtonType.NO
        );

        alert.setHeaderText("Potvrdenie vymazania");

        if (alert.showAndWait().orElse(ButtonType.NO)
                != ButtonType.YES) {
            return;
        }

        try (Connection con = DriverManager.getConnection(
                URL, USERNAME, PASSWORD);
             PreparedStatement ps = con.prepareStatement(
                     "DELETE FROM product WHERE id=?")) {

            ps.setInt(1, table.getSelectionModel().getSelectedItem().getId());
            ps.executeUpdate();

            refresh();
            statusLabel.setText("Produkt vymazaný.");

        } catch (SQLException e) {
            statusLabel.setText("Chyba DB: " + e.getMessage());
        }
    }

    private void clearFields() {
        table.getSelectionModel().clearSelection();
        nameField.clear();
        priceField.clear();
        quantitySpin.getValueFactory().setValue(0);
        categoryCombo.setValue(null);
    }

    @FXML
    void searchField() {
    }

}
