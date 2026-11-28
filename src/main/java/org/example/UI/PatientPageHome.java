package org.example.UI;

import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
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

public final class PatientPageHome {

    private PatientPageHome() { }

    public static VBox profile(Patient patient) {
        TextField name = UiUtil.field(new TextField(patient.getName()));
        TextField phone = UiUtil.field(new TextField(String.valueOf(patient.getPhone())));
        TextField illness = UiUtil.field(new TextField(patient.getIllness()));
        TextField symptoms = UiUtil.field(new TextField(patient.getSymptoms()));

        Button save = UiUtil.button("Save changes", "primary");
        save.setPrefHeight(40);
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
        g.setHgap(14);
        g.setVgap(12);
        ColumnConstraints labels = new ColumnConstraints(110);
        ColumnConstraints fields = new ColumnConstraints();
        fields.setHgrow(Priority.ALWAYS);
        g.getColumnConstraints().addAll(labels, fields);
        TextField[] all = {name, phone, illness, symptoms};
        String[] titles = {"Name", "Phone", "Illness", "Symptoms"};
        for (int i = 0; i < all.length; i++) {
            all[i].setMaxWidth(Double.MAX_VALUE);
            g.addRow(i, UiUtil.label(titles[i], "field-label"), all[i]);
        }
        g.addRow(4, UiUtil.label("Email", "field-label"), UiUtil.label(patient.getEmail(), "muted"));
        g.add(save, 1, 5);

        VBox card = UiUtil.card(g);
        card.setMaxWidth(560);
        return card;
    }

    public static HBox book(Patient patient, AppointmentManager manager) {
        ComboBox<String> specialty = new ComboBox<>(FXCollections.observableArrayList(fetchData.getSpecialties()));
        specialty.setPromptText("Choose a specialty");
        UiUtil.comboCells(specialty, s -> s);

        ListView<Doctor> doctors = UiUtil.list();
        UiUtil.listCells(doctors, UiUtil::doctorName);
        doctors.setPlaceholder(new Label("Pick a specialty to see doctors"));
        VBox.setVgrow(doctors, Priority.ALWAYS);

        ListView<String> slots = UiUtil.list();
        UiUtil.listCells(slots, UiUtil::slotText);
        slots.setPlaceholder(new Label("Pick a doctor to see times"));
        VBox.setVgrow(slots, Priority.ALWAYS);

        specialty.setOnAction(e -> {
            doctors.setItems(FXCollections.observableArrayList(fetchData.getDoctors(specialty.getValue())));
            slots.getItems().clear();
        });
        doctors.getSelectionModel().selectedItemProperty().addListener((o, was, d) ->
                slots.setItems(d == null ? FXCollections.observableArrayList()
                        : FXCollections.observableArrayList(fetchData.getOpenSlots(d.getDocID()))));

        Button book = UiUtil.button("Book selected time", "primary");
        book.setPrefHeight(40);
        book.setMaxWidth(Double.MAX_VALUE);
        book.setOnAction(e -> {
            Doctor d = doctors.getSelectionModel().getSelectedItem();
            String slot = slots.getSelectionModel().getSelectedItem();
            if (d == null || slot == null) {
                UiUtil.warn("Pick a doctor and a time.");
                return;
            }
            if (manager.book(patient, d, slot)) {
                UiUtil.info("Booked with Dr. " + d.getName() + " on " + UiUtil.slotText(slot) + ".");
            } else {
                UiUtil.warn("That time is no longer available.");
            }
            slots.setItems(FXCollections.observableArrayList(fetchData.getOpenSlots(d.getDocID())));
        });

        VBox left = UiUtil.card(UiUtil.label("SPECIALTY", "section-label"), specialty,
                UiUtil.label("DOCTOR", "section-label"), doctors);
        VBox right = UiUtil.card(UiUtil.label("AVAILABLE TIMES", "section-label"), slots, book);
        HBox row = new HBox(18, left, right);
        HBox.setHgrow(left, Priority.ALWAYS);
        HBox.setHgrow(right, Priority.ALWAYS);
        left.setPrefWidth(300);
        right.setPrefWidth(300);
        return row;
    }

    public static VBox appointments(Patient patient, AppointmentManager manager) {
        TableView<Appointment> table = UiUtil.table();
        table.getColumns().add(UiUtil.<Appointment>column("When", 190, a -> a.getDate().format(UiUtil.WHEN)));
        table.getColumns().add(UiUtil.<Appointment>column("Doctor", 190, a -> UiUtil.doctorName(a.getDoctor())));
        table.getColumns().add(UiUtil.<Appointment>column("Where", 80, Appointment::getLocation));
        table.getColumns().add(UiUtil.statusColumn(110));
        VBox.setVgrow(table, Priority.ALWAYS);

        VBox banner = new VBox();
        Runnable reload = () -> {
            List<Appointment> mine = manager.getAppointmentsForPatient(patient.getPatientID());
            table.setItems(FXCollections.observableArrayList(mine));
            // a late patient is told the clinic will call (problem 3: alert to the patient)
            banner.getChildren().clear();
            mine.stream().filter(a -> a.getStatus() == AppointmentStatus.LATE).findFirst().ifPresent(a -> {
                Label l = UiUtil.label("You are marked late for your appointment with Dr. " + a.getDoctor().getName()
                        + ". The clinic will call you on " + patient.getPhone() + ".", "banner-warn");
                l.setWrapText(true);
                banner.getChildren().add(l);
            });
        };
        reload.run();

        Button cancel = UiUtil.button("Cancel appointment", "danger");
        cancel.setOnAction(e -> {
            Appointment a = table.getSelectionModel().getSelectedItem();
            if (a == null) {
                UiUtil.warn("Select an appointment first.");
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
        Button refresh = UiUtil.button("Refresh", null);
        refresh.setOnAction(e -> reload.run());

        VBox card = UiUtil.card(banner, table, new HBox(10, cancel, refresh));
        card.setPadding(new Insets(16, 20, 20, 20));
        return card;
    }
}
