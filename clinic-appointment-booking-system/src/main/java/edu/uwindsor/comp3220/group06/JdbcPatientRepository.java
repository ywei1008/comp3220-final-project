package edu.uwindsor.comp3220.group06;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class JdbcPatientRepository implements PatientRepository {

    @Override
    public void insert(Patient p) {
        String sql = "INSERT INTO patients "
                   + "(health_card_id, name, dob, phone, address, email, health_record) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection c = Database.connect();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, p.getHealthCardID());
            ps.setString(2, p.getName());
            ps.setString(3, p.getDOB().toString());
            ps.setString(4, p.getPhoneNumber());
            ps.setString(5, p.getAddress());
            ps.setString(6, p.getEmail());
            // health record entries are stored in one text column, separated by newlines
            ps.setString(7, String.join("\n", p.getHealthRecord()));
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Could not save the patient", e);
        }
    }

    @Override
    public List<Patient> findAll() {
        List<Patient> out = new ArrayList<>();
        try (Connection c = Database.connect();
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery("SELECT * FROM patients ORDER BY name")) {
            while (rs.next()) {
                out.add(map(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Could not load patients", e);
        }
        return out;
    }

    @Override
    public Patient findById(String healthCardID) {
        try (Connection c = Database.connect();
             PreparedStatement ps = c.prepareStatement(
                     "SELECT * FROM patients WHERE health_card_id = ?")) {
            ps.setString(1, healthCardID);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;    // null if not found
            }
        } catch (SQLException e) {
            throw new RuntimeException("Could not load the patient", e);
        }
    }

    // builds a Patient from the current row
    private Patient map(ResultSet rs) throws SQLException {
        String raw = rs.getString("health_record");
        List<String> record = new ArrayList<>();
        if (raw != null && !raw.isEmpty()) {
            for (String entry : raw.split("\n")) {
                record.add(entry);
            }
        }
        return new Patient(
                rs.getString("name"),
                LocalDate.parse(rs.getString("dob")),
                rs.getString("health_card_id"),
                rs.getString("phone"),
                rs.getString("address"),
                rs.getString("email"),
                record);
    }
}
