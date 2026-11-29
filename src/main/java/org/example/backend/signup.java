package org.example.backend;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class signup {

    public static String signupPatient(String name, String email, String password, String phone,
                                       String illness, String symptoms) {
        if (blank(name) || blank(email) || blank(password) || blank(phone) || blank(illness)) {
            return "all fields required";
        }
        String e = email.trim().toLowerCase();
        if (e.endsWith("@doctor.ca") || e.endsWith("@clinic.ca")) {
            return "staff emails can't be used for patient accounts";
        }
        return insert("INSERT INTO patient (name, email, password, phone, illness, symptoms) VALUES (?, ?, ?, ?, ?, ?)",
                e, password, phone, name.trim(), illness.trim(), symptoms == null ? "" : symptoms.trim());
    }

    public static String signupDoctor(String name, String email, String password, String phone,
                                      String field, String emrgphone) {
        if (blank(name) || blank(email) || blank(password) || blank(phone) || blank(field) || blank(emrgphone)) {
            return "all fields required";
        }
        String e = email.trim().toLowerCase();
        if (!e.endsWith("@doctor.ca")) {
            return "doctor emails must end with @doctor.ca";
        }
        Long emergency = digits(emrgphone);
        if (emergency == null) {
            return "invalid emergency phone";
        }
        return insert("INSERT INTO doctor (name, email, password, phone, field, emrgphone) VALUES (?, ?, ?, ?, ?, ?)",
                e, password, phone, name.trim(), field.trim(), emergency);
    }

    public static String signupReceptionist(String name, String email, String password, String phone) {
        if (blank(name) || blank(email) || blank(password) || blank(phone)) {
            return "all fields required";
        }
        String e = email.trim().toLowerCase();
        if (!e.endsWith("@clinic.ca")) {
            return "receptionist emails must end with @clinic.ca";
        }
        return insert("INSERT INTO receptionist (name, email, password, phone) VALUES (?, ?, ?, ?)",
                e, password, phone, name.trim());
    }

    private static String insert(String sql, String email, String password, String phone, String name, Object... extras) {
        if (!email.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {
            return "invalid email";
        }
        Long phoneNumber = digits(phone);
        if (phoneNumber == null) {
            return "invalid phone";
        }
        try (Connection con = new DatabaseStore().connection(); PreparedStatement st = con.prepareStatement(sql)) {
            st.setString(1, name);
            st.setString(2, email);
            st.setString(3, password);
            st.setLong(4, phoneNumber);
            for (int i = 0; i < extras.length; i++) {
                st.setObject(5 + i, extras[i]);
            }
            st.executeUpdate();
            return "success";
        } catch (SQLException ex) {
            if (ex.getMessage() != null && ex.getMessage().contains("UNIQUE")) {
                return "email already registered";
            }
            System.err.println("signup failed: " + ex.getMessage());
            return "signup failed";
        }
    }

    private static Long digits(String text) {
        String d = text.replaceAll("[^0-9]", "");
        if (d.length() < 7 || d.length() > 15) {
            return null;
        }
        return Long.parseLong(d);
    }

    private static boolean blank(String s) {
        return s == null || s.trim().isEmpty();
    }
}
