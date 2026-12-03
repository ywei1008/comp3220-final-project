package edu.uwindsor.comp3220.group06;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class JdbcAppointmentRepository implements AppointmentRepository {

    @Override
    public Appointment insert(String healthCardID, int doctorId, TimeSlot slot) {
        try (Connection c = Database.connect();
             PreparedStatement ps = c.prepareStatement(
                     "INSERT INTO appointments (health_card_id, doctor_id, slot_date, slot_start) "
                     + "VALUES (?, ?, ?, ?)",
                     Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, healthCardID);
            ps.setInt(2, doctorId);
            ps.setString(3, slot.getDate().toString());
            ps.setString(4, slot.getStartTime().toString());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                keys.next();
                return new Appointment(keys.getInt(1), healthCardID, doctorId, slot);
            }
        } catch (SQLException e) {
            // the unique index rejects a second booking of the same doctor, date and time
            if (e.getMessage() != null && e.getMessage().contains("UNIQUE")) {
                throw new IllegalArgumentException("That slot was just taken. Pick another.");
            }
            throw new RuntimeException("Could not save the appointment", e);
        }
    }

    @Override
    public void cancel(int appointmentId) {
        try (Connection c = Database.connect();
             PreparedStatement ps = c.prepareStatement(
                     "UPDATE appointments SET cancelled = 1 WHERE id = ?")) {
            ps.setInt(1, appointmentId);
            if (ps.executeUpdate() == 0) {
                throw new IllegalArgumentException("That appointment no longer exists.");
            }
        } catch (SQLException e) {
            throw new RuntimeException("Could not cancel the appointment", e);
        }
    }

    @Override
    public List<Appointment> findByDoctorAndDate(int doctorId, LocalDate date) {
        String sql = "SELECT * FROM appointments WHERE doctor_id = ? AND slot_date = ? "
                   + "ORDER BY slot_start";
        List<Appointment> out = new ArrayList<>();
        try (Connection c = Database.connect();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, doctorId);
            ps.setString(2, date.toString());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    out.add(map(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Could not load appointments", e);
        }
        return out;
    }

    @Override
    public List<Appointment> findByPatient(String healthCardID) {
        String sql = "SELECT * FROM appointments WHERE health_card_id = ? "
                   + "ORDER BY slot_date, slot_start";
        List<Appointment> out = new ArrayList<>();
        try (Connection c = Database.connect();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, healthCardID);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    out.add(map(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Could not load appointments", e);
        }
        return out;
    }

    // builds an Appointment from the current row
    private Appointment map(ResultSet rs) throws SQLException {
        TimeSlot slot = new TimeSlot(LocalDate.parse(rs.getString("slot_date")),
                                     LocalTime.parse(rs.getString("slot_start")));
        return new Appointment(rs.getInt("id"), rs.getString("health_card_id"),
                               rs.getInt("doctor_id"), slot, rs.getInt("cancelled") == 1);
    }
}
