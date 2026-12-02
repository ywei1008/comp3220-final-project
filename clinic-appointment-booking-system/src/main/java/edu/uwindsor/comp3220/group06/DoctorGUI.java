package edu.uwindsor.comp3220.group06;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;

import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;

public class DoctorGUI {
    private final DoctorService doctorService;
    private final DirectoryService directoryService;

    private final ComboBox<Doctor> doctorBox = new ComboBox<>();
    private final DatePicker datePicker = new DatePicker(LocalDate.now());
    private final ListView<Appointment> scheduleList = new ListView<>();
    private final TextArea recordArea = new TextArea();
    private final Label messageLabel = new Label();

    public DoctorGUI(DoctorService doctorService, DirectoryService directoryService) {
        this.doctorService = doctorService;
        this.directoryService = directoryService;
    }

    // builds the screen; call once and put the result in a Scene
    public VBox createView() {
        doctorBox.setPromptText("Doctor's Name");
        doctorBox.setConverter(new StringConverter<>() {
            @Override public String toString(Doctor d) {
                return d == null ? "" : d.getDoctorName() + " (" + d.getSpecialty() + ")";
            }
            @Override public Doctor fromString(String s) { return null; }
        });
        doctorBox.getItems().addAll(directoryService.doctors());

        scheduleList.setCellFactory(lv -> new ListCell<>() {
            @Override protected void updateItem(Appointment a, boolean empty) {
                super.updateItem(a, empty);
                setText(empty || a == null ? null : a.getTimeSlot().getDate() + " "
                        + a.getTimeSlot().getStartTime() + " - patient " + a.getHealthCardID());
            }
        });

        recordArea.setEditable(false);
        recordArea.setPrefRowCount(6);

        Button dayBtn = new Button("Show day");
        Button weekBtn = new Button("Show week");
        Button recordBtn = new Button("View record of selected patient");

        dayBtn.setOnAction(e -> onShowDay());
        weekBtn.setOnAction(e -> onShowWeek());
        recordBtn.setOnAction(e -> onViewRecord());

        VBox root = new VBox(10,
                new Label("Doctor and date:"), new HBox(10, doctorBox, datePicker),
                new HBox(10, dayBtn, weekBtn),
                scheduleList, recordBtn, recordArea, messageLabel);
        root.setPadding(new Insets(20));
        return root;
    }

    public void onShowDay() {
        Doctor doctor = doctorBox.getValue();
        LocalDate date = datePicker.getValue();
        if (doctor == null || date == null) {
            messageLabel.setText("Choose a doctor and a date first.");
            return;
        }
        scheduleList.getItems().setAll(doctorService.dailySchedule(doctor.getDoctorId(), date));
        messageLabel.setText("");
    }

    public void onShowWeek() {
        Doctor doctor = doctorBox.getValue();
        LocalDate date = datePicker.getValue();
        if (doctor == null || date == null) {
            messageLabel.setText("Choose a doctor and a date first.");
            return;
        }
        // Monday of the chosen date's week
        LocalDate monday = date.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        scheduleList.getItems().setAll(doctorService.weeklySchedule(doctor.getDoctorId(), monday));
        messageLabel.setText("");
    }

    public void onViewRecord() {
        Doctor doctor = doctorBox.getValue();
        Appointment selected = scheduleList.getSelectionModel().getSelectedItem();
        if (doctor == null || selected == null) {
            messageLabel.setText("Choose a doctor and select an appointment first.");
            return;
        }
        try {
            Patient patient = doctorService.patientRecord(doctor.getDoctorId(), selected.getHealthCardID());
            StringBuilder text = new StringBuilder();
            text.append("Name: ").append(patient.getName()).append("\n");
            text.append("ID: ").append(patient.getHealthCardID()).append("\n\n");
            for (String entry : patient.getHealthRecord()) {
                text.append("- ").append(entry).append("\n");
            }
            recordArea.setText(text.toString());
            messageLabel.setText("");
        } catch (IllegalArgumentException ex) {
            messageLabel.setText(ex.getMessage());   // e.g. no appointment with this doctor
        }
    }
}