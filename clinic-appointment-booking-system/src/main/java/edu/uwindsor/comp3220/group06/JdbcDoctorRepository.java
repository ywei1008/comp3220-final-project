package edu.uwindsor.comp3220.group06;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class JdbcDoctorRepository implements DoctorRepository {

    @Override
    public Doctor insert(String name, String specialty) {
        try (Connection c = Database.connect();
             PreparedStatement ps = c.prepareStatement(
                     "INSERT INTO doctors(name, specialty) VALUES (?, ?)",
                     Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, name);
            ps.setString(2, specialty);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                keys.next();
                return new Doctor(keys.getInt(1), name, specialty);   // database chose the ID
            }
        } catch (SQLException e) {
            throw new RuntimeException("Could not save the doctor", e);
        }
    }

    @Override
    public List<Doctor> findAll() {
        List<Doctor> out = new ArrayList<>();
        try (Connection c = Database.connect();
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery("SELECT * FROM doctors ORDER BY name")) {
            while (rs.next()) {
                out.add(new Doctor(rs.getInt("id"), rs.getString("name"),
                                   rs.getString("specialty")));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Could not load doctors", e);
        }
        return out;
    }
}
