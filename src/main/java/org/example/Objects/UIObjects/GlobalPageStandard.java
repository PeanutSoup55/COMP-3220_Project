package org.example.Objects.UIObjects;

import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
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

/** The window every signed-in user sees: a header plus the tabs that belong to their role. */
public class GlobalPageStandard extends BorderPane {

    public GlobalPageStandard(User user, Runnable onLogout) {
        AppointmentManager manager = new AppointmentManager(new DatabaseStore());

        Label who = new Label(user.getName());
        Button logout = new Button("Log out");
        logout.setOnAction(e -> onLogout.run());
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox header = new HBox(10, new Label("Clinic"), spacer, who, logout);
        header.setPadding(new Insets(10));
        setTop(header);

        TabPane tabs = new TabPane();
        tabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        if (user instanceof Patient) {
            Patient p = (Patient) user;
            tabs.getTabs().addAll(
                    tab("My profile", PatientPageHome.profile(p)),
                    tab("Book", PatientPageHome.book(p, manager)),
                    tab("My appointments", PatientPageHome.appointments(p, manager)));
        } else if (user instanceof Doctor) {
            Doctor d = (Doctor) user;
            tabs.getTabs().addAll(
                    tab("Upcoming", DoctorPageHome.upcoming(d, manager)),
                    tab("Treated patients", DoctorPageHome.treated(d, manager)));
        } else if (user instanceof Receptionist) {
            Receptionist r = (Receptionist) user;
            tabs.getTabs().addAll(
                    tab("Appointments", ReceptionistPageHome.appointments(manager)),
                    tab("Doctor slots", ReceptionistPageHome.slots(r)),
                    tab("Register", new RegisterForm(true, null)));
        }
        setCenter(tabs);
    }

    private static Tab tab(String title, javafx.scene.Node content) {
        return new Tab(title, content);
    }
}
