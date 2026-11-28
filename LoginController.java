package main.java.controller;

import java.io.IOException;
import java.sql.SQLException;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import main.java.database.ApartemenDAO;
import main.java.model.Admin;

public class LoginController {

    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private Label errorLabel;

    private final ApartemenDAO apartemenDAO = new ApartemenDAO();

    @FXML
    public void handleLogin(ActionEvent event) {
        String username = usernameField.getText() != null ? usernameField.getText().trim() : "";
        String password = passwordField.getText() != null ? passwordField.getText() : "";

        if (username.isEmpty() || password.isEmpty()) {
            setError("Username dan Password tidak boleh kosong!", "Validasi Login", Alert.AlertType.WARNING);
            return;
        }

        try {
            if (!apartemenDAO.testConnection()) {
                setError("Tidak dapat terhubung ke database PostgreSQL.", "Koneksi Database Gagal", Alert.AlertType.ERROR);
                return;
            }

            Admin loggedInAdmin = apartemenDAO.authenticateLogin(username, password);
            if (loggedInAdmin != null) {
                openMainWindow(event, loggedInAdmin);
            } else {
                setError("Username atau Password salah!", "Login Gagal", Alert.AlertType.ERROR);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            setError("Gagal autentikasi ke database: " + e.getMessage(), "Error Database", Alert.AlertType.ERROR);
        }
    }

    private void openMainWindow(ActionEvent event, Admin loggedInAdmin) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/main/resources/main_window.fxml"));
            Parent root = loader.load();

            MainWindowController controller = loader.getController();
            if (controller != null) {
                controller.setLoggedInUser(loggedInAdmin.getUsername());
            }

            Scene scene = new Scene(root, 1100, 720);
            if (getClass().getResource("/main/resources/css/style.css") != null) {
                scene.getStylesheets().add(getClass().getResource("/main/resources/css/style.css").toExternalForm());
            }

            Stage mainStage = new Stage();
            mainStage.setTitle("Apartemen Hub - Sistem Manajemen Tagihan & Invoice");
            mainStage.setScene(scene);
            mainStage.centerOnScreen();
            mainStage.show();

            Stage currentStage = getCurrentStage(event);
            if (currentStage != null) {
                currentStage.close();
            }

            mainStage.setOnCloseRequest(e -> {
                Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
                alert.setTitle("Exit Application");
                alert.setHeaderText("Application will exit...");
                alert.setContentText("Are you sure you want to exit and close all windows?");

                var result = alert.showAndWait();
                if (result.isPresent() && result.get() == ButtonType.OK) {
                    Platform.exit();
                } else {
                    e.consume();
                }
            });
        } catch (IOException e) {
            e.printStackTrace();
            setError("Gagal membuka halaman utama: " + e.getMessage(), "Error", Alert.AlertType.ERROR);
        }
    }

    private Stage getCurrentStage(ActionEvent event) {
        if (event != null && event.getSource() instanceof Node sourceNode && sourceNode.getScene() != null) {
            return (Stage) sourceNode.getScene().getWindow();
        }
        if (usernameField != null && usernameField.getScene() != null) {
            return (Stage) usernameField.getScene().getWindow();
        }
        return null;
    }

    private void setError(String message, String title, Alert.AlertType type) {
        if (errorLabel != null) {
            errorLabel.setText(message);
        }
        showAlert(type, title, message);
    }

    private void showAlert(Alert.AlertType type, String title, String msg) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }
}