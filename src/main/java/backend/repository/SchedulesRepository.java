package backend.repository;

import backend.db.DBHelper;
import backend.model.Schedules;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Time;
import java.sql.Types;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

public class SchedulesRepository implements CrudRepository<Schedules, UUID> {

    private static final LocalDate DEFAULT_DATE = LocalDate.of(1970, 1, 1);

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

    public static class TimeSlotOption {
        private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HH:mm");
        private final int slotNo;
        private final LocalTime startTime;
        private final LocalTime endTime;
        private final boolean start;

        public TimeSlotOption(int slotNo, LocalTime startTime, LocalTime endTime, boolean start) {
            this.slotNo = slotNo;
            this.startTime = startTime;
            this.endTime = endTime;
            this.start = start;
        }

        public int getSlotNo() {
            return slotNo;
        }

        public LocalTime getStartTime() {
            return startTime;
        }

        public LocalTime getEndTime() {
            return endTime;
        }

        public LocalTime getTime() {
            return start ? startTime : endTime;
        }

        @Override
        public String toString() {
            LocalTime t = getTime();
            return "Jam ke-" + slotNo + (t != null ? " (" + t.format(TIME_FMT) + ")" : "");
        }
    }

    private static final String BASE_SELECT = """
            SELECT s.id, s.room_id, s.student_class_id, s.lecturer_id, s.course_id,
                   s.day_of_week, s.start_time, s.end_time, s.semester::text AS semester
            FROM public.schedules s
            """;

    @Override
    public List<Schedules> findAll() throws SQLException {
        String sql = BASE_SELECT + " ORDER BY s.day_of_week ASC, s.start_time ASC";
        List<Schedules> list = new ArrayList<>();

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
    public Optional<Schedules> findById(UUID id) throws SQLException {
        String sql = BASE_SELECT + " WHERE s.id = ?";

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

    public List<Schedules> findByRoomId(UUID roomId) throws SQLException {
        if (roomId == null) {
            return findAll();
        }

        String sql = BASE_SELECT + " WHERE s.room_id = ? ORDER BY s.day_of_week ASC, s.start_time ASC";
        return queryListWithUuid(sql, roomId);
    }

    public List<Schedules> findByStudentClassId(UUID studentClassId) throws SQLException {
        if (studentClassId == null) {
            return findAll();
        }

        String sql = BASE_SELECT + " WHERE s.student_class_id = ? ORDER BY s.day_of_week ASC, s.start_time ASC";
        return queryListWithUuid(sql, studentClassId);
    }

    public List<Schedules> findByDay(int dayOfWeek) throws SQLException {
        String sql = BASE_SELECT + " WHERE s.day_of_week = ? ORDER BY s.start_time ASC";
        List<Schedules> list = new ArrayList<>();

        try (Connection conn = DBHelper.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, dayOfWeek);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public List<Schedules> search(String keyword) throws SQLException {
        if (keyword == null || keyword.isBlank()) {
            return findAll();
        }

        String sql = BASE_SELECT + """
                WHERE s.id IN (
                    SELECT id FROM public.vw_schedules
                    WHERE COALESCE(course, '') ILIKE ?
                       OR COALESCE(classroom, '') ILIKE ?
                       OR COALESCE(hari, '') ILIKE ?
                )
                   OR COALESCE(s.semester::text, '') ILIKE ?
                ORDER BY s.day_of_week ASC, s.start_time ASC
                """;
        List<Schedules> list = new ArrayList<>();
        String pattern = "%" + keyword.trim() + "%";

        try (Connection conn = DBHelper.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            for (int i = 1; i <= 4; i++) {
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
// konflik
    public boolean hasConflict(Schedules entity) throws SQLException {
        return findConflictMessage(entity).isPresent();
    }

    public Optional<String> findConflictMessage(Schedules entity) throws SQLException {
        if (entity == null) {
            return Optional.of("Data jadwal tidak boleh kosong.");
        }
        if (entity.getStart_time() == null || entity.getEnd_time() == null) {
            return Optional.of("Waktu mulai dan waktu selesai wajib diisi.");
        }

        LocalTime newStart = entity.getStart_time().toLocalTime();
        LocalTime newEnd = entity.getEnd_time().toLocalTime();
        if (!newStart.isBefore(newEnd)) {
            return Optional.of("Waktu mulai harus lebih awal dari waktu selesai.");
        }

        StringBuilder sql = new StringBuilder("""
                SELECT room_id, student_class_id, lecturer_id
                FROM public.schedules
                WHERE day_of_week = ?
                  AND start_time < ?
                  AND end_time > ?
                  AND (room_id = ? OR student_class_id = ? OR lecturer_id = ?)
                """);

        String semester = entity.getSemester();
        boolean hasSemester = semester != null && !semester.isBlank();
        if (hasSemester) {
            sql.append(" AND semester::text = ?");
        }

        boolean hasId = entity.getId() != null;
        if (hasId) {
            sql.append(" AND id <> ?");
        }

        Set<String> reasons = new LinkedHashSet<>();

        try (Connection conn = DBHelper.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql.toString())) {

            int idx = 1;
            stmt.setInt(idx++, entity.getDays_of_week());
            stmt.setTime(idx++, Time.valueOf(newEnd));
            stmt.setTime(idx++, Time.valueOf(newStart));
            setUuidOrNull(stmt, idx++, entity.getRoom_id());
            setUuidOrNull(stmt, idx++, entity.getStudent_class_id());
            setUuidOrNull(stmt, idx++, entity.getLecturer_id());
            

            if (hasSemester) {
                stmt.setString(idx++, semester);
            }
            if (hasId) {
                stmt.setObject(idx++, entity.getId());
            }

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    UUID existingRoom = rs.getObject("room_id", UUID.class);
                    UUID existingClass = rs.getObject("student_class_id", UUID.class);
                    UUID existingLecturer = rs.getObject("lecturer_id", UUID.class);

                    if (entity.getRoom_id() != null && entity.getRoom_id().equals(existingRoom)) {
                        reasons.add("ruangan sudah dipakai");
                    }
                    if (entity.getStudent_class_id() != null && entity.getStudent_class_id().equals(existingClass)) {
                        reasons.add("kelas sudah memiliki jadwal");
                    }
                    if (entity.getLecturer_id() != null && entity.getLecturer_id().equals(existingLecturer)) {
                        reasons.add("dosen sudah memiliki jadwal mengajar");
                    }
                }
            }
        }

        if (reasons.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of("Jadwal bentrok: " + String.join(", ", reasons) + " pada hari dan jam tersebut.");
    }

    @Override
    public boolean insert(Schedules entity) throws SQLException {
        Optional<String> conflict = findConflictMessage(entity);
        if (conflict.isPresent()) {
            throw new SQLException(conflict.get());
        }

        String sql = """
                INSERT INTO public.schedules (
                    room_id, student_class_id, lecturer_id, course_id,
                    day_of_week, start_time, end_time, semester
                )
                VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                RETURNING id
                """;

        try (Connection conn = DBHelper.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            bindParams(stmt, entity);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    entity.setId(rs.getObject("id", UUID.class));
                    return true;
                }
            }
        }
        return false;
    }

    @Override
    public boolean update(Schedules entity) throws SQLException {
        Optional<String> conflict = findConflictMessage(entity);
        if (conflict.isPresent()) {
            throw new SQLException(conflict.get());
        }

        String sql = """
                UPDATE public.schedules
                SET room_id = ?, student_class_id = ?, lecturer_id = ?, course_id = ?,
                    day_of_week = ?, start_time = ?, end_time = ?, semester = ?
                WHERE id = ?
                """;

        try (Connection conn = DBHelper.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            bindParams(stmt, entity);
            stmt.setObject(9, entity.getId());

            return stmt.executeUpdate() > 0;
        }
    }

    @Override
    public boolean delete(UUID id) throws SQLException {
        String sql = "DELETE FROM public.schedules WHERE id = ?";

        try (Connection conn = DBHelper.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setObject(1, id);
            return stmt.executeUpdate() > 0;
        }
    }

    public List<ComboOption> findRoomOptions() throws SQLException {
        String sql = "SELECT id, name FROM public.rooms ORDER BY name ASC";
        return queryComboOptions(sql, "id", "name");
    }

    public List<ComboOption> findStudentClassOptions() throws SQLException {
        String sql = "SELECT id, name FROM public.student_class ORDER BY name ASC";
        return queryComboOptions(sql, "id", "name");
    }

    public List<ComboOption> findLecturerOptions() throws SQLException {
        String sql = "SELECT id, name FROM public.lecturers ORDER BY name ASC";
        return queryComboOptions(sql, "id", "name");
    }

    public List<ComboOption> findCourseOptions() throws SQLException {
        String sql = "SELECT id, name FROM public.courses ORDER BY name ASC";
        return queryComboOptions(sql, "id", "name");
    }

    public List<TimeSlotOption> findTimeSlotOptions(boolean isStart) throws SQLException {
        String sql = "SELECT slot_no, start_time, end_time FROM public.time_slots ORDER BY slot_no ASC";
        List<TimeSlotOption> options = new ArrayList<>();

        try (Connection conn = DBHelper.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql);
                ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                Time startTs = rs.getTime("start_time");
                Time endTs = rs.getTime("end_time");
                options.add(new TimeSlotOption(
                        rs.getInt("slot_no"),
                        startTs != null ? startTs.toLocalTime() : null,
                        endTs != null ? endTs.toLocalTime() : null,
                        isStart));
            }
        }
        return options;
    }

    public List<ComboOption> findScheduleOptions() throws SQLException {
        String sql = "SELECT id, course, classroom, hari FROM public.vw_schedules ORDER BY course ASC, classroom ASC";
        List<ComboOption> options = new ArrayList<>();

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

    private List<Schedules> queryListWithUuid(String sql, UUID param) throws SQLException {
        List<Schedules> list = new ArrayList<>();

        try (Connection conn = DBHelper.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setObject(1, param);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    private List<ComboOption> queryComboOptions(String sql, String idCol, String labelCol) throws SQLException {
        List<ComboOption> options = new ArrayList<>();

        try (Connection conn = DBHelper.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql);
                ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                options.add(new ComboOption(
                        rs.getObject(idCol, UUID.class),
                        rs.getString(labelCol)));
            }
        }
        return options;
    }

    private void bindParams(PreparedStatement stmt, Schedules entity) throws SQLException {
        setUuidOrNull(stmt, 1, entity.getRoom_id());
        setUuidOrNull(stmt, 2, entity.getStudent_class_id());
        setUuidOrNull(stmt, 3, entity.getLecturer_id());
        setUuidOrNull(stmt, 4, entity.getCourse_id());
        stmt.setInt(5, entity.getDays_of_week());

        if (entity.getStart_time() != null) {
            stmt.setTime(6, Time.valueOf(entity.getStart_time().toLocalTime()));
        } else {
            stmt.setNull(6, Types.TIME);
        }

        if (entity.getEnd_time() != null) {
            stmt.setTime(7, Time.valueOf(entity.getEnd_time().toLocalTime()));
        } else {
            stmt.setNull(7, Types.TIME);
        }

        String semester = entity.getSemester();
        if (semester != null && !semester.isBlank()) {
            stmt.setObject(8, semester, Types.OTHER);
        } else {
            stmt.setNull(8, Types.OTHER);
        }
    }

    private void setUuidOrNull(PreparedStatement stmt, int index, UUID value) throws SQLException {
        if (value != null) {
            stmt.setObject(index, value);
        } else {
            stmt.setNull(index, Types.OTHER);
        }
    }

    private Schedules mapRow(ResultSet rs) throws SQLException {
        Schedules schedule = new Schedules();
        schedule.setId(rs.getObject("id", UUID.class));
        schedule.setRoom_id(rs.getObject("room_id", UUID.class));
        schedule.setStudent_class_id(rs.getObject("student_class_id", UUID.class));
        schedule.setLecturer_id(rs.getObject("lecturer_id", UUID.class));
        schedule.setCourse_id(rs.getObject("course_id", UUID.class));
        schedule.setDays_of_week(rs.getInt("day_of_week"));

        Time startSqlTime = rs.getTime("start_time");
        schedule.setStart_time(startSqlTime != null ? startSqlTime.toLocalTime().atDate(DEFAULT_DATE) : null);

        Time endSqlTime = rs.getTime("end_time");
        schedule.setEnd_time(endSqlTime != null ? endSqlTime.toLocalTime().atDate(DEFAULT_DATE) : null);

        schedule.setSemester(rs.getString("semester"));
        return schedule;
    }
}
