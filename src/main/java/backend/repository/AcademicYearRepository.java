/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package backend.repository;

import backend.db.DBHelper;
import backend.model.AcademicYear;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class AcademicYearRepository implements CrudRepository<AcademicYear, UUID> {

    @Override
    public List<AcademicYear> findAll() throws SQLException {
        String sql = "SELECT id, name, is_active FROM academic_years ORDER BY name DESC";
        List<AcademicYear> list = new ArrayList<>();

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
    public Optional<AcademicYear> findById(UUID id) throws SQLException {
        String sql = "SELECT id, name, is_active FROM academic_years WHERE id = ?";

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

    @Override
    public boolean insert(AcademicYear entity) throws SQLException {
        String sql = "INSERT INTO academic_years (name, is_active) VALUES (?, ?) RETURNING id";

        try (Connection conn = DBHelper.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, entity.getName());
            stmt.setBoolean(2, entity.isActive());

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
    public boolean update(AcademicYear entity) throws SQLException {
        String sql = "UPDATE academic_years SET name = ?, is_active = ? WHERE id = ?";

        try (Connection conn = DBHelper.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, entity.getName());
            stmt.setBoolean(2, entity.isActive());
            stmt.setObject(3, entity.getId());

            return stmt.executeUpdate() > 0;
        }
    }

    public void deactivateAll() throws SQLException {
        String sql = "UPDATE academic_years SET is_active = false";

        try (Connection conn = DBHelper.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.executeUpdate();
        }
    }

    @Override
    public boolean delete(UUID id) throws SQLException {
        String sql = "DELETE FROM academic_years WHERE id = ?";

        try (Connection conn = DBHelper.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setObject(1, id);
            return stmt.executeUpdate() > 0;
        }
    }

    private AcademicYear mapRow(ResultSet rs) throws SQLException {
        AcademicYear ay = new AcademicYear();
        ay.setId(rs.getObject("id", UUID.class));
        ay.setName(rs.getString("name"));
        ay.setActive(rs.getBoolean("is_active"));
        return ay;
    }
}
