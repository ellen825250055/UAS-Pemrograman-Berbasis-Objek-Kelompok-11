package main.java.controller;

import java.io.IOException;
import java.net.URL;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.stage.Stage;

public class MainWindowController {

    @FXML private Label userLabel;
    @FXML private TabPane mainTabPane;

    public void setLoggedInUser(String username) {
        if (userLabel != null) {
            userLabel.setText("Hi, " + username);
        }
    }

    @FXML
    public void initialize() {
        handleOpenUnit();
    }

    @FXML
    private void handleOpenUnit() {
        openTab("Manage Unit", "/main/resources/unit_table.fxml");
    }

    @FXML
    private void handleOpenTagihan() {
        openTab("Manage Tagihan", "/main/resources/tagihan_table.fxml");
    }

    @FXML
    private void handleOpenInvoice() {
        openTab("Manage Invoice", "/main/resources/invoice_pembayaran_table.fxml");
    }

    private void openTab(String title, String fxmlPath) {
        if (mainTabPane == null) {
            return;
        }
        for (Tab tab : mainTabPane.getTabs()) {
            if (title.equals(tab.getText())) {
                mainTabPane.getSelectionModel().select(tab);
                return;
            }
        }
        try {
            URL fxmlUrl = getClass().getResource(fxmlPath);
            if (fxmlUrl == null) {
                showAlert(Alert.AlertType.ERROR, "File Tidak Ditemukan", "FXML tidak ditemukan: " + fxmlPath);
                return;
            }
            FXMLLoader loader = new FXMLLoader(fxmlUrl);
            Node content = loader.load();
            Tab newTab = new Tab(title, content);
            mainTabPane.getTabs().add(newTab);
            mainTabPane.getSelectionModel().select(newTab);
        } catch (IOException e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Error", "Gagal membuka tab " + title + ": " + e.getMessage());
        }
    }

    @FXML
    private void handleLogout() {
        try {
            URL loginUrl = getClass().getResource("/main/resources/login_form.fxml");
            if (loginUrl == null) {
                showAlert(Alert.AlertType.ERROR, "File Tidak Ditemukan", "login_form.fxml tidak ditemukan!");
                return;
            }
            FXMLLoader loader = new FXMLLoader(loginUrl);
            Scene scene = new Scene(loader.load(), 420, 320);

            URL cssUrl = getClass().getResource("/main/resources/css/style.css");
            if (cssUrl != null) {
                scene.getStylesheets().add(cssUrl.toExternalForm());
            }

            if (mainTabPane != null && mainTabPane.getScene() != null) {
                Stage stage = (Stage) mainTabPane.getScene().getWindow();
                stage.setTitle("Sistem Tagihan Apartemen - Login");
                stage.setScene(scene);
                stage.centerOnScreen();
            }
        } catch (IOException e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Error", "Gagal kembali ke halaman login: " + e.getMessage());
        }
    }

    private void showAlert(Alert.AlertType type, String title, String msg) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }
}