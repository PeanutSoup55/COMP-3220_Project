package org.example.UI;

import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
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

public final class DoctorPageHome {

    private DoctorPageHome() { }

    public static VBox upcoming(Doctor doctor, AppointmentManager manager) {
        TableView<Appointment> table = UiUtil.table();
        table.getColumns().add(UiUtil.<Appointment>column("When", 190, a -> a.getDate().format(UiUtil.WHEN)));
        table.getColumns().add(UiUtil.<Appointment>column("Patient", 140, a -> a.getPatient().getName()));
        table.getColumns().add(UiUtil.<Appointment>column("Illness", 140, a -> a.getPatient().getIllness()));
        VBox.setVgrow(table, Priority.ALWAYS);

        Label details = new Label("Select an appointment to see the patient's details.");
        details.setWrapText(true);
        details.setStyle(UiUtil.MUTED);
        table.getSelectionModel().selectedItemProperty().addListener((o, was, a) -> {
            if (a != null) {
                details.setText(UiUtil.patientDetails(a));
                details.setStyle(UiUtil.BODY);
            }
        });

        VBox alerts = new VBox(8);   // patients flagged late (problem 3)
        Runnable reload = () -> {
            List<Appointment> all = manager.getAppointmentsForDoctor(doctor.getDocID());
            table.setItems(FXCollections.observableArrayList(doctor.getUpcomingAppointments(all, LocalDateTime.now())));
            alerts.getChildren().clear();
            for (Appointment a : all) {
                if (a.getStatus() == AppointmentStatus.LATE) {
                    Label l = UiUtil.label(a.alertMessage(), "banner-warn");
                    l.setWrapText(true);
                    alerts.getChildren().add(l);
                }
            }
        };
        reload.run();
        Button refresh = UiUtil.button("Refresh", null);
        refresh.setOnAction(e -> reload.run());

        VBox listCard = UiUtil.card(table, refresh);
        HBox.setHgrow(listCard, Priority.ALWAYS);
        VBox detailCard = UiUtil.card(UiUtil.label("PATIENT DETAILS", "section-label"), details);
        detailCard.setPrefWidth(280);
        detailCard.setMinWidth(280);
        HBox row = new HBox(18, listCard, detailCard);
        VBox page = new VBox(14, alerts, row);
        VBox.setVgrow(row, Priority.ALWAYS);
        return page;
    }

    public static HBox treated(Doctor doctor, AppointmentManager manager) {
        ListView<Patient> patients = UiUtil.list();
        UiUtil.listCells(patients, p -> p.getName() + "  ·  " + p.getIllness());
        patients.setPlaceholder(new Label("No treated patients yet"));
        VBox.setVgrow(patients, Priority.ALWAYS);

        Label details = new Label("Select a patient.");
        details.setWrapText(true);
        details.setStyle(UiUtil.MUTED);

        Runnable reload = () -> {
            List<Appointment> all = manager.getAppointmentsForDoctor(doctor.getDocID());
            patients.setItems(FXCollections.observableArrayList(doctor.getTreatedPatients(all, LocalDateTime.now())));
        };
        reload.run();
        patients.getSelectionModel().selectedItemProperty().addListener((o, was, p) -> {
            if (p != null) {
                details.setStyle(UiUtil.BODY);
                details.setText(p.getName() + "\n\nPhone\n" + p.getPhone() + "\n\nEmail\n" + p.getEmail()
                        + "\n\nIllness\n" + p.getIllness()
                        + "\n\nSymptoms\n" + (p.getSymptoms().isEmpty() ? "None given" : p.getSymptoms()));
            }
        });
        Button refresh = UiUtil.button("Refresh", null);
        refresh.setOnAction(e -> reload.run());

        VBox left = UiUtil.card(UiUtil.label("MOST RECENTLY SEEN FIRST", "section-label"), patients, refresh);
        VBox right = UiUtil.card(UiUtil.label("PATIENT DETAILS", "section-label"), details);
        right.setPrefWidth(300);
        right.setMinWidth(300);
        HBox.setHgrow(left, Priority.ALWAYS);
        return new HBox(18, left, right);
    }
}
