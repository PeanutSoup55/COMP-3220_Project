package org.example;

import javafx.application.Application;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import org.example.Objects.UIObjects.GlobalPageStandard;
import org.example.Objects.UIObjects.UiUtil;
import org.example.UI.LoginPage;
import org.example.UI.SignupPage;
import org.example.backend.DatabaseStore;

public class Main extends Application {

    private Stage stage;

    @Override
    public void start(Stage stage) {
        new DatabaseStore().createTables();
        this.stage = stage;
        stage.setTitle("Clinic appointments");
        stage.setMinWidth(900);
        stage.setMinHeight(600);
        showLogin();
        stage.show();
    }

    private void showLogin() {
        Parent login = new LoginPage(
                user -> setScene(new GlobalPageStandard(user, this::showLogin)),
                this::showSignup);
        setScene(centered(login));
    }

    private void showSignup() {
        setScene(centered(new SignupPage(this::showLogin)));
    }

    private static StackPane centered(Parent card) {
        StackPane backdrop = new StackPane(card);
        backdrop.setAlignment(Pos.CENTER);
        return backdrop;
    }

    /** Keeps the current window size when moving between screens. */
    private void setScene(Parent root) {
        double w = stage.getScene() == null ? 1040 : stage.getScene().getWidth();
        double h = stage.getScene() == null ? 680 : stage.getScene().getHeight();
        UiUtil.applyTheme(root, "-fx-background-color: #f5f5f7;");
        Scene scene = new Scene(root, w, h);
        stage.setScene(scene);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
