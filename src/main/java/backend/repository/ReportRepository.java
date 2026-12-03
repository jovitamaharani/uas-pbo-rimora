/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package backend.repository;

/**
 *
 * @author Dapaa
 */
import backend.db.DBHelper;
import backend.model.Report;
import backend.model.ScheduleOption;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Date;
import java.sql.Time;
import java.sql.Timestamp;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.time.LocalDate;
import java.time.LocalTime;
import java.sql.Types;

public class ReportRepository {

    public void insertReport(
            UUID scheduleId,
            String activityType,
            String mode,
            String description,
            LocalDate reportDate,
            LocalTime lecturerEnter,
            LocalTime lecturerLeave,
            LocalTime studentLeaving,
            Integer studentAttendance,
            String lecturerAttendance
    ) throws SQLException {

        String sql = """
        INSERT INTO reports (
            id, schedule_id, user_id, activity_type_id,
            mode, description, report_date,
            lecturer_enter, lecturer_leave, student_leaving,
            created_at, student_attendance, lecturer_attendance
        )
        SELECT
            gen_random_uuid(), ?, ?, at.id,
            CAST(? AS report_mode), ?, ?,
            ?, ?, ?,
            CURRENT_TIMESTAMP, ?, ?
        FROM activity_types at
        WHERE at.name = ?
    """;

        try (Connection conn = DBHelper.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setObject(1, scheduleId);
            stmt.setObject(2, UUID.fromString(
                    "90424c59-c2bc-435b-9c34-0b548cefc917"
            ));
            stmt.setString(3, mode);
            stmt.setString(4, description);
            stmt.setDate(5, Date.valueOf(reportDate));

            if (lecturerEnter == null) {
                stmt.setNull(6, Types.TIME);
            } else {
                stmt.setTime(6, Time.valueOf(lecturerEnter));
            }

            if (lecturerLeave == null) {
                stmt.setNull(7, Types.TIME);
            } else {
                stmt.setTime(7, Time.valueOf(lecturerLeave));
            }

            if (studentLeaving == null) {
                stmt.setNull(8, Types.TIME);
            } else {
                stmt.setTime(8, Time.valueOf(studentLeaving));
            }

            if (studentAttendance == null) {
                stmt.setNull(9, Types.INTEGER);
            } else {
                stmt.setInt(9, studentAttendance);
            }

            stmt.setString(10, lecturerAttendance);
            stmt.setString(11, activityType);

            int rows = stmt.executeUpdate();

            if (rows == 0) {
                throw new SQLException(
                        "Jenis aktivitas tidak ditemukan: " + activityType
                );
            }
        }
    }

    // Mengambil seluruh jenis aktivitas
    public List<String> findAllActivityTypes() throws SQLException {

        String sql = """
            SELECT name
            FROM activity_types
            ORDER BY name ASC
            """;

        List<String> list = new ArrayList<>();

        try (Connection conn = DBHelper.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql); ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                list.add(rs.getString("name"));
            }
        }

        return list;
    }

// Mengambil seluruh jadwal perkuliahan
    public List<ScheduleOption> findAllSchedules() throws SQLException {

        String sql = """
        SELECT
            s.id,
            c.name AS course,
            sc.name AS student_class,
            l.name AS lecturer,
            s.day_of_week,
            s.start_time,
            s.end_time,
            s.semester
        FROM schedules s
        JOIN courses c ON c.id = s.course_id
        JOIN student_class sc ON sc.id = s.student_class_id
        JOIN lecturers l ON l.id = s.lecturer_id
        ORDER BY s.day_of_week, s.start_time
        """;

        List<ScheduleOption> list = new ArrayList<>();

        try (Connection conn = DBHelper.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql); ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {

                ScheduleOption schedule = new ScheduleOption(
                        rs.getObject("id", UUID.class),
                        rs.getString("course"),
                        rs.getString("student_class"),
                        rs.getString("lecturer"),
                        rs.getInt("day_of_week"),
                        rs.getString("start_time"),
                        rs.getString("end_time"),
                        rs.getString("semester")
                );

                list.add(schedule);
            }
        }

        return list;
    }

    // Mengambil data jurnal aktivitas dari view vw_reports
    private static final String BASE_SELECT = """
            SELECT
                v.*,
                rp.activity_type_id,
                rp.student_attendance,
                rp.lecturer_attendance
            FROM vw_reports v
            JOIN reports rp ON rp.id = v.id
            """;

    // Mengambil seluruh jurnal aktivitas
    public List<Report> findAllReports() throws SQLException {

        String sql = BASE_SELECT
                + " ORDER BY v.report_date DESC, v.created_at DESC";

        List<Report> list = new ArrayList<>();

        try (Connection conn = DBHelper.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql); ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }

        return list;
    }

    // Menghitung seluruh jurnal aktivitas
    public int countReports() throws SQLException {

        String sql = "SELECT COUNT(*) FROM reports";

        try (Connection conn = DBHelper.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql); ResultSet rs = stmt.executeQuery()) {

            if (rs.next()) {
                return rs.getInt(1);
            }
        }

        return 0;
    }

    // Menghitung total mahasiswa hadir
    public int countStudentAttendance() throws SQLException {

        String sql = "SELECT COALESCE(SUM(student_attendance), 0) FROM reports";

        try (Connection conn = DBHelper.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql); ResultSet rs = stmt.executeQuery()) {

            if (rs.next()) {
                return rs.getInt(1);
            }
        }

        return 0;
    }

    // Menghitung total jurnal dengan status dosen hadir
    public int countLecturerPresent() throws SQLException {

        String sql = "SELECT COUNT(*) FROM reports "
                + "WHERE LOWER(lecturer_attendance) = 'hadir'";

        try (Connection conn = DBHelper.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql); ResultSet rs = stmt.executeQuery()) {

            if (rs.next()) {
                return rs.getInt(1);
            }
        }

        return 0;
    }

// Menghitung total jurnal dengan status dosen tidak hadir
    public int countLecturerAbsent() throws SQLException {

        String sql = "SELECT COUNT(*) FROM reports "
                + "WHERE LOWER(lecturer_attendance) = 'tidak hadir'";

        try (Connection conn = DBHelper.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql); ResultSet rs = stmt.executeQuery()) {

            if (rs.next()) {
                return rs.getInt(1);
            }
        }

        return 0;
    }

    // Mengambil jurnal berdasarkan kata kunci
    public List<Report> searchReports(String keyword)
            throws SQLException {

        if (keyword == null || keyword.isBlank()) {
            return findAllReports();
        }

        String sql = BASE_SELECT + """
                WHERE COALESCE(v.course, '') ILIKE ?
                   OR COALESCE(v.lecturer, '') ILIKE ?
                   OR COALESCE(v.classroom, '') ILIKE ?
                   OR COALESCE(v.description, '') ILIKE ?
                   OR COALESCE(v.activity_type, '') ILIKE ?
                ORDER BY v.report_date DESC, v.created_at DESC
                """;

        List<Report> list = new ArrayList<>();
        String pattern = "%" + keyword.trim() + "%";

        try (Connection conn = DBHelper.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {

            for (int i = 1; i <= 5; i++) {
                stmt.setString(i, pattern);
            }

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }

        return list;
    }

    // Menghitung booking berdasarkan bulan
    public int countBookingsByMonth(YearMonth month)
            throws SQLException {

        String sql = """
                SELECT COUNT(*)
                FROM bookings
                WHERE date >= ?
                  AND date < ?
                  AND status IN ('confirmed', 'completed')
                """;

        try (Connection conn = DBHelper.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setDate(1, Date.valueOf(month.atDay(1)));
            stmt.setDate(2, Date.valueOf(month.plusMonths(1).atDay(1)));

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }

        return 0;
    }

    // Menyimpan jurnal aktivitas baru
    public boolean insertReport(Report report) throws SQLException {

        String sql = """
        INSERT INTO reports (
            schedule_id,
            user_id,
            activity_type_id,
            mode,
            description,
            report_date,
            lecturer_enter,
            lecturer_leave,
            student_leaving,
            student_attendance,
            lecturer_attendance
        )
        VALUES (
            ?,
            ?,
            (SELECT id FROM activity_types WHERE name = ?),
            ?::report_mode,
            ?,
            ?,
            ?,
            ?,
            ?,
            ?,
            ?
        )
        """;

        try (Connection conn = DBHelper.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setObject(1, report.getScheduleId());

            if (report.getUserId() == null) {
                stmt.setNull(2, java.sql.Types.OTHER);
            } else {
                stmt.setObject(2, report.getUserId());
            }

            stmt.setString(3, report.getActivityType());
            stmt.setString(4, report.getMode());
            stmt.setString(5, report.getDescription());

            stmt.setDate(6, Date.valueOf(report.getReportDate()));

            if (report.getLecturerEnter() != null) {
                stmt.setTime(7, Time.valueOf(report.getLecturerEnter()));
            } else {
                stmt.setNull(7, java.sql.Types.TIME);
            }

            if (report.getLecturerLeave() != null) {
                stmt.setTime(8, Time.valueOf(report.getLecturerLeave()));
            } else {
                stmt.setNull(8, java.sql.Types.TIME);
            }

            if (report.getStudentLeaving() != null) {
                stmt.setTime(9, Time.valueOf(report.getStudentLeaving()));
            } else {
                stmt.setNull(9, java.sql.Types.TIME);
            }

            if (report.getStudentAttendance() != null) {
                stmt.setInt(10, report.getStudentAttendance());
            } else {
                stmt.setNull(10, java.sql.Types.INTEGER);
            }

            stmt.setString(11, report.getLecturerAttendance());

            return stmt.executeUpdate() > 0;
        }
    }

    public boolean deleteReport(UUID reportId) throws SQLException {
        String sql = "DELETE FROM reports WHERE id = ?";

        try (Connection conn = DBHelper.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setObject(1, reportId);

            return stmt.executeUpdate() > 0;
        }
    }

    // Mengubah data ResultSet menjadi objek Report
    private Report mapRow(ResultSet rs) throws SQLException {

        Report report = new Report();

        report.setId(rs.getObject("id", UUID.class));
        report.setScheduleId(rs.getObject("schedule_id", UUID.class));
        report.setUserId(rs.getObject("user_id", UUID.class));
        report.setActivityTypeId(
                rs.getObject("activity_type_id", UUID.class));

        report.setMode(rs.getString("mode"));
        report.setDescription(rs.getString("description"));
        report.setActivityType(rs.getString("activity_type"));

        Date reportDate = rs.getDate("report_date");
        report.setReportDate(
                reportDate != null ? reportDate.toLocalDate() : null);

        Time lecturerEnter = rs.getTime("lecturer_enter");
        report.setLecturerEnter(
                lecturerEnter != null ? lecturerEnter.toLocalTime() : null);

        Time lecturerLeave = rs.getTime("lecturer_leave");
        report.setLecturerLeave(
                lecturerLeave != null ? lecturerLeave.toLocalTime() : null);

        Time studentLeaving = rs.getTime("student_leaving");
        report.setStudentLeaving(
                studentLeaving != null ? studentLeaving.toLocalTime() : null);

        Timestamp createdAt = rs.getTimestamp("created_at");
        report.setCreatedAt(
                createdAt != null ? createdAt.toLocalDateTime() : null);

        Number studentAttendance
                = (Number) rs.getObject("student_attendance");

        report.setStudentAttendance(
                studentAttendance != null
                        ? studentAttendance.intValue()
                        : null);

        report.setLecturerAttendance(
                rs.getString("lecturer_attendance"));

        report.setCourse(rs.getString("course"));
        report.setLecturer(rs.getString("lecturer"));
        report.setClassroom(rs.getString("classroom"));
        report.setRoom(rs.getString("room"));
        report.setReportedBy(rs.getString("reported_by"));

        Number lateMinutes
                = (Number) rs.getObject("lecturer_late_minutes");

        report.setLecturerLateMinutes(
                lateMinutes != null
                        ? lateMinutes.intValue()
                        : null);

        return report;
    }
}
