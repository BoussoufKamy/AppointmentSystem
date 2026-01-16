package ui_admin;

import javafx.application.Application;
import javafx.beans.property.SimpleStringProperty;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import model.Appointment;
import model.AppointmentStatus;
import model.TimeSlot;
import model.AvailabilityStatus;
import persistence.CsvStorage;
import service.BookingService;

import java.io.File;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class AdminApp extends Application {

    private static final String SLOTS_FILE = "data/timeslots.csv";
    private static final String APPT_FILE  = "data/appointments.csv";

    private static final DateTimeFormatter DT_FMT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private BookingService bookingService;

    private final TableView<TimeSlot> slotsTable = new TableView<>();
    private final TableView<Appointment> appointmentsTable = new TableView<>();

    @Override
    public void start(Stage stage) {

        // Load data
        List<TimeSlot> loadedSlots = CsvStorage.loadTimeSlots(SLOTS_FILE);
        List<Appointment> loadedAppts = CsvStorage.loadAppointments(APPT_FILE);
        bookingService = new BookingService(loadedSlots, loadedAppts);

        // ---------- HEADER ----------
        Label title = new Label("Admin Panel");
        title.getStyleClass().add("title");

        Label subtitle = new Label("Create time slots, view all appointments, cancel bookings, export CSV.");
        subtitle.getStyleClass().add("subtitle");

        // ---------- CREATE SLOT FORM ----------
        TextField staffField = new TextField();
        staffField.setPromptText("Staff name (e.g. Dr. Nour)");

        DatePicker datePicker = new DatePicker(LocalDate.now().plusDays(1));

        TextField timeField = new TextField();
        timeField.setPromptText("Time (HH:MM) e.g. 10:00");

        Button addSlotBtn = new Button("Add Time Slot");
        addSlotBtn.getStyleClass().add("btn-primary");

        Label message = new Label();
        message.getStyleClass().add("label-white");

        addSlotBtn.setOnAction(e -> {
            try {
                String staff = staffField.getText().trim();
                if (staff.isEmpty()) throw new IllegalStateException("Enter staff name.");

                LocalDate date = datePicker.getValue();
                if (date == null) throw new IllegalStateException("Select a date.");

                String timeText = timeField.getText().trim();
                if (timeText.isEmpty()) throw new IllegalStateException("Enter time (HH:MM).");

                LocalTime time = parseTime(timeText);
                LocalDateTime startTime = LocalDateTime.of(date, time);

                // Duplicate prevention is enforced in BookingService.addTimeSlot()
                bookingService.addTimeSlot(new TimeSlot(staff, startTime));
                saveAll();
                refresh();

                message.setText("Added ✅ " + staff + " @ " + DT_FMT.format(startTime));
            } catch (Exception ex) {
                message.setText("Error ❌ " + ex.getMessage());
            }
        });

        VBox createSlotCard = new VBox(10,
                makeWhiteLabel("Create Availability (Time Slot)"),
                staffField,
                datePicker,
                timeField,
                addSlotBtn,
                message
        );
        createSlotCard.getStyleClass().add("card");

        // ---------- SLOTS TABLE ----------
        TableColumn<TimeSlot, String> slotStaffCol = new TableColumn<>("Staff");
        slotStaffCol.setCellValueFactory(d ->
                new SimpleStringProperty(d.getValue().getStaffName()));

        TableColumn<TimeSlot, String> slotTimeCol = new TableColumn<>("Time");
        slotTimeCol.setCellValueFactory(d ->
                new SimpleStringProperty(DT_FMT.format(d.getValue().getStartTime())));

        TableColumn<TimeSlot, String> slotStatusCol = new TableColumn<>("Status");
        slotStatusCol.setCellValueFactory(d ->
                new SimpleStringProperty(d.getValue().getStatus().toString()));

        slotsTable.getColumns().addAll(slotStaffCol, slotTimeCol, slotStatusCol);
        slotsTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        // ✅ Row colors for slots
        slotsTable.setRowFactory(tv -> new TableRow<>() {
            @Override
            protected void updateItem(TimeSlot item, boolean empty) {
                super.updateItem(item, empty);

                if (empty || item == null) {
                    setStyle("");
                    return;
                }

                if (item.getStatus() == AvailabilityStatus.AVAILABLE) {
                    setStyle("-fx-background-color: rgba(34,197,94,0.18);"); // green tint
                } else {
                    setStyle("-fx-background-color: rgba(239,68,68,0.18);"); // red tint
                }
            }
        });

        // ---------- APPOINTMENTS TABLE ----------
        TableColumn<Appointment, String> clientCol = new TableColumn<>("Client");
        clientCol.setCellValueFactory(d ->
                new SimpleStringProperty(d.getValue().getClientName()));

        TableColumn<Appointment, String> apptTimeCol = new TableColumn<>("Time");
        apptTimeCol.setCellValueFactory(d ->
                new SimpleStringProperty(DT_FMT.format(d.getValue().getStartTime())));

        TableColumn<Appointment, String> staffCol = new TableColumn<>("Staff");
        staffCol.setCellValueFactory(d ->
                new SimpleStringProperty(d.getValue().getStaffName()));

        TableColumn<Appointment, String> serviceCol = new TableColumn<>("Service");
        serviceCol.setCellValueFactory(d ->
                new SimpleStringProperty(d.getValue().getServiceName()));

        TableColumn<Appointment, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(d ->
                new SimpleStringProperty(d.getValue().getStatus().toString()));

        appointmentsTable.getColumns().addAll(
                clientCol, apptTimeCol, staffCol, serviceCol, statusCol
        );
        appointmentsTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        // ✅ Row colors for appointments
        appointmentsTable.setRowFactory(tv -> new TableRow<>() {
            @Override
            protected void updateItem(Appointment item, boolean empty) {
                super.updateItem(item, empty);

                if (empty || item == null) {
                    setStyle("");
                    return;
                }

                if (item.getStatus() == AppointmentStatus.BOOKED) {
                    setStyle("-fx-background-color: rgba(34,197,94,0.14);"); // green tint
                } else {
                    setStyle("-fx-background-color: rgba(148,163,184,0.16);"); // grey tint (cancelled)
                }
            }
        });

        // ---------- ACTION BUTTONS ----------
        Button cancelApptBtn = new Button("Cancel Selected Appointment");
        cancelApptBtn.getStyleClass().add("btn-danger");

        cancelApptBtn.setOnAction(e -> {
            try {
                Appointment selected = appointmentsTable.getSelectionModel().getSelectedItem();
                if (selected == null) throw new IllegalStateException("Select an appointment to cancel.");

                bookingService.cancel(selected);
                saveAll();
                refresh();

                message.setText("Cancelled  " + selected.getClientName() +
                        " @ " + DT_FMT.format(selected.getStartTime()));
            } catch (Exception ex) {
                message.setText("Error  " + ex.getMessage());
            }
        });

        // ✅ Export button
        Button exportBtn = new Button("Export Appointments CSV");
        exportBtn.getStyleClass().add("btn-primary");

        exportBtn.setOnAction(e -> {
            try {
                FileChooser fc = new FileChooser();
                fc.setTitle("Export Appointments CSV");
                fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV file", "*.csv"));
                fc.setInitialFileName("appointments_export.csv");

                File chosen = fc.showSaveDialog(stage);
                if (chosen == null) return;

                CsvStorage.saveAppointments(bookingService.getAppointments(), chosen.getAbsolutePath());
                message.setText("Exported ✅ " + chosen.getAbsolutePath());
            } catch (Exception ex) {
                message.setText("Error ❌ " + ex.getMessage());
            }
        });

        VBox slotsCard = new VBox(10,
                makeWhiteLabel("All Time Slots"),
                slotsTable
        );
        slotsCard.getStyleClass().add("card");

        VBox appointmentsCard = new VBox(10,
                makeWhiteLabel("All Appointments"),
                appointmentsTable,
                new HBox(10, cancelApptBtn, exportBtn)
        );
        appointmentsCard.getStyleClass().add("card");

        HBox tablesRow = new HBox(12, slotsCard, appointmentsCard);

        VBox root = new VBox(14, title, subtitle, createSlotCard, tablesRow);
        root.setPadding(new Insets(16));

        Scene scene = new Scene(root, 1120, 760);
        scene.getStylesheets().add(getClass().getResource("/theme.css").toExternalForm());

        stage.setTitle("Appointment System — Admin");
        stage.setScene(scene);
        stage.show();

        refresh();
    }

    private void refresh() {
        slotsTable.getItems().setAll(bookingService.getTimeSlots());
        appointmentsTable.getItems().setAll(bookingService.getAppointments());
    }

    private void saveAll() {
        CsvStorage.saveTimeSlots(bookingService.getTimeSlots(), SLOTS_FILE);
        CsvStorage.saveAppointments(bookingService.getAppointments(), APPT_FILE);
    }

    private LocalTime parseTime(String hhmm) {
        String[] parts = hhmm.split(":");
        if (parts.length != 2) throw new IllegalArgumentException("Time must be HH:MM (e.g. 10:00)");
        int h = Integer.parseInt(parts[0]);
        int m = Integer.parseInt(parts[1]);
        if (h < 0 || h > 23) throw new IllegalArgumentException("Hour must be 0-23");
        if (m < 0 || m > 59) throw new IllegalArgumentException("Minute must be 0-59");
        return LocalTime.of(h, m);
    }

    private Label makeWhiteLabel(String text) {
        Label l = new Label(text);
        l.getStyleClass().add("label-white");
        return l;
    }
}
