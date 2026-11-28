package main.java.view;

import java.net.URL;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class Main extends Application {

    private static final String LOGIN_FXML_PATH = "/main/resources/login_form.fxml";
    private static final String STYLE_CSS_PATH = "/main/resources/css/style.css";

    @Override
    public void start(Stage primaryStage) throws Exception {
        URL fxmlUrl = getClass().getResource(LOGIN_FXML_PATH);
        if (fxmlUrl == null) {
            throw new IllegalStateException("FXML tidak ditemukan: " + LOGIN_FXML_PATH);
        }

        FXMLLoader loader = new FXMLLoader(fxmlUrl);
        Scene scene = new Scene(loader.load(), 420, 320);

        URL cssUrl = getClass().getResource(STYLE_CSS_PATH);
        if (cssUrl != null) {
            scene.getStylesheets().add(cssUrl.toExternalForm());
        }

        primaryStage.setTitle("Sistem Tagihan Apartemen - Login");
        primaryStage.setScene(scene);
        primaryStage.centerOnScreen();
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}