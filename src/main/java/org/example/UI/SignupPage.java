package org.example.UI;

import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import org.example.Objects.UIObjects.UiUtil;

public class SignupPage extends VBox {

    public SignupPage(Runnable backToLogin) {
        super(14);
        setStyle(UiUtil.CARD);
        setPadding(new Insets(32));
        setMaxWidth(480);
        setMaxHeight(USE_PREF_SIZE);

        Button back = UiUtil.button("Back to login", "ghost");
        back.setOnAction(e -> backToLogin.run());
        getChildren().addAll(
                UiUtil.label("Create your account", "page-title"),
                UiUtil.label("Patients can book and manage their own visits.", "muted"),
                new RegisterForm(false, backToLogin),
                back);
    }
}
