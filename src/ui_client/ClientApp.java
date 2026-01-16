package ui_client;

import javafx.application.Application;
import javafx.beans.property.SimpleStringProperty;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import model.Appointment;
import model.AppointmentStatus;
import model.AvailabilityStatus;
import model.TimeSlot;
import persistence.CsvStorage;
import service.BookingService;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class ClientApp extends Application {

    private static final String SLOTS_FILE = "data/timeslots.csv";
    private static final String APPT_FILE  = "data/appointments.csv";

    private static final DateTimeFormatter DT_FMT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private BookingService bookingService;

    private final TableView<TimeSlot> slotsTable = new TableView<>();
    private final TableView<Appointment> myAppointmentsTable = new TableView<>();

    @Override
    public void start(Stage stage) {

        // Load data
        List<TimeSlot> loadedSlots = CsvStorage.loadTimeSlots(SLOTS_FILE);
        List<Appointment> loadedAppts = CsvStorage.loadAppointments(APPT_FILE);
        bookingService = new BookingService(loadedSlots, loadedAppts);

        // Ensure at least one slot exists so UI isn't empty
        if (bookingService.getTimeSlots().isEmpty()) {
            LocalDateTime t = LocalDateTime.now().plusDays(1)
                    .withHour(10).withMinute(0).withSecond(0).withNano(0);
            bookingService.addTimeSlot(new TimeSlot("Dr. Nour", t));
            saveAll();
        }

        // ---------- HEADER ----------
        Label title = new Label("Client Booking");
        title.getStyleClass().add("title");

        Label subtitle = new Label("Select a slot, enter your name and service, then book.");
        subtitle.getStyleClass().add("subtitle");

        // ---------- INPUT ----------
        TextField clientNameField = new TextField();
        clientNameField.setPromptText("Your name (e.g. Ali)");

        TextField serviceField = new TextField();
        serviceField.setPromptText("Service (e.g. Consultation)");

        Button bookBtn = new Button("Book Selected Slot");
        bookBtn.getStyleClass().add("btn-primary");

        Button cancelBtn = new Button("Cancel Selected Appointment");
        cancelBtn.getStyleClass().add("btn-danger");

        Label message = new Label();
        message.getStyleClass().add("label-white");

        // ---------- SLOTS TABLE ----------
        TableColumn<TimeSlot, String> staffCol = new TableColumn<>("Staff");
        staffCol.setCellValueFactory(d ->
                new SimpleStringProperty(d.getValue().getStaffName()));

        TableColumn<TimeSlot, String> timeCol = new TableColumn<>("Time");
        timeCol.setCellValueFactory(d ->
                new SimpleStringProperty(DT_FMT.format(d.getValue().getStartTime())));

        TableColumn<TimeSlot, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(d ->
                new SimpleStringProperty(d.getValue().getStatus().toString()));

        slotsTable.getColumns().addAll(staffCol, timeCol, statusCol);
        slotsTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        // ✅ Row colors for slots (AVAILABLE green, BOOKED red)
        slotsTable.setRowFactory(tv -> new TableRow<>() {
            @Override
            protected void updateItem(TimeSlot item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setStyle("");
                    return;
                }
                if (item.getStatus() == AvailabilityStatus.AVAILABLE) {
                    setStyle("-fx-background-color: rgba(34,197,94,0.18);");
                } else {
                    setStyle("-fx-background-color: rgba(239,68,68,0.18);");
                }
            }
        });

        // ---------- MY APPOINTMENTS TABLE ----------
        TableColumn<Appointment, String> apptTimeCol = new TableColumn<>("Time");
        apptTimeCol.setCellValueFactory(d ->
                new SimpleStringProperty(DT_FMT.format(d.getValue().getStartTime())));

        TableColumn<Appointment, String> apptStaffCol = new TableColumn<>("Staff");
        apptStaffCol.setCellValueFactory(d ->
                new SimpleStringProperty(d.getValue().getStaffName()));

        TableColumn<Appointment, String> apptServiceCol = new TableColumn<>("Service");
        apptServiceCol.setCellValueFactory(d ->
                new SimpleStringProperty(d.getValue().getServiceName()));

        TableColumn<Appointment, String> apptStatusCol = new TableColumn<>("Status");
        apptStatusCol.setCellValueFactory(d ->
                new SimpleStringProperty(d.getValue().getStatus().toString()));

        myAppointmentsTable.getColumns().addAll(
                apptTimeCol, apptStaffCol, apptServiceCol, apptStatusCol
        );
        myAppointmentsTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        // ✅ Row colors for appointments (BOOKED green, CANCELLED grey)
        myAppointmentsTable.setRowFactory(tv -> new TableRow<>() {
            @Override
            protected void updateItem(Appointment item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setStyle("");
                    return;
                }
                if (item.getStatus() == AppointmentStatus.BOOKED) {
                    setStyle("-fx-background-color: rgba(34,197,94,0.14);");
                } else {
                    setStyle("-fx-background-color: rgba(148,163,184,0.16);");
                }
            }
        });

        // ---------- ACTIONS ----------
        bookBtn.setOnAction(e -> {
            try {
                TimeSlot slot = slotsTable.getSelectionModel().getSelectedItem();
                if (slot == null) throw new IllegalStateException("Select a time slot.");

                String client = clientNameField.getText().trim();
                String service = serviceField.getText().trim();
                if (client.isEmpty()) throw new IllegalStateException("Enter your name.");
                if (service.isEmpty()) throw new IllegalStateException("Enter service.");

                // Optional: confirmation dialog (nice UX)
                Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
                confirm.setTitle("Confirm Booking");
                confirm.setHeaderText("Confirm Appointment");
                confirm.setContentText("Book with " + slot.getStaffName() + " at " +
                        DT_FMT.format(slot.getStartTime()) + "?");
                if (confirm.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) return;

                Appointment a = bookingService.book(client, slot.getStaffName(), service, slot.getStartTime());

                saveAll();
                refresh(client);

                message.setText("Booked ✅ " + DT_FMT.format(a.getStartTime()) + " with " + a.getStaffName());
            } catch (Exception ex) {
                message.setText("Error ❌ " + ex.getMessage());
            }
        });

        cancelBtn.setOnAction(e -> {
            try {
                Appointment selected = myAppointmentsTable.getSelectionModel().getSelectedItem();
                if (selected == null) throw new IllegalStateException("Select an appointment to cancel.");

                bookingService.cancel(selected);
                saveAll();
                refresh(clientNameField.getText().trim());

                message.setText("Cancelled ✅ " + DT_FMT.format(selected.getStartTime()));
            } catch (Exception ex) {
                message.setText("Error ❌ " + ex.getMessage());
            }
        });

        // ---------- LAYOUT ----------
        VBox bookingCard = new VBox(10,
                makeWhiteLabel("Booking Details"),
                clientNameField,
                serviceField,
                bookBtn,
                cancelBtn,
                message
        );
        bookingCard.getStyleClass().add("card");

        VBox slotsCard = new VBox(10,
                makeWhiteLabel("Available Slots"),
                slotsTable
        );
        slotsCard.getStyleClass().add("card");

        VBox myApptCard = new VBox(10,
                makeWhiteLabel("My Appointments"),
                myAppointmentsTable
        );
        myApptCard.getStyleClass().add("card");

        HBox tablesRow = new HBox(12, slotsCard, myApptCard);

        VBox root = new VBox(14, title, subtitle, bookingCard, tablesRow);
        root.setPadding(new Insets(16));

        Scene scene = new Scene(root, 1100, 740);
        scene.getStylesheets().add(getClass().getResource("/theme.css").toExternalForm());

        stage.setTitle("Appointment System — Client");
        stage.setScene(scene);
        stage.show();

        // Initial populate
        refresh(clientNameField.getText().trim());

        // Refresh when typing name
        clientNameField.textProperty().addListener((o, oldVal, newVal) -> refresh(newVal.trim()));
    }

    private void refresh(String clientName) {
        // ✅ Only show AVAILABLE slots
        slotsTable.getItems().clear();
        for (TimeSlot s : bookingService.getTimeSlots()) {
            if (s.isAvailable()) {
                slotsTable.getItems().add(s);
            }
        }

        myAppointmentsTable.getItems().clear();
        if (clientName == null || clientName.isEmpty()) return;

        for (Appointment a : bookingService.getAppointments()) {
            if (a.getClientName().equalsIgnoreCase(clientName)) {
                myAppointmentsTable.getItems().add(a);
            }
        }
    }

    private void saveAll() {
        CsvStorage.saveTimeSlots(bookingService.getTimeSlots(), SLOTS_FILE);
        CsvStorage.saveAppointments(bookingService.getAppointments(), APPT_FILE);
    }

    private Label makeWhiteLabel(String text) {
        Label l = new Label(text);
        l.getStyleClass().add("label-white");
        return l;
    }
}
