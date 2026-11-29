package org.example.UI;

import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import org.example.Objects.Appointment;
import org.example.Objects.AppointmentStatus;
import org.example.Objects.Doctor;
import org.example.Objects.Patient;
import org.example.Objects.UIObjects.UiUtil;
import org.example.backend.AppointmentManager;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/** Doctor tabs: who is coming (with their details) and who has been treated. */
public final class DoctorPageHome {

    private DoctorPageHome() { }

    public static VBox upcoming(Doctor doctor, AppointmentManager manager) {
        TableView<Appointment> table = new TableView<>();
        table.getColumns().add(UiUtil.<Appointment>column("When", 200, a -> a.getDate().format(UiUtil.WHEN)));
        table.getColumns().add(UiUtil.<Appointment>column("Patient", 160, a -> a.getPatient().getName()));
        table.getColumns().add(UiUtil.<Appointment>column("Illness", 160, a -> a.getPatient().getIllness()));

        TextArea details = new TextArea("Select an appointment to see the patient's details.");
        details.setEditable(false);
        details.setPrefRowCount(5);
        table.getSelectionModel().selectedItemProperty().addListener((o, was, a) -> {
            if (a != null) {
                details.setText(UiUtil.patientDetails(a));
            }
        });

        TextArea alerts = new TextArea();
        alerts.setEditable(false);
        alerts.setPrefRowCount(3);

        Runnable reload = () -> {
            List<Appointment> all = manager.getAppointmentsForDoctor(doctor.getDocID());
            table.setItems(FXCollections.observableArrayList(doctor.getUpcomingAppointments(all, LocalDateTime.now())));
            // patients flagged late show up as alerts for the doctor (problem 3)
            alerts.setText(all.stream().filter(a -> a.getStatus() == AppointmentStatus.LATE)
                    .map(Appointment::alertMessage).collect(Collectors.joining("\n")));
        };
        reload.run();
        Button refresh = new Button("Refresh");
        refresh.setOnAction(e -> reload.run());

        VBox box = new VBox(8, new Label("Alerts"), alerts, new Label("Upcoming appointments"), table,
                new Label("Patient details"), details, refresh);
        box.setPadding(new Insets(15));
        return box;
    }

    public static HBox treated(Doctor doctor, AppointmentManager manager) {
        ListView<Patient> patients = new ListView<>();
        TextArea details = new TextArea("Select a patient.");
        details.setEditable(false);

        Runnable reload = () -> {
            List<Appointment> all = manager.getAppointmentsForDoctor(doctor.getDocID());
            patients.setItems(FXCollections.observableArrayList(doctor.getTreatedPatients(all, LocalDateTime.now())));
        };
        reload.run();
        patients.getSelectionModel().selectedItemProperty().addListener((o, was, p) -> {
            if (p != null) {
                details.setText("Name: " + p.getName() + "\nPhone: " + p.getPhone() + "\nEmail: " + p.getEmail()
                        + "\nIllness: " + p.getIllness()
                        + "\nSymptoms: " + (p.getSymptoms().isEmpty() ? "(none given)" : p.getSymptoms()));
            }
        });
        Button refresh = new Button("Refresh");
        refresh.setOnAction(e -> reload.run());

        VBox left = new VBox(8, new Label("Patients you have treated (most recent first)"), patients, refresh);
        HBox box = new HBox(10, left, details);
        box.setPadding(new Insets(15));
        return box;
    }
}
