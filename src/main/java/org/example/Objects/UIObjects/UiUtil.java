package org.example.Objects.UIObjects;

import javafx.beans.property.SimpleStringProperty;
import javafx.scene.control.Alert;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TextInputDialog;
import org.example.Objects.Appointment;

import java.time.format.DateTimeFormatter;
import java.util.function.Function;

/** Small helpers shared by every page. */
public final class UiUtil {

    public static final DateTimeFormatter WHEN = DateTimeFormatter.ofPattern("EEE d MMM yyyy, h:mm a");

    private UiUtil() { }

    public static void info(String message) {
        new Alert(Alert.AlertType.INFORMATION, message).showAndWait();
    }

    public static void warn(String message) {
        new Alert(Alert.AlertType.WARNING, message).showAndWait();
    }

    public static boolean confirm(String message) {
        return new Alert(Alert.AlertType.CONFIRMATION, message).showAndWait()
                .filter(b -> b == javafx.scene.control.ButtonType.OK).isPresent();
    }

    public static <T> TableColumn<T, String> column(String title, double width, Function<T, String> text) {
        TableColumn<T, String> c = new TableColumn<>(title);
        c.setPrefWidth(width);
        c.setCellValueFactory(row -> new SimpleStringProperty(text.apply(row.getValue())));
        return c;
    }

    public static String statusText(Appointment a) {
        switch (a.getStatus()) {
            case LATE:               return "Late (reminder call needed)";
            case NO_SHOW_UNFINISHED: return "No-show (unfinished)";
            case CANCELLED:          return "Cancelled";
            default:                 return "Scheduled";
        }
    }

    /** Patient details a doctor needs before the visit. */
    public static String patientDetails(Appointment a) {
        return "Patient: " + a.getPatient().getName()
                + "\nPhone: " + a.getPatient().getPhone()
                + "\nIllness: " + a.getPatient().getIllness()
                + "\nSymptoms: " + (a.getPatient().getSymptoms().isEmpty() ? "(none given)" : a.getPatient().getSymptoms())
                + "\nWhen: " + a.getDate().format(WHEN);
    }
}
