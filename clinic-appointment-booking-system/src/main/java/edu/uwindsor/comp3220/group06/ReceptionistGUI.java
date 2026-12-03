package edu.uwindsor.comp3220.group06;
 
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
 
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
 
public class ReceptionistGUI {
    private final ReceptionistService receptionistService;
 
    // patient form
    private final TextField nameField = new TextField();
    private final TextField dobField = new TextField();
    private final TextField healthCardField = new TextField();
    private final TextField phoneField = new TextField();
    private final TextField addressField = new TextField();
    private final TextField emailField = new TextField();
    private final TextArea recordsField = new TextArea();
 
    // doctor form
    private final TextField doctorNameField = new TextField();
    private final TextField specialtyField = new TextField();
 
    private final Label messageLabel = new Label();
 
    public ReceptionistGUI(ReceptionistService receptionistService) {
        this.receptionistService = receptionistService;
    }
 
    // builds the screen; call once and put the result in a Scene
    public VBox createView() {
        dobField.setPromptText("YYYY-MM-DD");
        recordsField.setPromptText("One health record entry per line (optional)");
        recordsField.setPrefRowCount(3);
 
        Button addPatientBtn = new Button("Add patient");
        Button addDoctorBtn = new Button("Add doctor");
        addPatientBtn.setOnAction(e -> onAddPatient());
        addDoctorBtn.setOnAction(e -> onAddDoctor());
 
        VBox root = new VBox(8,
                new Label("New patient"),
                new Label("Name (first and last):"), nameField,
                new Label("Date of birth:"), dobField,
                new Label("Health card ID:"), healthCardField,
                new Label("Phone number:"), phoneField,
                new Label("Address:"), addressField,
                new Label("Email:"), emailField,
                new Label("Health record:"), recordsField,
                addPatientBtn,
                new Separator(),
                new Label("New doctor"),
                new Label("Name:"), doctorNameField,
                new Label("Specialty:"), specialtyField,
                addDoctorBtn,
                messageLabel);
        root.setPadding(new Insets(20));
        return root;
    }
 
    public void onAddPatient() {
        LocalDate dob;
        try {
            dob = LocalDate.parse(dobField.getText().trim());
        } catch (DateTimeParseException ex) {
            messageLabel.setText("Date of birth must look like 2001-03-25.");
            return;
        }
 
        // one entry per non-empty line
        List<String> record = new ArrayList<>();
        for (String line : recordsField.getText().split("\n")) {
            if (!line.isBlank()) {
                record.add(line.trim());
            }
        }
 
        Patient patient = new Patient(
                nameField.getText().trim(),
                dob,
                healthCardField.getText().trim(),
                phoneField.getText().trim(),
                addressField.getText().trim(),
                emailField.getText().trim(),
                record);
 
        try {
            receptionistService.registerPatient(patient);
            messageLabel.setText("Saved patient " + patient.getName());
            clearPatientForm();
        } catch (IllegalArgumentException ex) {
            messageLabel.setText(ex.getMessage());   // blank field or duplicate ID
        }
    }
 
    public void onAddDoctor() {
        try {
            Doctor doctor = receptionistService.registerDoctor(
                    doctorNameField.getText().trim(), specialtyField.getText().trim());
            messageLabel.setText("Saved doctor " + doctor.getDoctorName());
            doctorNameField.clear();
            specialtyField.clear();
        } catch (IllegalArgumentException ex) {
            messageLabel.setText(ex.getMessage());   // blank name or specialty
        }
    }
 
    private void clearPatientForm() {
        nameField.clear();
        dobField.clear();
        healthCardField.clear();
        phoneField.clear();
        addressField.clear();
        emailField.clear();
        recordsField.clear();
    }
}
