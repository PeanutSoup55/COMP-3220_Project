package org.example.UI;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import org.example.Objects.User;
import org.example.backend.login;

import java.util.function.Consumer;

public class LoginPage extends VBox {

    /**
     * @param onLogin called with the Patient, Doctor or Receptionist who signed in
     * @param onSignup called when "Create account" is pressed
     */
    public LoginPage(Consumer<User> onLogin, Runnable onSignup) {
        super(10);
        setAlignment(Pos.CENTER);
        setPadding(new Insets(30));
        setMaxWidth(320);

        TextField email = new TextField();
        email.setPromptText("Email");
        PasswordField password = new PasswordField();
        password.setPromptText("Password");
        Label error = new Label();

        Button submit = new Button("Log in");
        submit.setDefaultButton(true);
        submit.setOnAction(e -> {
            User user = login.login(email.getText(), password.getText());
            if (user == null) {
                error.setText("Wrong email or password.");
            } else {
                onLogin.accept(user);
            }
        });
        Button signup = new Button("Create account");
        signup.setOnAction(e -> onSignup.run());

        getChildren().addAll(new Label("Clinic appointments"), email, password, error, submit, signup);
    }
}
