package edu.uwindsor.comp3220.group06;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;

public class PatientGUI {
    private final BookingService bookingService;
    private final DirectoryService directoryService;

    private final TextField healthIdField = new TextField();
    private final ComboBox<Doctor> doctorBox = new ComboBox<>();
    private final DatePicker datePicker = new DatePicker(LocalDate.now());
    private final ListView<TimeSlot> slotList = new ListView<>();
    private final ListView<Appointment> appointmentList = new ListView<>();
    private final Label messageLabel = new Label();

    public PatientGUI(BookingService bookingService, DirectoryService directoryService) {
        this.bookingService = bookingService;
        this.directoryService = directoryService;
    }

    // builds the screen; call once and put the result in a Scene
    public VBox createView() {
        healthIdField.setPromptText("Health record ID");

        doctorBox.setPromptText("Choose a doctor");
        doctorBox.setConverter(new StringConverter<>() {
            @Override public String toString(Doctor d) {
                return d == null ? "" : d.getDoctorName() + " (" + d.getSpecialty() + ")";
            }
            @Override public Doctor fromString(String s) { return null; }
        });
        doctorBox.getItems().addAll(directoryService.doctors());

        slotList.setCellFactory(lv -> new ListCell<>() {
            @Override protected void updateItem(TimeSlot s, boolean empty) {
                super.updateItem(s, empty);
                setText(empty || s == null ? null : s.getStartTime().toString());
            }
        });
        appointmentList.setCellFactory(lv -> new ListCell<>() {
            @Override protected void updateItem(Appointment a, boolean empty) {
                super.updateItem(a, empty);
                setText(empty || a == null ? null : a.getTimeSlot().getDate() + " "
                        + a.getTimeSlot().getStartTime() + " (doctor " + a.getDoctorId() + ")");
            }
        });

        Button showSlotsBtn = new Button("Show open slots");
        Button bookBtn = new Button("Book selected slot");
        Button viewBtn = new Button("My appointments");
        Button cancelBtn = new Button("Cancel selected");

        showSlotsBtn.setOnAction(e -> onShowSlots());
        bookBtn.setOnAction(e -> onBook());
        viewBtn.setOnAction(e -> onViewAppointments());
        cancelBtn.setOnAction(e -> onCancel());

        VBox root = new VBox(10,
                new Label("Health record ID:"), healthIdField,
                new Label("Doctor and date:"), new HBox(10, doctorBox, datePicker),
                showSlotsBtn, slotList, bookBtn,
                viewBtn, appointmentList, cancelBtn,
                messageLabel);
        root.setPadding(new Insets(20));
        return root;
    }

    public void onShowSlots() {
        Doctor doctor = doctorBox.getValue();
        LocalDate date = datePicker.getValue();
        if (doctor == null || date == null) {
            messageLabel.setText("Choose a doctor and a date first.");
            return;
        }
        try {
            slotList.getItems().setAll(bookingService.getOpenSlots(doctor.getDoctorId(), date));
            messageLabel.setText("");
        } catch (RuntimeException ex) {
            messageLabel.setText(ex.getMessage());
        }
    }

    public void onBook() {
        String healthCardID = healthIdField.getText().trim();
        Doctor doctor = doctorBox.getValue();
        TimeSlot slot = slotList.getSelectionModel().getSelectedItem();
        if (healthCardID.isEmpty() || doctor == null || slot == null) {
            messageLabel.setText("Enter your ID, choose a doctor and pick a slot.");
            return;
        }
        try {
            bookingService.bookAppointment(healthCardID, doctor.getDoctorId(), slot);
            messageLabel.setText("Booked " + slot.getDate() + " at " + slot.getStartTime());
            onShowSlots();          // refresh so the slot disappears
        } catch (RuntimeException ex) {
            messageLabel.setText(ex.getMessage());   // e.g. weekend or slot taken
        }
    }

    public void onViewAppointments() {
        String healthCardID = healthIdField.getText().trim();
        if (healthCardID.isEmpty()) {
            messageLabel.setText("Enter your health record ID first.");
            return;
        }
        try {
            List<Appointment> active = new ArrayList<>();
            for (Appointment a : bookingService.getPatientAppointments(healthCardID)) {
                if (!a.getCancelled()) {
                    active.add(a);
                }
            }
            appointmentList.getItems().setAll(active);
            messageLabel.setText("");
        } catch (RuntimeException ex) {
            messageLabel.setText(ex.getMessage());
        }
    }

    public void onCancel() {
        Appointment selected = appointmentList.getSelectionModel().getSelectedItem();
        if (selected == null) {
            messageLabel.setText("Select an appointment to cancel.");
            return;
        }
        try {
            bookingService.cancelAppointment(selected.getID());
            messageLabel.setText("Appointment cancelled.");
            onViewAppointments();
        } catch (RuntimeException ex) {
            messageLabel.setText(ex.getMessage());
        }
    }
}