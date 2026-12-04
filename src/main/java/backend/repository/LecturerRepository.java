/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package backend.repository;

import backend.db.DBHelper;
import backend.model.Lecturer;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class LecturerRepository implements CrudRepository<Lecturer, UUID> {

    @Override
    public List<Lecturer> findAll() throws SQLException {
        String sql = "SELECT id, kode, name, telepon FROM lecturers ORDER BY name ASC";
        List<Lecturer> list = new ArrayList<>();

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
    public Optional<Lecturer> findById(UUID id) throws SQLException {
        String sql = "SELECT id, kode, name, telepon FROM lecturers WHERE id = ?";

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

    public Optional<Lecturer> findByKode(String kode) throws SQLException {
        String sql = "SELECT id, kode, name, telepon FROM lecturers WHERE kode = ?";

        try (Connection conn = DBHelper.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, kode);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
        }
        return Optional.empty();
    }

    @Override
    public boolean insert(Lecturer entity) throws SQLException {
        String sql = "INSERT INTO lecturers (kode, name, telepon) VALUES (?, ?, ?) RETURNING id";

        try (Connection conn = DBHelper.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, entity.getKode());
            stmt.setString(2, entity.getName());
            stmt.setString(3, entity.getTelepon());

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
    public boolean update(Lecturer entity) throws SQLException {
        String sql = "UPDATE lecturers SET kode = ?, name = ?, telepon = ? WHERE id = ?";

        try (Connection conn = DBHelper.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, entity.getKode());
            stmt.setString(2, entity.getName());
            stmt.setString(3, entity.getTelepon());
            stmt.setObject(4, entity.getId());

            return stmt.executeUpdate() > 0;
        }
    }

    @Override
    public boolean delete(UUID id) throws SQLException {
        String sql = "DELETE FROM lecturers WHERE id = ?";

        try (Connection conn = DBHelper.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setObject(1, id);
            return stmt.executeUpdate() > 0;
        }
    }

    private Lecturer mapRow(ResultSet rs) throws SQLException {
        Lecturer lecturer = new Lecturer();
        lecturer.setId(rs.getObject("id", UUID.class));
        lecturer.setKode(rs.getString("kode"));
        lecturer.setName(rs.getString("name"));
        lecturer.setTelepon(rs.getString("telepon"));
        return lecturer;
    }
}
