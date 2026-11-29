package org.example.Objects.UIObjects;

import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;
import org.example.Objects.Appointment;
import org.example.Objects.Doctor;
import org.example.backend.DatabaseStore;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.function.Function;

public final class UiUtil {

    public static final DateTimeFormatter WHEN = DateTimeFormatter.ofPattern("EEE d MMM yyyy, h:mm a");

    // ---- colours ----
    static final String BLUE = "#007aff";
    static final String TEXT = "#1d1d1f";
    static final String GREY = "#6e6e73";
    static final String CANVAS = "#f5f5f7";

    // ---- style strings ----
    private static final String ROOT =
            "-fx-font-family: 'SF Pro Text', 'Segoe UI', 'Helvetica Neue', Arial, sans-serif; -fx-font-size: 14px;"
                    + "-fx-base: #ffffff; -fx-background: " + CANVAS + ";"
                    + "-fx-control-inner-background: #ffffff; -fx-control-inner-background-alt: #ffffff;"
                    + "-fx-accent: " + BLUE + "; -fx-selection-bar: " + BLUE + "; -fx-selection-bar-non-focused: #cfe3ff;"
                    + "-fx-focus-color: transparent; -fx-faint-focus-color: transparent;";

    public static final String CARD = "-fx-background-color: white; -fx-background-radius: 14; -fx-padding: 20;"
            + "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.08), 14, 0, 0, 2);";
    static final String SIDEBAR = "-fx-background-color: #ebebf0; -fx-border-color: transparent #d8d8de transparent transparent;";
    static final String CONTENT = "-fx-background-color: " + CANVAS + ";";
    public static final String MUTED = "-fx-text-fill: " + GREY + ";";
    public static final String BODY = "-fx-text-fill: " + TEXT + ";";

    private static final String FIELD = "-fx-background-color: white; -fx-background-insets: 0; -fx-background-radius: 9;"
            + "-fx-border-color: #d1d1d6; -fx-border-radius: 9; -fx-border-width: 1; -fx-padding: 9 12 9 12;"
            + "-fx-prompt-text-fill: #aeaeb2; -fx-text-fill: " + TEXT + ";";
    private static final String FIELD_FOCUS = FIELD.replace("#d1d1d6", BLUE)
            + "-fx-effect: dropshadow(gaussian, rgba(0,122,255,0.35), 5, 0.4, 0, 0);";
    private static final String COMBO = "-fx-background-color: white; -fx-background-insets: 0; -fx-background-radius: 9;"
            + "-fx-border-color: #d1d1d6; -fx-border-radius: 9; -fx-padding: 3 4 3 4;";
    private static final String COMBO_FOCUS = COMBO.replace("#d1d1d6", BLUE);
    private static final String LIST = "-fx-background-color: white; -fx-background-insets: 0; -fx-background-radius: 10;"
            + "-fx-border-color: #e5e5ea; -fx-border-radius: 10; -fx-padding: 4;";
    private static final String SIDEBAR_LIST = "-fx-background-color: transparent; -fx-background-insets: 0;"
            + "-fx-border-color: transparent; -fx-padding: 0;";
    private static final String TABLE = "-fx-background-color: transparent; -fx-background-insets: 0;"
            + "-fx-border-color: transparent; -fx-padding: 0;";
    private static final String TABLE_CELL = "-fx-padding: 0 12 0 12; -fx-alignment: CENTER-LEFT;"
            + "-fx-text-fill: " + TEXT + "; -fx-border-color: transparent; -fx-background-color: transparent;";
    private static final String HEADER = "-fx-background-color: transparent; -fx-size: 36;"
            + "-fx-border-color: transparent transparent #e5e5ea transparent;";
    private static final String HEADER_LABEL = "-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: " + GREY + ";"
            + "-fx-alignment: CENTER-LEFT;";

    private UiUtil() { }

    public static void applyTheme(Parent root, String extra) {
        root.setStyle(ROOT + extra);
    }

    // ---- dialogs ----

    private static Alert alert(Alert.AlertType type, String message) {
        Alert a = new Alert(type, message);
        a.setHeaderText(null);
        a.getDialogPane().setStyle(ROOT + "-fx-background-color: white;");
        return a;
    }

    public static void info(String message) {
        alert(Alert.AlertType.INFORMATION, message).showAndWait();
    }

    public static void warn(String message) {
        alert(Alert.AlertType.WARNING, message).showAndWait();
    }

    public static boolean confirm(String message) {
        return alert(Alert.AlertType.CONFIRMATION, message).showAndWait().filter(b -> b == ButtonType.OK).isPresent();
    }

    // ---- labels, buttons, cards ----

    public static Label label(String text, String kind) {
        Label l = new Label(text);
        switch (kind) {
            case "page-title":    l.setStyle("-fx-font-size: 28px; -fx-font-weight: bold; " + BODY); break;
            case "brand":         l.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; " + BODY); break;
            case "section-label": l.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; " + MUTED); break;
            case "field-label":   l.setStyle("-fx-font-size: 13px; " + MUTED); break;
            case "error":         l.setStyle("-fx-text-fill: #ff3b30;"); break;
            case "banner-warn":
                l.setStyle("-fx-background-color: #fff4e0; -fx-background-radius: 10; -fx-padding: 12 14 12 14;"
                        + "-fx-text-fill: #8a4b00; -fx-font-weight: bold;");
                l.setWrapText(true);
                l.setMaxWidth(Double.MAX_VALUE);
                break;
            default:              l.setStyle(MUTED);
        }
        return l;
    }

    public static Button button(String text, String kind) {
        String normal, hover, pressed, fg;
        if ("primary".equals(kind))     { normal = BLUE;      hover = "#2b8fff"; pressed = "#0062cc"; fg = "white"; }
        else if ("danger".equals(kind)) { normal = "#ffe9e7"; hover = "#ffd9d6"; pressed = "#ffc9c5"; fg = "#e0281c"; }
        else if ("ghost".equals(kind))  { normal = "transparent"; hover = "#eaf3ff"; pressed = "#d6e8ff"; fg = BLUE; }
        else                            { normal = "#e9e9ee"; hover = "#dedee4"; pressed = "#d1d1d8"; fg = TEXT; }

        String base = "-fx-background-insets: 0; -fx-background-radius: 9; -fx-border-color: transparent;"
                + "-fx-font-weight: bold; -fx-padding: 9 18 9 18; -fx-cursor: hand; -fx-text-fill: " + fg + ";";
        Button b = new Button(text);
        b.setStyle(base + "-fx-background-color: " + normal + ";");
        b.addEventHandler(MouseEvent.MOUSE_ENTERED, e -> b.setStyle(base + "-fx-background-color: " + hover + ";"));
        b.addEventHandler(MouseEvent.MOUSE_EXITED, e -> b.setStyle(base + "-fx-background-color: " + normal + ";"));
        b.addEventHandler(MouseEvent.MOUSE_PRESSED, e -> b.setStyle(base + "-fx-background-color: " + pressed + ";"));
        b.addEventHandler(MouseEvent.MOUSE_RELEASED, e -> b.setStyle(base + "-fx-background-color: " + hover + ";"));
        return b;
    }

    public static VBox card(Node... children) {
        VBox box = new VBox(12, children);
        box.setStyle(CARD);
        return box;
    }

    // ---- inputs ----

    public static <T extends TextField> T field(T f) {
        f.setStyle(FIELD);
        f.setMaxWidth(Double.MAX_VALUE);
        f.focusedProperty().addListener((o, was, focused) -> f.setStyle(focused ? FIELD_FOCUS : FIELD));
        return f;
    }

    public static <T> void comboCells(ComboBox<T> combo, Function<T, String> text) {
        combo.setStyle(COMBO);
        combo.setMaxWidth(Double.MAX_VALUE);
        combo.focusedProperty().addListener((o, was, focused) -> combo.setStyle(focused ? COMBO_FOCUS : COMBO));
        combo.setConverter(new StringConverter<T>() {
            @Override public String toString(T item) { return item == null ? "" : text.apply(item); }
            @Override public T fromString(String s) { return null; }
        });
        combo.setCellFactory(v -> new StyledListCell<T>(text, false));
        combo.setButtonCell(new ListCell<T>() {
            @Override
            protected void updateItem(T item, boolean empty) {
                super.updateItem(item, empty);
                boolean none = empty || item == null;
                setText(none ? combo.getPromptText() : text.apply(item));
                setStyle("-fx-background-color: transparent; -fx-padding: 6 8 6 8; -fx-text-fill: "
                        + (none ? "#aeaeb2" : TEXT) + ";");
            }
        });
        combo.skinProperty().addListener((o, was, skin) -> Platform.runLater(() -> {
            for (Node n : combo.lookupAll(".arrow-button")) {
                n.setStyle("-fx-background-color: transparent; -fx-padding: 0 8 0 4;");
            }
            for (Node n : combo.lookupAll(".arrow")) {
                n.setStyle("-fx-background-color: " + GREY + ";");
            }
        }));
    }

    // ---- lists ----

    public static <T> ListView<T> list() {
        ListView<T> l = new ListView<>();
        l.setStyle(LIST);
        return l;
    }

    public static <T> void listCells(ListView<T> list, Function<T, String> text) {
        list.setCellFactory(v -> new StyledListCell<T>(text, false));
    }

    static ListView<String> sidebarList() {
        ListView<String> l = new ListView<>();
        l.setStyle(SIDEBAR_LIST);
        l.setCellFactory(v -> new StyledListCell<String>(s -> s, true));
        return l;
    }

    private static final class StyledListCell<T> extends ListCell<T> {
        private final Function<T, String> text;
        private final boolean sidebar;

        StyledListCell(Function<T, String> text, boolean sidebar) {
            this.text = text;
            this.sidebar = sidebar;
            selectedProperty().addListener((o, was, now) -> restyle());
            hoverProperty().addListener((o, was, now) -> restyle());
        }

        @Override
        protected void updateItem(T item, boolean empty) {
            super.updateItem(item, empty);
            setText(empty || item == null ? null : text.apply(item));
            restyle();
        }

        private void restyle() {
            String bg = "transparent";
            String fg = TEXT;
            if (!isEmpty()) {
                if (isSelected()) {
                    bg = BLUE;
                    fg = "white";
                } else if (isHover()) {
                    bg = sidebar ? "#dedee4" : "#f2f2f7";
                }
            }
            setStyle("-fx-background-color: " + bg + "; -fx-background-radius: 8; -fx-text-fill: " + fg + ";"
                    + "-fx-padding: " + (sidebar ? "10 12 10 12" : "9 12 9 12") + ";");
        }
    }

    // ---- tables ----

    public static <T> TableView<T> table() {
        TableView<T> t = new TableView<>();
        t.setStyle(TABLE);
        t.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        t.setPlaceholder(label("Nothing here yet", "muted"));
        t.setRowFactory(v -> new StyledRow<T>());
        // header parts only exist once the table has been drawn, so style them then
        Runnable header = () -> {
            for (Node n : t.lookupAll(".column-header-background")) {
                n.setStyle("-fx-background-color: transparent;");
            }
            for (Node n : t.lookupAll(".column-header")) {
                n.setStyle(HEADER);
            }
            for (Node n : t.lookupAll(".filler")) {
                n.setStyle(HEADER);
            }
            for (Node n : t.lookupAll(".column-header-background .label")) {
                n.setStyle(HEADER_LABEL);
            }
        };
        t.skinProperty().addListener((o, was, skin) -> Platform.runLater(header));
        t.widthProperty().addListener((o, was, w) -> Platform.runLater(header));
        return t;
    }

    public static <T> TableColumn<T, String> column(String title, double width, Function<T, String> text) {
        TableColumn<T, String> c = new TableColumn<>(title);
        c.setPrefWidth(width);
        c.setSortable(false);
        c.setCellValueFactory(row -> new SimpleStringProperty(text.apply(row.getValue())));
        c.setCellFactory(col -> new TableCell<T, String>() {
            @Override
            protected void updateItem(String value, boolean empty) {
                super.updateItem(value, empty);
                setText(empty ? null : value);
                setStyle(TABLE_CELL);
            }
        });
        return c;
    }

    public static TableColumn<Appointment, String> statusColumn(double width) {
        TableColumn<Appointment, String> c = column("Status", width, UiUtil::statusText);
        c.setCellFactory(col -> new TableCell<Appointment, String>() {
            @Override
            protected void updateItem(String value, boolean empty) {
                super.updateItem(value, empty);
                setStyle(TABLE_CELL);
                Appointment a = getTableRow() == null ? null : getTableRow().getItem();
                if (empty || value == null || a == null) {
                    setGraphic(null);
                    setText(null);
                    return;
                }
                Label pill = new Label(value);
                pill.setStyle("-fx-background-radius: 20; -fx-padding: 3 11 3 11; -fx-font-size: 12px;"
                        + "-fx-font-weight: bold;" + pillColours(a));
                setGraphic(pill);
                setText(null);
            }
        });
        return c;
    }

    private static String pillColours(Appointment a) {
        switch (a.getStatus()) {
            case LATE:               return "-fx-background-color: #fff1d6; -fx-text-fill: #a85b00;";
            case NO_SHOW_UNFINISHED: return "-fx-background-color: #ffe4e2; -fx-text-fill: #c4271b;";
            case CANCELLED:          return "-fx-background-color: #ececf0; -fx-text-fill: " + GREY + ";";
            default:                 return "-fx-background-color: #e3f0ff; -fx-text-fill: #0a63c9;";
        }
    }

    private static final class StyledRow<T> extends TableRow<T> {
        StyledRow() {
            selectedProperty().addListener((o, was, now) -> restyle());
            hoverProperty().addListener((o, was, now) -> restyle());
        }

        @Override
        protected void updateItem(T item, boolean empty) {
            super.updateItem(item, empty);
            restyle();
        }

        private void restyle() {
            if (isEmpty()) {
                setStyle("-fx-background-color: white; -fx-border-color: transparent; -fx-cell-size: 46px;");
                return;
            }
            String bg = isSelected() ? "#e3f0ff" : isHover() ? "#f7f7fa" : "white";
            setStyle("-fx-background-color: " + bg + "; -fx-cell-size: 46px;"
                    + "-fx-border-color: transparent transparent #f0f0f5 transparent;");
        }
    }

    // ---- display text ----

    public static String doctorName(Doctor d) {
        return "Dr. " + d.getName() + " (" + d.getField() + ")";
    }

    public static String slotText(String slot) {
        try {
            return LocalDateTime.parse(slot, DatabaseStore.SLOT_FORMAT).format(WHEN);
        } catch (RuntimeException e) {
            return slot;
        }
    }

    static String statusText(Appointment a) {
        switch (a.getStatus()) {
            case LATE:               return "Late";
            case NO_SHOW_UNFINISHED: return "No-show";
            case CANCELLED:          return "Cancelled";
            default:                 return "Scheduled";
        }
    }

    public static String patientDetails(Appointment a) {
        return a.getPatient().getName()
                + "\n\nPhone\n" + a.getPatient().getPhone()
                + "\n\nIllness\n" + a.getPatient().getIllness()
                + "\n\nSymptoms\n" + (a.getPatient().getSymptoms().isEmpty() ? "None given" : a.getPatient().getSymptoms())
                + "\n\nAppointment\n" + a.getDate().format(WHEN);
    }
}
