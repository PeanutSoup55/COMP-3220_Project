package org.example.UI;

import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import org.example.Objects.Appointment;
import org.example.Objects.AppointmentStatus;
import org.example.Objects.Doctor;
import org.example.Objects.Receptionist;
import org.example.Objects.UIObjects.UiUtil;
import org.example.backend.AppointmentManager;
import org.example.backend.fetchData;

/** Front-desk tabs: run the day's appointments and manage doctor time slots. */
public final class ReceptionistPageHome {

    private ReceptionistPageHome() { }

    public static VBox appointments(AppointmentManager manager) {
        TableView<Appointment> table = new TableView<>();
        table.getColumns().add(UiUtil.<Appointment>column("When", 190, a -> a.getDate().format(UiUtil.WHEN)));
        table.getColumns().add(UiUtil.<Appointment>column("Patient", 130, a -> a.getPatient().getName()));
        table.getColumns().add(UiUtil.<Appointment>column("Phone", 110, a -> String.valueOf(a.getPatient().getPhone())));
        table.getColumns().add(UiUtil.<Appointment>column("Doctor", 150, a -> a.getDoctor().toString()));
        table.getColumns().add(UiUtil.<Appointment>column("Status", 190, UiUtil::statusText));

        Runnable reload = () -> table.setItems(FXCollections.observableArrayList(manager.getAllAppointments()));
        reload.run();

        Button late = new Button("Patient is late");
        late.setOnAction(e -> {
            Appointment a = table.getSelectionModel().getSelectedItem();
            if (a == null) {
                return;
            }
            String alert = manager.handleLate(a.getId());
            if (alert.isEmpty()) {
                UiUtil.warn("Only a scheduled appointment can be marked late.");
            } else {
                UiUtil.info(alert);        // prompts the receptionist to make the reminder call
            }
            reload.run();
        });

        Button noShow = new Button("No-show: rebook");
        noShow.setOnAction(e -> {
            Appointment a = table.getSelectionModel().getSelectedItem();
            if (a == null) {
                return;
            }
            if (a.getStatus() != AppointmentStatus.SCHEDULED && a.getStatus() != AppointmentStatus.LATE) {
                UiUtil.warn("Only a scheduled or late appointment can be a no-show.");
                return;
            }
            Appointment next = manager.handleNoShowAndRebook(a.getId());
            if (next == null) {
                UiUtil.warn("Marked as no-show (unfinished). Dr. " + a.getDoctor().getName()
                        + " has no free slot left, so nothing was rebooked.");
            } else {
                UiUtil.info("Marked as no-show (unfinished). " + a.getPatient().getName()
                        + " is rebooked with Dr. " + next.getDoctor().getName() + " on "
                        + next.getDate().format(UiUtil.WHEN) + ".");
            }
            reload.run();
        });

        Button cancel = new Button("Cancel (override)");
        cancel.setOnAction(e -> {
            Appointment a = table.getSelectionModel().getSelectedItem();
            if (a != null && UiUtil.confirm("Cancel this appointment?")) {
                if (!manager.cancelAny(a.getId())) {
                    UiUtil.warn("This appointment can't be cancelled.");
                }
                reload.run();
            }
        });
        Button refresh = new Button("Refresh");
        refresh.setOnAction(e -> reload.run());

        VBox box = new VBox(8, table, new HBox(8, late, noShow, cancel, refresh));
        box.setPadding(new Insets(15));
        return box;
    }

    public static VBox slots(Receptionist receptionist) {
        ComboBox<Doctor> doctor = new ComboBox<>(FXCollections.observableArrayList(fetchData.getDoctors(null)));
        doctor.setPromptText("Doctor");
        ListView<String> slots = new ListView<>();
        TextField newSlot = new TextField();
        newSlot.setPromptText("yyyy-MM-dd HH:mm");
        Button add = new Button("Add");
        Button remove = new Button("Remove selected");

        Runnable reload = () -> {
            Doctor d = doctor.getValue();
            slots.setItems(d == null ? FXCollections.observableArrayList()
                    : FXCollections.observableArrayList(fetchData.getSlots(d.getDocID())));
        };
        doctor.setOnAction(e -> reload.run());

        add.setOnAction(e -> {
            if (doctor.getValue() == null) {
                UiUtil.warn("Pick a doctor first.");
                return;
            }
            try {
                receptionist.addSlot(doctor.getValue(), newSlot.getText());
                newSlot.clear();
            } catch (IllegalArgumentException ex) {
                UiUtil.warn(ex.getMessage());
            }
            reload.run();
        });
        remove.setOnAction(e -> {
            String slot = slots.getSelectionModel().getSelectedItem();
            if (doctor.getValue() == null || slot == null) {
                return;
            }
            try {
                receptionist.removeSlot(doctor.getValue(), slot);
            } catch (IllegalStateException ex) {
                UiUtil.warn("That time is booked. Cancel the appointment first.");
            }
            reload.run();
        });

        VBox box = new VBox(8, new Label("Doctor"), doctor, slots, new HBox(8, newSlot, add), remove);
        box.setPadding(new Insets(15));
        return box;
    }
}
