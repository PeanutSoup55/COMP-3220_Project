package org.example.UI;

import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

/** Patient self-registration, reached from the login screen. */
public class SignupPage extends VBox {

    public SignupPage(Runnable backToLogin) {
        super(10);
        setPadding(new Insets(20));
        Button back = new Button("Back to login");
        back.setOnAction(e -> backToLogin.run());
        getChildren().addAll(new Label("Create a patient account"), new RegisterForm(false, backToLogin), back);
    }
}
