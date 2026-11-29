package org.example;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.example.Objects.UIObjects.GlobalPageStandard;
import org.example.UI.LoginPage;
import org.example.UI.SignupPage;
import org.example.backend.DatabaseStore;

public class Main extends Application {

    private Stage stage;

    @Override
    public void start(Stage stage) {
        new DatabaseStore().createTables();      // creates or upgrades the tables before any screen opens
        this.stage = stage;
        stage.setTitle("Clinic appointments");
        showLogin();
        stage.show();
    }

    private void showLogin() {
        stage.setScene(new Scene(new LoginPage(
                user -> stage.setScene(new Scene(new GlobalPageStandard(user, this::showLogin), 900, 600)),
                this::showSignup), 400, 350));
    }

    private void showSignup() {
        stage.setScene(new Scene(new SignupPage(this::showLogin), 450, 450));
    }

    public static void main(String[] args) {
        launch(args);
    }
}
