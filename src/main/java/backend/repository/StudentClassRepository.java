package backend.repository;

import backend.db.DBHelper;
import backend.model.StudentClass;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class StudentClassRepository implements CrudRepository<StudentClass, UUID> {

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
            SELECT id, academic_year_id, name
            FROM public.student_class
            """;

    @Override
    public List<StudentClass> findAll() throws SQLException {
        String sql = BASE_SELECT + " ORDER BY name ASC";
        List<StudentClass> list = new ArrayList<>();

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
    public Optional<StudentClass> findById(UUID id) throws SQLException {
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

    public List<StudentClass> findByAcademicYearId(UUID academicYearId) throws SQLException {
        if (academicYearId == null) {
            return findAll();
        }

        String sql = BASE_SELECT + " WHERE academic_year_id = ? ORDER BY name ASC";
        List<StudentClass> list = new ArrayList<>();

        try (Connection conn = DBHelper.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setObject(1, academicYearId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public List<StudentClass> search(String keyword) throws SQLException {
        if (keyword == null || keyword.isBlank()) {
            return findAll();
        }

        String sql = BASE_SELECT + " WHERE name ILIKE ? ORDER BY name ASC";
        List<StudentClass> list = new ArrayList<>();
        String pattern = "%" + keyword.trim() + "%";

        try (Connection conn = DBHelper.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, pattern);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    @Override
    public boolean insert(StudentClass entity) throws SQLException {
        String sql = """
                INSERT INTO public.student_class (academic_year_id, name)
                VALUES (?, ?)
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
    public boolean update(StudentClass entity) throws SQLException {
        String sql = """
                UPDATE public.student_class
                SET academic_year_id = ?, name = ?
                WHERE id = ?
                """;

        try (Connection conn = DBHelper.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            bindParams(stmt, entity);
            stmt.setObject(3, entity.getId());

            return stmt.executeUpdate() > 0;
        }
    }

    @Override
    public boolean delete(UUID id) throws SQLException {
        String sql = "DELETE FROM public.student_class WHERE id = ?";

        try (Connection conn = DBHelper.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setObject(1, id);
            return stmt.executeUpdate() > 0;
        }
    }

    public List<ComboOption> findClassOptions() throws SQLException {
        String sql = "SELECT id, name FROM public.student_class ORDER BY name ASC";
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

    public List<ComboOption> findAcademicYearOptions() throws SQLException {
        String sql = "SELECT id, name FROM public.academic_years ORDER BY name DESC";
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

    private void bindParams(PreparedStatement stmt, StudentClass entity) throws SQLException {
        if (entity.getAcademic_year_id() != null) {
            stmt.setObject(1, entity.getAcademic_year_id());
        } else {
            stmt.setNull(1, Types.OTHER);
        }
        stmt.setString(2, entity.getName());
    }

    private StudentClass mapRow(ResultSet rs) throws SQLException {
        StudentClass studentClass = new StudentClass();
        studentClass.setId(rs.getObject("id", UUID.class));
        studentClass.setAcademic_year_id(rs.getObject("academic_year_id", UUID.class));
        studentClass.setName(rs.getString("name"));
        return studentClass;
    }
}
