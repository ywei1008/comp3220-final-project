package edu.uwindsor.comp3220.group06;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class Database {
    // single SQLite file, relative path (created in the folder the app is started from)
    private static final String URL = "jdbc:sqlite:clinic.db";

    public static Connection connect() throws SQLException {
        return DriverManager.getConnection(URL);
    }

    // Call once at startup, before anything else
    public static void init() {
        try (Connection c = connect(); Statement s = c.createStatement()) {
            s.execute("CREATE TABLE IF NOT EXISTS patients ("
                    + "health_card_id TEXT PRIMARY KEY NOT NULL, "
                    + "name TEXT NOT NULL, "
                    + "dob TEXT NOT NULL, "
                    + "phone TEXT, "
                    + "address TEXT, "
                    + "email TEXT, "
                    + "health_record TEXT NOT NULL DEFAULT '')");
            s.execute("CREATE TABLE IF NOT EXISTS doctors ("
                    + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + "name TEXT NOT NULL, "
                    + "specialty TEXT NOT NULL)");
            s.execute("CREATE TABLE IF NOT EXISTS appointments ("
                    + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + "health_card_id TEXT NOT NULL, "
                    + "doctor_id INTEGER NOT NULL, "
                    + "slot_date TEXT NOT NULL, "
                    + "slot_start TEXT NOT NULL, "
                    + "cancelled INTEGER NOT NULL DEFAULT 0)");
            // the database itself refuses a second active booking of the same doctor, date and time
            s.execute("CREATE UNIQUE INDEX IF NOT EXISTS one_active_booking "
                    + "ON appointments(doctor_id, slot_date, slot_start) WHERE cancelled = 0");
        } catch (SQLException e) {
            throw new RuntimeException("Could not set up the database", e);
        }
    }
}
