package org.example.Objects;

import org.example.backend.DatabaseStore;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;

public class Receptionist extends User {

    private static final String SQL_ADD_SLOT = "INSERT OR IGNORE INTO availability (d_id, slot) VALUES (?, ?)";
    private static final String SQL_REMOVE_SLOT = "DELETE FROM availability WHERE d_id = ? AND slot = ? " + "AND NOT EXISTS (SELECT 1 FROM appointment WHERE d_id = ? AND date = ? AND status IN ('SCHEDULED', 'LATE'))";
    private final int recID;

    public Receptionist(int recID, String name, String email, String password, int phone) {
        super(name, email, password, phone);
        this.recID = recID;
    }

    public void addSlot(Doctor doc, String slot) {
        String normalized = normalize(slot);
        if (!LocalDateTime.parse(normalized, DatabaseStore.SLOT_FORMAT).isAfter(LocalDateTime.now())) {
            throw new IllegalArgumentException("That time has already passed");
        }
        try (Connection con = DatabaseStore.connection();
             PreparedStatement st = con.prepareStatement(SQL_ADD_SLOT)) {
            st.setInt(1, doc.getDocID());
            st.setString(2, normalized);
            st.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("Could not add the slot: " + e.getMessage(), e);
        }
    }

    public void removeSlot(Doctor doc, String slot) {
        String normalized = normalize(slot);
        try (Connection con = DatabaseStore.connection();
             PreparedStatement st = con.prepareStatement(SQL_REMOVE_SLOT)) {
            st.setInt(1, doc.getDocID());
            st.setString(2, normalized);
            st.setInt(3, doc.getDocID());
            st.setString(4, normalized);
            if (st.executeUpdate() != 1) {
                throw new IllegalStateException("That slot is booked (cancel the appointment first) or no longer exists");
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Could not remove the slot: " + e.getMessage(), e);
        }
    }

    private static String normalize(String slot) {
        try {
            LocalDateTime when = LocalDateTime.parse(slot, DatabaseStore.SLOT_FORMAT);
            return when.format(DatabaseStore.SLOT_FORMAT);
        } catch (DateTimeParseException | NullPointerException e) {
            throw new IllegalArgumentException("A slot must look like 2026-12-01 09:00");
        }
    }

    public int getRecID() { return recID; }
}
