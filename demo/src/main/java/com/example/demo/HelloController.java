package com.example.demo;

import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.sql.*;


public class HelloController {
    private final String URL = "jdbc:mysql://localhost:3306/courses";
    private final String USER = "root";
    private final String PASSWORD = "";

    @FXML private TableView<Enrollment> table;
    @FXML private TextField txt1, txt2;
    @FXML private ComboBox<Course> comboBox;
    @FXML private TableColumn<Enrollment, String> t_name;
    @FXML private TableColumn<Enrollment, String> t_surname;
    @FXML private TableColumn<Enrollment, String> t_course;
    @FXML private TableColumn<Enrollment, String> t_date;
    @FXML private DatePicker datePicker;

    private ObservableList<Enrollment> enrollments = FXCollections.observableArrayList();
    private ObservableList<Course> courses = FXCollections.observableArrayList();

    @FXML
    private void initialize() throws SQLException {
        table.setItems(enrollments);
        comboBox.setItems(courses);

        t_name.setCellValueFactory(c->new ReadOnlyStringWrapper(c.getValue().getName()));
        t_surname.setCellValueFactory(c->new ReadOnlyStringWrapper(c.getValue().getSurname()));
        t_course.setCellValueFactory(c->new ReadOnlyStringWrapper(c.getValue().getCourse().getName()));
        t_date.setCellValueFactory(c->new ReadOnlyStringWrapper(c.getValue().getDate()));

        getCourses();
        getEnrollments();

        table.setOnMousePressed(event -> {
            if(table.getSelectionModel().getSelectedIndex() != -1){
                Enrollment enrollment = table.getSelectionModel().getSelectedItem();
                txt1.setText(enrollment.getName());
                txt2.setText(enrollment.getSurname());
                datePicker.getEditor().setText(enrollment.getDate());
                comboBox.getSelectionModel().select(enrollment.getCourse());
            }
        });
    }

    private void getCourses() {
        try {
            Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
            String query = "SELECT id, name FROm course";
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(query);
            while (rs.next()) {
                courses.add(new Course(rs.getInt("id"),rs.getString("name")));
            }
            conn.close();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    private void getEnrollments() throws SQLException {
        enrollments.clear();
        Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
        String query = "SELECT id, name, surname, date, course_id FROM enrollment";
        ResultSet rs = conn.createStatement().executeQuery(query);
        while (rs.next()) {
            Course c = null;
            for (Course course : courses) {
                if (course.getId() == rs.getInt("course_id")) {
                    c=course;
                    break;
                }
            }
            enrollments.add(new Enrollment(rs.getInt("id"),rs.getString("name"),rs.getString("surname"),rs.getString("date"),c));
        }
        conn.close();
    }

    @FXML
    private void add(){
        try {
            Connection connection = DriverManager.getConnection(URL, USER, PASSWORD);
            String query = "INSERT INTO enrollment(name, surname, date, course_id) VALUES (?,?,?,?)";
            PreparedStatement ps = connection.prepareStatement(query);
            ps.setString(1, txt1.getText());
            ps.setString(2, txt2.getText());
            ps.setString(3, datePicker.getEditor().getText());
            ps.setInt(4, comboBox.getSelectionModel().getSelectedIndex());
            ps.executeUpdate();

            connection.close();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }


    }

    @FXML
    private void remove(){
        if(table.getSelectionModel().getSelectedIndex() != -1){
            Alert a = new Alert(Alert.AlertType.CONFIRMATION, "Are you sure you want to remove this enrollment?",
                    ButtonType.YES, ButtonType.NO);
            a.setTitle("watch out");
            if(a.showAndWait().get() == ButtonType.YES){
                try {
                    Connection connection = DriverManager.getConnection(URL, USER, PASSWORD);
                    String query = "DELETE FROM enrollment WHERE id = ?";
                    PreparedStatement ps = connection.prepareStatement(query);
                    ps.setInt(1, table.getSelectionModel().getSelectedItem().getId());
                    ps.executeUpdate();
                    connection.close();

                    getEnrollments();


                } catch (SQLException e) {
                    throw new RuntimeException(e);
                }
            }


        }
    }

    @FXML
    private void update(){
        if(table.getSelectionModel().getSelectedIndex() != -1){
            try {
                Connection connection = DriverManager.getConnection(URL, USER, PASSWORD);
                String query = "UPDATE enrollment SET name=?, surname=?, date=?, course_id WHERE id=?";
                PreparedStatement ps = connection.prepareStatement(query);
                ps.setString(1, txt1.getText());
                ps.setString(2, txt2.getText());
                ps.setString(3, datePicker.getEditor().getText());
                ps.setInt(4, comboBox.getSelectionModel().getSelectedIndex());
                ps.setInt(5, table.getSelectionModel().getSelectedIndex());
                ps.executeUpdate();
                connection.close();

            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
        }
    }



}
