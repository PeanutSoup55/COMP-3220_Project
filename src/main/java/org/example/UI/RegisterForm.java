package org.example.UI;

import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;
import org.example.Objects.UIObjects.UiUtil;
import org.example.backend.signup;


public class RegisterForm extends GridPane {

    private final ComboBox<String> role = new ComboBox<>();
    private final TextField name = UiUtil.field(new TextField());
    private final TextField email = UiUtil.field(new TextField());
    private final PasswordField password = UiUtil.field(new PasswordField());
    private final TextField phone = UiUtil.field(new TextField());
    private final Label extra1Label = UiUtil.label("", "field-label");
    private final TextField extra1 = UiUtil.field(new TextField());
    private final Label extra2Label = UiUtil.label("", "field-label");
    private final TextField extra2 = UiUtil.field(new TextField());

    public RegisterForm(boolean allowStaff, Runnable onDone) {
        setHgap(14);
        setVgap(12);
        setPadding(new Insets(4, 0, 4, 0));
        ColumnConstraints labels = new ColumnConstraints(130);
        ColumnConstraints fields = new ColumnConstraints();
        fields.setHgrow(Priority.ALWAYS);
        getColumnConstraints().addAll(labels, fields);

        role.getItems().add("Patient");
        if (allowStaff) {
            role.getItems().addAll("Doctor", "Receptionist");
        }
        role.setValue("Patient");
        UiUtil.comboCells(role, s -> s);
        role.setOnAction(e -> updateExtras());

        row(0, "Account type", role);
        row(1, "Name", name);
        row(2, "Email", email);
        row(3, "Password", password);
        row(4, "Phone", phone);
        addRow(5, extra1Label, extra1);
        addRow(6, extra2Label, extra2);
        extra1.setMaxWidth(Double.MAX_VALUE);
        extra2.setMaxWidth(Double.MAX_VALUE);

        Button submit = UiUtil.button("Register", "primary");
        submit.setPrefHeight(40);
        submit.setMaxWidth(Double.MAX_VALUE);
        submit.setOnAction(e -> submit(onDone));
        add(submit, 1, 7);
        updateExtras();
    }

    private void row(int r, String text, javafx.scene.Node field) {
        addRow(r, UiUtil.label(text, "field-label"), field);
        if (field instanceof TextField) {
            ((TextField) field).setMaxWidth(Double.MAX_VALUE);
        }
    }

    private void updateExtras() {
        String r = role.getValue();
        boolean patient = "Patient".equals(r);
        boolean doctor = "Doctor".equals(r);
        extra1Label.setText(patient ? "Illness" : doctor ? "Specialty" : "");
        extra2Label.setText(patient ? "Symptoms (optional)" : doctor ? "Emergency phone" : "");
        boolean show = patient || doctor;
        for (javafx.scene.Node n : new javafx.scene.Node[]{extra1, extra2, extra1Label, extra2Label}) {
            n.setVisible(show);
            n.setManaged(show);
        }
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
