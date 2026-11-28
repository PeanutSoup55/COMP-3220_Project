package org.example.backend;

import org.example.Objects.Receptionist;
import org.example.Objects.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class login {
    public static User login(String email, String password) {
        if (email == null || password == null || email.isBlank() || password.isEmpty()) {
            return null;
        }
        String trimmed = email.trim().toLowerCase();

        // the email ending says which kind of account to look in
        List<? extends User> found;
        if (trimmed.endsWith("@doctor.ca")) {
            found = fetchData.query(fetchData.SELECT_DOCTOR + " WHERE email = ? AND password = ?",
                    fetchData.DOCTOR, trimmed, password);
        } else if (trimmed.endsWith("@clinic.ca")) {
            found = fetchData.query(fetchData.SELECT_RECEPTIONIST + " WHERE email = ? AND password = ?",
                    rs -> new Receptionist(rs.getInt("id"), rs.getString("name"), rs.getString("email"),
                            rs.getString("password"), rs.getInt("phone")),
                    trimmed, password);
        } else {
            found = fetchData.query(fetchData.SELECT_PATIENT + " WHERE email = ? AND password = ?",
                    fetchData.PATIENT, trimmed, password);
        }
        return found.isEmpty() ? null : found.get(0);
    }
}
