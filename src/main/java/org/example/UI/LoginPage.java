package org.example.UI;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import org.example.Objects.UIObjects.UiUtil;
import org.example.Objects.User;
import org.example.backend.login;

import java.util.function.Consumer;

public class LoginPage extends VBox {

    public LoginPage(Consumer<User> onLogin, Runnable onSignup) {
        super(12);
        setStyle(UiUtil.CARD);
        setPadding(new Insets(32));
        setMaxWidth(380);
        setMaxHeight(USE_PREF_SIZE);

        TextField email = UiUtil.field(new TextField());
        email.setPromptText("Email");
        PasswordField password = UiUtil.field(new PasswordField());
        password.setPromptText("Password");
        Label error = UiUtil.label("", "error");
        error.setManaged(false);

        Button submit = UiUtil.button("Log in", "primary");
        submit.setDefaultButton(true);
        submit.setMaxWidth(Double.MAX_VALUE);
        submit.setPrefHeight(40);
        submit.setOnAction(e -> {
            User user = login.login(email.getText(), password.getText());
            if (user == null) {
                error.setText("Wrong email or password.");
                error.setManaged(true);
            } else {
                onLogin.accept(user);
            }
        });
        Button signup = UiUtil.button("Create an account", "ghost");
        signup.setMaxWidth(Double.MAX_VALUE);
        signup.setOnAction(e -> onSignup.run());

        getChildren().addAll(
                UiUtil.label("Welcome back", "page-title"),
                UiUtil.label("Sign in to manage your appointments.", "muted"),
                spacer(), email, password, error, submit, signup);
    }

    private static Label spacer() {
        Label s = new Label();
        s.setMinHeight(4);
        return s;
    }
}
