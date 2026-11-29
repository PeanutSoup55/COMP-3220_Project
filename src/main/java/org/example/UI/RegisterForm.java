package org.example.UI;

import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import org.example.Objects.UIObjects.UiUtil;
import org.example.backend.signup;

/**
 * Sign-up form. Patients use it from the login screen; the receptionist uses it
 * (with allowStaff = true) to register patients and doctors.
 */
public class RegisterForm extends GridPane {

    private final ComboBox<String> role = new ComboBox<>();
    private final TextField name = new TextField();
    private final TextField email = new TextField();
    private final PasswordField password = new PasswordField();
    private final TextField phone = new TextField();
    private final Label extra1Label = new Label();
    private final TextField extra1 = new TextField();
    private final Label extra2Label = new Label();
    private final TextField extra2 = new TextField();

    /** @param onDone run after a successful registration (may be null) */
    public RegisterForm(boolean allowStaff, Runnable onDone) {
        setPadding(new Insets(15));
        setHgap(10);
        setVgap(8);

        role.getItems().add("Patient");
        if (allowStaff) {
            role.getItems().addAll("Doctor", "Receptionist");
        }
        role.setValue("Patient");
        role.setOnAction(e -> updateExtras());

        addRow(0, new Label("Account type"), role);
        addRow(1, new Label("Name"), name);
        addRow(2, new Label("Email"), email);
        addRow(3, new Label("Password"), password);
        addRow(4, new Label("Phone"), phone);
        addRow(5, extra1Label, extra1);
        addRow(6, extra2Label, extra2);

        Button submit = new Button("Register");
        submit.setOnAction(e -> submit(onDone));
        add(submit, 1, 7);
        updateExtras();
    }

    private void updateExtras() {
        String r = role.getValue();
        boolean patient = "Patient".equals(r);
        boolean doctor = "Doctor".equals(r);
        extra1Label.setText(patient ? "Illness" : doctor ? "Specialty" : "");
        extra2Label.setText(patient ? "Symptoms (optional)" : doctor ? "Emergency phone" : "");
        extra1.setVisible(patient || doctor);
        extra2.setVisible(patient || doctor);
        extra1Label.setVisible(patient || doctor);
        extra2Label.setVisible(patient || doctor);
    }

    private void submit(Runnable onDone) {
        String result;
        switch (role.getValue()) {
            case "Doctor":
                result = signup.signupDoctor(name.getText(), email.getText(), password.getText(),
                        phone.getText(), extra1.getText(), extra2.getText());
                break;
            case "Receptionist":
                result = signup.signupReceptionist(name.getText(), email.getText(), password.getText(), phone.getText());
                break;
            default:
                result = signup.signupPatient(name.getText(), email.getText(), password.getText(),
                        phone.getText(), extra1.getText(), extra2.getText());
        }
        if (result.equals("success")) {
            UiUtil.info("Registered.");
            name.clear(); email.clear(); password.clear(); phone.clear(); extra1.clear(); extra2.clear();
            if (onDone != null) {
                onDone.run();
            }
        } else {
            UiUtil.warn("Could not register: " + result);
        }
    }
}
