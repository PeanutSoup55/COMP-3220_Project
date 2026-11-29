package org.example.backend;

import org.example.Objects.Appointment;
import org.example.Objects.AppointmentStatus;
import org.example.Objects.Doctor;
import org.example.Objects.Patient;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.List;

/**
 * Booking, cancelling, lateness and no-shows. The rules about a single appointment live in
 * Appointment; this class finds it, applies the rule, and saves the result.
 */
public class AppointmentManager {

    /** Patients can't cancel on their own this close to the start; they phone the receptionist instead. */
    public static final int LATE_CANCEL_HOURS = 2;

    private static final String DEFAULT_LOCATION = "Clinic";

    // an appointment together with its patient and doctor (password columns are deliberately not loaded)
    private static final String SELECT_APPOINTMENTS =
            "SELECT a.id AS apt_id, a.date AS apt_date, a.location AS apt_location, "
                    + "a.status AS apt_status, a.reminder_call AS apt_reminder, "
                    + "p.id AS pat_id, p.name AS pat_name, p.email AS pat_email, p.phone AS pat_phone, "
                    + "p.illness AS pat_illness, p.symptoms AS pat_symptoms, "
                    + "d.id AS doc_id, d.name AS doc_name, d.email AS doc_email, d.phone AS doc_phone, "
                    + "d.field AS doc_field, d.emrgphone AS doc_emrg "
                    + "FROM appointment a "
                    + "JOIN patient p ON p.id = a.p_id "
                    + "JOIN doctor d ON d.id = a.d_id ";

    // one statement: books only if the doctor offers the slot and neither doctor nor patient is busy then
    private static final String SQL_BOOK =
            "INSERT INTO appointment (p_id, d_id, date, location, status, reminder_call) "
                    + "SELECT ?, ?, ?, ?, 'SCHEDULED', 0 "
                    + "WHERE EXISTS (SELECT 1 FROM availability WHERE d_id = ? AND slot = ?) "
                    + "AND NOT EXISTS (SELECT 1 FROM appointment WHERE d_id = ? AND date = ? AND status IN ('SCHEDULED', 'LATE')) "
                    + "AND NOT EXISTS (SELECT 1 FROM appointment WHERE p_id = ? AND date = ? AND status IN ('SCHEDULED', 'LATE'))";

    private static final String SQL_SAVE_STATUS =
            "UPDATE appointment SET status = ?, reminder_call = ? WHERE id = ?";

    private static final fetchData.RowMapper<Appointment> APPOINTMENT = rs -> new Appointment(
            rs.getInt("apt_id"),
            new Patient(rs.getInt("pat_id"), rs.getString("pat_illness"),  rs.getString("pat_symptoms"), rs.getString("pat_name"), rs.getString("pat_email"), "", rs.getInt("pat_phone")),
            new Doctor(rs.getString("doc_name"), rs.getString("doc_email"), "", rs.getString("doc_field"), rs.getInt("doc_phone"), rs.getInt("doc_emrg"), rs.getInt("doc_id")),
            LocalDateTime.parse(rs.getString("apt_date"), DatabaseStore.SLOT_FORMAT),
            rs.getString("apt_location"),
            AppointmentStatus.valueOf(rs.getString("apt_status")),
            rs.getInt("apt_reminder") == 1);

    private final DatabaseStore db;

    public AppointmentManager(DatabaseStore db) {
        this.db = db;
    }

    // ---- booking and cancelling ----

    /**
     * @param slot "yyyy-MM-dd HH:mm"
     * @return true if booked; false if the time is past, not offered, or already taken (by anyone, at any moment)
     */
    public boolean book(Patient patient, Doctor doctor, String slot) {
        String when;
        try {
            LocalDateTime start = LocalDateTime.parse(slot, DatabaseStore.SLOT_FORMAT);
            if (!start.isAfter(LocalDateTime.now())) {
                return false;
            }
            when = start.format(DatabaseStore.SLOT_FORMAT);
        } catch (DateTimeParseException | NullPointerException e) {
            return false;
        }
        try (Connection con = db.connection(); PreparedStatement st = con.prepareStatement(SQL_BOOK)) {
            st.setInt(1, patient.getPatientID());
            st.setInt(2, doctor.getDocID());
            st.setString(3, when);
            st.setString(4, DEFAULT_LOCATION);
            st.setInt(5, doctor.getDocID());
            st.setString(6, when);
            st.setInt(7, doctor.getDocID());
            st.setString(8, when);
            st.setInt(9, patient.getPatientID());
            st.setString(10, when);
            return st.executeUpdate() == 1;
        } catch (SQLException e) {
            System.err.println("book failed: " + e.getMessage());
            return false;
        }
    }

    /** A patient cancelling their own appointment: only if it is theirs and at least LATE_CANCEL_HOURS away. */
    public boolean cancelOwn(int apptId, int patientId) {
        Appointment appt = findById(apptId);
        if (appt == null || appt.getPatient().getPatientID() != patientId) {
            return false;
        }
        LocalDateTime now = LocalDateTime.now();
        if (appt.getDate().minusHours(LATE_CANCEL_HOURS).isBefore(now)) {
            return false;                                  // too late for self-service
        }
        return appt.cancel(now) && save(appt);
    }

    /** The receptionist's override: cancels any appointment that hasn't started, however close it is. */
    public boolean cancelAny(int apptId) {
        Appointment appt = findById(apptId);
        return appt != null && appt.cancel(LocalDateTime.now()) && save(appt);
    }

    // ---- lateness and no-shows ----

    /**
     * The patient is late. Flags the appointment and asks for a reminder call.
     * @return the alert to show the doctor and receptionist, or "" if nothing changed
     */
    public String handleLate(int apptId) {
        Appointment appt = findById(apptId);
        if (appt == null) {
            return "";
        }
        String alert = appt.markLate();
        if (alert.isEmpty() || !save(appt)) {
            return "";
        }
        return alert;
    }

    /**
     * The patient never came. Marks the visit unfinished and books the same patient with the same doctor
     * at the next free slot.
     * @return the new appointment, or null if the doctor has no free slot left (the no-show is still recorded)
     */
    public Appointment handleNoShowAndRebook(int apptId) {
        Appointment appt = findById(apptId);
        if (appt == null) {
            return null;
        }
        appt.markNoShowUnfinished();
        if (appt.getStatus() != AppointmentStatus.NO_SHOW_UNFINISHED || !save(appt)) {
            return null;
        }
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime from = now.isAfter(appt.getDate()) ? now : appt.getDate();
        String after = from.format(DatabaseStore.SLOT_FORMAT);
        String next;
        // keep going if a free slot clashes with something the patient already has
        while ((next = db.findNextOpenSlot(appt.getDoctor().getDocID(), after)) != null) {
            if (book(appt.getPatient(), appt.getDoctor(), next)) {
                List<Appointment> booked = fetchData.query(
                        SELECT_APPOINTMENTS + "WHERE a.d_id = ? AND a.date = ? AND a.status = 'SCHEDULED'",
                        APPOINTMENT, appt.getDoctor().getDocID(), next);
                return booked.isEmpty() ? null : booked.get(0);
            }
            after = next;
        }
        return null;
    }

    // ---- lists ----

    public List<Appointment> getAppointmentsForDoctor(int docId) {
        return fetchData.query(SELECT_APPOINTMENTS + "WHERE a.d_id = ? ORDER BY a.date", APPOINTMENT, docId);
    }

    public List<Appointment> getAppointmentsForPatient(int patientId) {
        return fetchData.query(SELECT_APPOINTMENTS + "WHERE a.p_id = ? ORDER BY a.date", APPOINTMENT, patientId);
    }

    /** Everything, for the receptionist's overview. */
    public List<Appointment> getAllAppointments() {
        return fetchData.query(SELECT_APPOINTMENTS + "ORDER BY a.date", APPOINTMENT);
    }

    // ---- internals ----

    private Appointment findById(int apptId) {
        List<Appointment> found = fetchData.query(SELECT_APPOINTMENTS + "WHERE a.id = ?", APPOINTMENT, apptId);
        return found.isEmpty() ? null : found.get(0);
    }

    private boolean save(Appointment appt) {
        try (Connection con = db.connection(); PreparedStatement st = con.prepareStatement(SQL_SAVE_STATUS)) {
            st.setString(1, appt.getStatus().name());
            st.setInt(2, appt.isReminderCall() ? 1 : 0);
            st.setInt(3, appt.getId());
            return st.executeUpdate() == 1;
        } catch (SQLException e) {
            System.err.println("save failed: " + e.getMessage());
            return false;
        }
    }
}
