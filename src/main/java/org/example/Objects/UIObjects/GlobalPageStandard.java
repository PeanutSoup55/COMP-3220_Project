package org.example.Objects.UIObjects;

import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import org.example.Objects.Doctor;
import org.example.Objects.Patient;
import org.example.Objects.Receptionist;
import org.example.Objects.User;
import org.example.UI.DoctorPageHome;
import org.example.UI.PatientPageHome;
import org.example.UI.ReceptionistPageHome;
import org.example.UI.RegisterForm;
import org.example.backend.AppointmentManager;
import org.example.backend.DatabaseStore;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Supplier;

public class GlobalPageStandard extends BorderPane {

    public GlobalPageStandard(User user, Runnable onLogout) {
        AppointmentManager manager = new AppointmentManager(new DatabaseStore());

        Map<String, Supplier<Node>> pages = new LinkedHashMap<>();
        String role;
        if (user instanceof Patient) {
            Patient p = (Patient) user;
            role = "Patient";
            pages.put("Book a visit", () -> PatientPageHome.book(p, manager));
            pages.put("My appointments", () -> PatientPageHome.appointments(p, manager));
            pages.put("My profile", () -> PatientPageHome.profile(p));
        } else if (user instanceof Doctor) {
            Doctor d = (Doctor) user;
            role = "Doctor";
            pages.put("Upcoming", () -> DoctorPageHome.upcoming(d, manager));
            pages.put("Treated patients", () -> DoctorPageHome.treated(d, manager));
        } else {
            Receptionist r = (Receptionist) user;
            role = "Receptionist";
            pages.put("Appointments", () -> ReceptionistPageHome.appointments(manager));
            pages.put("Doctor slots", () -> ReceptionistPageHome.slots(r));
            pages.put("Register", () -> {
                VBox form = UiUtil.card(new RegisterForm(true, null));
                form.setMaxWidth(560);
                return form;
            });
        }

        // ---- sidebar ----
        ListView<String> nav = UiUtil.sidebarList();
        nav.getItems().addAll(pages.keySet());
        VBox.setVgrow(nav, Priority.ALWAYS);

        Label name = new Label(user.getName());
        name.setStyle("-fx-font-weight: bold; " + UiUtil.BODY);
        Button logout = UiUtil.button("Log out", null);
        logout.setMaxWidth(Double.MAX_VALUE);
        logout.setOnAction(e -> onLogout.run());

        VBox sidebar = new VBox(14,
                UiUtil.label("Clinic", "brand"),
                nav,
                new VBox(2, name, UiUtil.label(role, "muted")),
                logout);
        sidebar.setStyle(UiUtil.SIDEBAR);
        sidebar.setPadding(new Insets(24, 16, 20, 16));
        sidebar.setPrefWidth(230);
        sidebar.setMinWidth(230);
        setLeft(sidebar);

        // ---- page area ----
        VBox content = new VBox(18);
        content.setStyle(UiUtil.CONTENT);
        content.setPadding(new Insets(28, 32, 28, 32));
        setCenter(content);

        nav.getSelectionModel().selectedItemProperty().addListener((o, was, title) -> {
            if (title == null) {
                return;
            }
            Node page = pages.get(title).get();
            VBox.setVgrow(page, Priority.ALWAYS);
            content.getChildren().setAll(UiUtil.label(title, "page-title"), page);
        });
        nav.getSelectionModel().selectFirst();
    }
}
