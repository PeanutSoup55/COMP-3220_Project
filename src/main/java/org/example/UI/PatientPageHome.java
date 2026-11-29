package org.example.UI;

import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import org.example.Objects.Appointment;
import org.example.Objects.AppointmentStatus;
import org.example.Objects.Doctor;
import org.example.Objects.Patient;
import org.example.Objects.UIObjects.UiUtil;
import org.example.backend.AppointmentManager;
import org.example.backend.fetchData;

import java.time.LocalDateTime;
import java.util.List;

/** The three patient tabs. Each method builds one tab's content. */
public final class PatientPageHome {

    private PatientPageHome() { }

    public static GridPane profile(Patient patient) {
        TextField name = new TextField(patient.getName());
        TextField phone = new TextField(String.valueOf(patient.getPhone()));
        TextField illness = new TextField(patient.getIllness());
        TextField symptoms = new TextField(patient.getSymptoms());
        Button save = new Button("Save");
        save.setOnAction(e -> {
            long number;
            try {
                number = Long.parseLong(phone.getText().replaceAll("[^0-9]", ""));
            } catch (NumberFormatException ex) {
                UiUtil.warn("Enter a valid phone number.");
                return;
            }
            if (patient.updateProfile(name.getText(), (int) number, illness.getText(), symptoms.getText())) {
                UiUtil.info("Profile saved.");
            } else {
                UiUtil.warn("Could not save. Name and illness are required and the phone must be 7-15 digits.");
            }
        });
        GridPane g = new GridPane();
        g.setPadding(new Insets(15));
        g.setHgap(10);
        g.setVgap(8);
        g.addRow(0, new Label("Name"), name);
        g.addRow(1, new Label("Phone"), phone);
        g.addRow(2, new Label("Illness"), illness);
        g.addRow(3, new Label("Symptoms"), symptoms);
        g.addRow(4, new Label("Email"), new Label(patient.getEmail()));
        g.add(save, 1, 5);
        return g;
    }

    public static VBox book(Patient patient, AppointmentManager manager) {
        ComboBox<String> specialty = new ComboBox<>(FXCollections.observableArrayList(fetchData.getSpecialties()));
        specialty.setPromptText("Specialty");
        ListView<Doctor> doctors = new ListView<>();
        ListView<String> slots = new ListView<>();
        doctors.setPrefHeight(150);
        slots.setPrefHeight(200);

        specialty.setOnAction(e -> {
            doctors.setItems(FXCollections.observableArrayList(fetchData.getDoctors(specialty.getValue())));
            slots.getItems().clear();
        });
        doctors.getSelectionModel().selectedItemProperty().addListener((o, was, d) -> {
            slots.setItems(d == null ? FXCollections.observableArrayList()
                    : FXCollections.observableArrayList(fetchData.getOpenSlots(d.getDocID())));
        });

        Button book = new Button("Book selected time");
        book.setOnAction(e -> {
            Doctor d = doctors.getSelectionModel().getSelectedItem();
            String slot = slots.getSelectionModel().getSelectedItem();
            if (d == null || slot == null) {
                UiUtil.warn("Pick a doctor and a time.");
                return;
            }
            if (manager.book(patient, d, slot)) {
                UiUtil.info("Booked with Dr. " + d.getName() + " at " + slot + ".");
            } else {
                UiUtil.warn("That time is no longer available.");
            }
            slots.setItems(FXCollections.observableArrayList(fetchData.getOpenSlots(d.getDocID())));
        });

        VBox box = new VBox(8, new Label("Specialty"), specialty, new Label("Doctors"), doctors,
                new Label("Available times"), slots, book);
        box.setPadding(new Insets(15));
        return box;
    }

    public static VBox appointments(Patient patient, AppointmentManager manager) {
        TableView<Appointment> table = new TableView<>();
        table.getColumns().add(UiUtil.<Appointment>column("When", 200, a -> a.getDate().format(UiUtil.WHEN)));
        table.getColumns().add(UiUtil.<Appointment>column("Doctor", 160, a -> a.getDoctor().toString()));
        table.getColumns().add(UiUtil.<Appointment>column("Where", 90, Appointment::getLocation));
        table.getColumns().add(UiUtil.<Appointment>column("Status", 200, UiUtil::statusText));

        Label notice = new Label();
        Button cancel = new Button("Cancel selected");
        Button refresh = new Button("Refresh");

        Runnable reload = () -> {
            List<Appointment> mine = manager.getAppointmentsForPatient(patient.getPatientID());
            table.setItems(FXCollections.observableArrayList(mine));
            // a late patient is told the clinic will call (problem 3: alert to the patient)
            notice.setText(mine.stream().filter(a -> a.getStatus() == AppointmentStatus.LATE)
                    .findFirst().map(a -> "You are marked late for your appointment with Dr. "
                            + a.getDoctor().getName() + ". The clinic will call you on " + patient.getPhone() + ".")
                    .orElse(""));
        };
        reload.run();
        refresh.setOnAction(e -> reload.run());

        cancel.setOnAction(e -> {
            Appointment a = table.getSelectionModel().getSelectedItem();
            if (a == null) {
                return;
            }
            if (manager.cancelOwn(a.getId(), patient.getPatientID())) {
                UiUtil.info("Appointment cancelled.");
            } else if (a.getStatus() == AppointmentStatus.SCHEDULED
                    && a.getDate().minusHours(AppointmentManager.LATE_CANCEL_HOURS).isBefore(LocalDateTime.now())) {
                UiUtil.warn("Within " + AppointmentManager.LATE_CANCEL_HOURS
                        + " hours of the visit, please phone the clinic to cancel.");
            } else {
                UiUtil.warn("This appointment can't be cancelled.");
            }
            reload.run();
        });

        VBox box = new VBox(8, notice, table, new javafx.scene.layout.HBox(8, cancel, refresh));
        box.setPadding(new Insets(15));
        return box;
    }
}
