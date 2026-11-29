package org.example.backend;

import org.example.Objects.Doctor;
import org.example.Objects.Patient;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
public class fetchData {

    interface RowMapper<T> {
        T map(ResultSet rs) throws SQLException;
    }

    static final String SELECT_PATIENT =
            "SELECT id, name, email, password, phone, illness, symptoms FROM patient";
    static final String SELECT_DOCTOR =
            "SELECT id, name, email, password, phone, field, emrgphone FROM doctor";
    static final String SELECT_RECEPTIONIST =
            "SELECT id, name, email, password, phone FROM receptionist";

    private static final String SQL_OPEN_SLOTS =
            "SELECT slot FROM availability WHERE d_id = ? AND slot > ? "
                    + "AND NOT EXISTS (SELECT 1 FROM appointment a WHERE a.d_id = availability.d_id "
                    + "AND a.date = availability.slot AND a.status IN ('SCHEDULED', 'LATE')) "
                    + "ORDER BY slot";

    static final RowMapper<Patient> PATIENT = rs -> new Patient(
            rs.getInt("id"), rs.getString("illness"), rs.getString("symptoms"), rs.getString("name"), rs.getString("email"), rs.getString("password"), rs.getInt("phone"));

    static final RowMapper<Doctor> DOCTOR = rs -> new Doctor(
            rs.getString("name"), rs.getString("email"), rs.getString("password"), rs.getString("field"), rs.getInt("phone"), rs.getInt("emrgphone"), rs.getInt("id"));

    public static List<Patient> getPatients() {
        return query(SELECT_PATIENT + " ORDER BY name", PATIENT);
    }

    public static List<Doctor> getDoctors(String field) {
        if (field == null || field.isBlank()) {
            return query(SELECT_DOCTOR + " ORDER BY name", DOCTOR);
        }
        return query(SELECT_DOCTOR + " WHERE field = ? ORDER BY name", DOCTOR, field);
    }

    public static List<String> getSpecialties() {
        return query("SELECT DISTINCT field FROM doctor ORDER BY field", rs -> rs.getString("field"));
    }

    public static List<String> getOpenSlots(int docId) {
        String now = LocalDateTime.now().format(DatabaseStore.SLOT_FORMAT);
        return query(SQL_OPEN_SLOTS, rs -> rs.getString("slot"), docId, now);
    }

    public static List<String> getSlots(int docId) {
        return query("SELECT slot FROM availability WHERE d_id = ? ORDER BY slot", rs -> rs.getString("slot"), docId);
    }

    static <T> List<T> query(String sql, RowMapper<T> mapper, Object... params) {
        List<T> rows = new ArrayList<>();
        try (Connection con = new DatabaseStore().connection(); PreparedStatement st = con.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                st.setObject(i + 1, params[i]);
            }
            try (ResultSet rs = st.executeQuery()) {
                while (rs.next()) {
                    rows.add(mapper.map(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("query failed: " + e.getMessage());
        }
        return rows;
    }
}
