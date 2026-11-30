package backend.repository;

import backend.db.DBHelper;
import backend.model.OccupancyLog;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class OccupancyLogRepository implements CrudRepository<OccupancyLog, UUID> {

    public static class ComboOption {
        private final UUID id;
        private final String label;

        public ComboOption(UUID id, String label) {
            this.id = id;
            this.label = label;
        }

        public UUID getId() {
            return id;
        }

        public String getLabel() {
            return label;
        }

        @Override
        public String toString() {
            return label;
        }
    }

    private static final String BASE_SELECT = """
            SELECT id, room_id, room, user_id, user_name, schedule_id, booking_id,
                   course, classroom, purpose, start_time, end_time, is_ongoing, created_at
            FROM vw_occupancy_logs
            """;

    @Override
    public List<OccupancyLog> findAll() throws SQLException {
        String sql = BASE_SELECT + " ORDER BY start_time DESC, created_at DESC";
        List<OccupancyLog> list = new ArrayList<>();

        try (Connection conn = DBHelper.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql);
                ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    @Override
    public Optional<OccupancyLog> findById(UUID id) throws SQLException {
        String sql = BASE_SELECT + " WHERE id = ?";

        try (Connection conn = DBHelper.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setObject(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
        }
        return Optional.empty();
    }

    public List<OccupancyLog> search(String keyword) throws SQLException {
        if (keyword == null || keyword.isBlank()) {
            return findAll();
        }

        String sql = BASE_SELECT + """
                 WHERE room ILIKE ?
                    OR user_name ILIKE ?
                    OR COALESCE(classroom, '') ILIKE ?
                    OR COALESCE(course, '') ILIKE ?
                    OR COALESCE(purpose, '') ILIKE ?
                 ORDER BY start_time DESC, created_at DESC
                """;
        List<OccupancyLog> list = new ArrayList<>();
        String pattern = "%" + keyword.trim() + "%";

        try (Connection conn = DBHelper.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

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

    @Override
    public boolean insert(OccupancyLog entity) throws SQLException {
        String sql = """
                INSERT INTO occupancy_logs (
                    room_id, user_id, schedule_id, booking_id, start_time, end_time
                )
                VALUES (?, ?, ?, ?, ?, ?)
                RETURNING id, created_at
                """;

        try (Connection conn = DBHelper.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            bindParams(stmt, entity);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    entity.setId(rs.getObject("id", UUID.class));
                    Timestamp createdTs = rs.getTimestamp("created_at");
                    entity.setCreatedAt(createdTs != null ? createdTs.toLocalDateTime() : null);
                    return true;
                }
            }
        }
        return false;
    }

    @Override
    public boolean update(OccupancyLog entity) throws SQLException {
        String sql = """
                UPDATE occupancy_logs
                SET room_id = ?, user_id = ?, schedule_id = ?, booking_id = ?,
                    start_time = ?, end_time = ?
                WHERE id = ?
                """;

        try (Connection conn = DBHelper.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            bindParams(stmt, entity);
            stmt.setObject(7, entity.getId());

            return stmt.executeUpdate() > 0;
        }
    }

    @Override
    public boolean delete(UUID id) throws SQLException {
        String sql = "DELETE FROM occupancy_logs WHERE id = ?";

        try (Connection conn = DBHelper.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setObject(1, id);
            return stmt.executeUpdate() > 0;
        }
    }

    public List<ComboOption> findRoomOptions() throws SQLException {
        String sql = "SELECT id, name FROM rooms ORDER BY name ASC";
        List<ComboOption> options = new ArrayList<>();
        try (Connection conn = DBHelper.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql);
                ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                options.add(new ComboOption(
                        rs.getObject("id", UUID.class),
                        rs.getString("name")));
            }
        }
        return options;
    }

    public List<ComboOption> findUserOptions() throws SQLException {
        String sql = """
                SELECT u.id, u.name, sc.name AS classroom
                FROM users u
                LEFT JOIN student_class sc ON sc.id = u.student_class_id
                ORDER BY u.name ASC
                """;
        List<ComboOption> options = new ArrayList<>();
        try (Connection conn = DBHelper.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql);
                ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                String name = rs.getString("name");
                String classroom = rs.getString("classroom");
                String label = (classroom != null && !classroom.isBlank())
                        ? name + " (" + classroom + ")"
                        : name;
                options.add(new ComboOption(rs.getObject("id", UUID.class), label));
            }
        }
        return options;
    }

    public List<ComboOption> findScheduleOptions() throws SQLException {
        String sql = "SELECT id, course, classroom, hari FROM vw_schedules ORDER BY course ASC, classroom ASC";
        List<ComboOption> options = new ArrayList<>();
        options.add(new ComboOption(null, "- Tidak ada -"));
        try (Connection conn = DBHelper.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql);
                ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                String label = rs.getString("course") + " - " + rs.getString("classroom")
                        + " (" + rs.getString("hari") + ")";
                options.add(new ComboOption(rs.getObject("id", UUID.class), label));
            }
        }
        return options;
    }

    public List<ComboOption> findBookingOptions() throws SQLException {
        String sql = "SELECT id, purpose, booked_by FROM vw_bookings ORDER BY created_at DESC";
        List<ComboOption> options = new ArrayList<>();
        options.add(new ComboOption(null, "- Tidak ada -"));
        try (Connection conn = DBHelper.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql);
                ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                String purpose = rs.getString("purpose");
                String bookedBy = rs.getString("booked_by");
                String label = purpose + " (" + bookedBy + ")";
                options.add(new ComboOption(rs.getObject("id", UUID.class), label));
            }
        }
        return options;
    }

    private void bindParams(PreparedStatement stmt, OccupancyLog entity) throws SQLException {
        stmt.setObject(1, entity.getRoomId());
        stmt.setObject(2, entity.getUserId());

        if (entity.getScheduleId() != null) {
            stmt.setObject(3, entity.getScheduleId());
        } else {
            stmt.setNull(3, Types.OTHER);
        }

        if (entity.getBookingId() != null) {
            stmt.setObject(4, entity.getBookingId());
        } else {
            stmt.setNull(4, Types.OTHER);
        }

        stmt.setTimestamp(5, Timestamp.valueOf(entity.getStartTime()));

        if (entity.getEndTime() != null) {
            stmt.setTimestamp(6, Timestamp.valueOf(entity.getEndTime()));
        } else {
            stmt.setNull(6, Types.TIMESTAMP);
        }
    }

    private OccupancyLog mapRow(ResultSet rs) throws SQLException {
        OccupancyLog log = new OccupancyLog();
        log.setId(rs.getObject("id", UUID.class));
        log.setRoomId(rs.getObject("room_id", UUID.class));
        log.setUserId(rs.getObject("user_id", UUID.class));
        log.setScheduleId(rs.getObject("schedule_id", UUID.class));
        log.setBookingId(rs.getObject("booking_id", UUID.class));

        Timestamp startTs = rs.getTimestamp("start_time");
        log.setStartTime(startTs != null ? startTs.toLocalDateTime() : null);

        Timestamp endTs = rs.getTimestamp("end_time");
        log.setEndTime(endTs != null ? endTs.toLocalDateTime() : null);

        Timestamp createdTs = rs.getTimestamp("created_at");
        log.setCreatedAt(createdTs != null ? createdTs.toLocalDateTime() : null);

        log.setRoomName(rs.getString("room"));
        log.setUserName(rs.getString("user_name"));
        log.setClassroom(rs.getString("classroom"));
        log.setCourse(rs.getString("course"));
        log.setPurpose(rs.getString("purpose"));
        log.setOngoing(rs.getBoolean("is_ongoing"));
        return log;
    }
}
