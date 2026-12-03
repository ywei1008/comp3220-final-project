package edu.uwindsor.comp3220.group06;

import java.util.List;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

public class ClinicBookingSystem extends Application {

    @Override
    public void start(Stage stage) {

        Database.createTablesIfMissing();

        // storage: swap these for the JDBC versions when they're ready
        PatientRepository patientRepo = new JdbcPatientRepository();
        DoctorRepository doctorRepo = new JdbcDoctorRepository();
        AppointmentRepository appointmentRepo = new JdbcAppointmentRepository();

        // services
        BookingService bookingService = new BookingService(appointmentRepo, 
                                        List.of(new WeekdayRule(), new FutureSlotRule()));
        DoctorService doctorService = new DoctorService(appointmentRepo, patientRepo);
        ReceptionistService receptionistService = new ReceptionistService(patientRepo, doctorRepo);
        DirectoryService directoryService = new DirectoryService(patientRepo, doctorRepo);

        // opening screen
        Label title = new Label("Welcome to Your Clinic Booking Management System");
        title.setFont(Font.font("Times New Roman", FontWeight.BOLD, 16));
        
        // buttons
        Button patientBtn = new Button("Patient");
        Button doctorBtn = new Button("Doctor");
        Button receptionistBtn = new Button("Receptionist");
        
        // action listeners
        patientBtn.setOnAction(e -> openWindow("Patient",
                        new PatientGUI(bookingService, directoryService).createView(), 450, 650));
        doctorBtn.setOnAction(e -> openWindow("Doctor",
                        new DoctorGUI(doctorService, directoryService).createView(), 500, 650));
        receptionistBtn.setOnAction(e -> openWindow("Receptionist",
                        new ReceptionistGUI(receptionistService).createView(), 450, 800));

        VBox menu = new VBox(10, title, patientBtn, doctorBtn, receptionistBtn);
        menu.setAlignment(Pos.CENTER);
        menu.setPadding(new Insets(20));

        stage.setScene(new Scene(menu, 450, 250));
        stage.setTitle("Clinic Booking System");
        stage.show();
    }

    // open patient/doctor/admin screen on own window
    private void openWindow(String title, Parent content, double width, double height) {
        Stage window = new Stage();
        window.setTitle("Clinic Booking System - " + title);
        window.setScene(new Scene(content, width, height));
        window.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}