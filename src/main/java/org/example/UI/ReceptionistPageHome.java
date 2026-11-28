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
import javafx.scene.layout.Priority;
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
        TableView<Appointment> table = UiUtil.table();
        table.getColumns().add(UiUtil.<Appointment>column("When", 170, a -> a.getDate().format(UiUtil.WHEN)));
        table.getColumns().add(UiUtil.<Appointment>column("Patient", 110, a -> a.getPatient().getName()));
        table.getColumns().add(UiUtil.<Appointment>column("Phone", 100, a -> String.valueOf(a.getPatient().getPhone())));
        table.getColumns().add(UiUtil.<Appointment>column("Doctor", 170, a -> UiUtil.doctorName(a.getDoctor())));
        table.getColumns().add(UiUtil.statusColumn(100));
        VBox.setVgrow(table, Priority.ALWAYS);

        Runnable reload = () -> table.setItems(FXCollections.observableArrayList(manager.getAllAppointments()));
        reload.run();

        Button late = UiUtil.button("Patient is late", "primary");
        late.setOnAction(e -> {
            Appointment a = table.getSelectionModel().getSelectedItem();
            if (a == null) {
                UiUtil.warn("Select an appointment first.");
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

        Button noShow = UiUtil.button("No-show and rebook", null);
        noShow.setOnAction(e -> {
            Appointment a = table.getSelectionModel().getSelectedItem();
            if (a == null) {
                UiUtil.warn("Select an appointment first.");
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

        Button cancel = UiUtil.button("Cancel (override)", "danger");
        cancel.setOnAction(e -> {
            Appointment a = table.getSelectionModel().getSelectedItem();
            if (a == null) {
                UiUtil.warn("Select an appointment first.");
                return;
            }
            if (UiUtil.confirm("Cancel this appointment?") && !manager.cancelAny(a.getId())) {
                UiUtil.warn("This appointment can't be cancelled.");
            }
            reload.run();
        });
        Button refresh = UiUtil.button("Refresh", "ghost");
        refresh.setOnAction(e -> reload.run());

        return UiUtil.card(table, new HBox(10, late, noShow, cancel, refresh));
    }

    public static HBox slots(Receptionist receptionist) {
        ComboBox<Doctor> doctor = new ComboBox<>(FXCollections.observableArrayList(fetchData.getDoctors(null)));
        UiUtil.comboCells(doctor, UiUtil::doctorName);
        doctor.setPromptText("Choose a doctor");

        ListView<String> slots = UiUtil.list();
        UiUtil.listCells(slots, UiUtil::slotText);
        slots.setPlaceholder(new Label("Choose a doctor to see their times"));
        VBox.setVgrow(slots, Priority.ALWAYS);

        TextField newSlot = UiUtil.field(new TextField());
        newSlot.setPromptText("yyyy-MM-dd HH:mm");
        HBox.setHgrow(newSlot, Priority.ALWAYS);
        Button add = UiUtil.button("Add time", "primary");
        Button remove = UiUtil.button("Remove selected", "danger");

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
                UiUtil.warn("Pick a doctor and a time to remove.");
                return;
            }
            try {
                receptionist.removeSlot(doctor.getValue(), slot);
            } catch (IllegalStateException ex) {
                UiUtil.warn("That time is booked. Cancel the appointment first.");
            }
            reload.run();
        });

        VBox left = UiUtil.card(UiUtil.label("DOCTOR", "section-label"), doctor,
                UiUtil.label("ADD A TIME", "section-label"), new HBox(10, newSlot, add));
        left.setPrefWidth(340);
        left.setMinWidth(340);
        VBox right = UiUtil.card(UiUtil.label("OFFERED TIMES", "section-label"), slots, remove);
        HBox.setHgrow(right, Priority.ALWAYS);
        return new HBox(18, left, right);
    }
}
