package backend.repository;

import backend.db.DBHelper;
import backend.model.Room;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class RoomRepository implements CrudRepository<Room, UUID> {

    private static final String BASE_SELECT = """
            SELECT rm.id, rm.name, rm.building, rm.floor, rm.capacity,
                   rm.chairs, rm.tables, rm.facilities, rm.is_active,
                   rm.image_path, rm.room_type::text AS room_type,
                   COALESCE(v.status, CASE WHEN rm.is_active THEN 'kosong' ELSE 'nonaktif' END) AS status
            FROM rooms rm
            LEFT JOIN vw_room_status v ON v.id = rm.id
            """;

    @Override
    public List<Room> findAll() throws SQLException {
        String sql = BASE_SELECT + " ORDER BY rm.building ASC, rm.floor ASC, rm.name ASC";
        List<Room> rooms = new ArrayList<>();

        try (Connection conn = DBHelper.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql);
                ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                rooms.add(mapRow(rs));
            }
        }
        return rooms;
    }

    @Override
    public Optional<Room> findById(UUID id) throws SQLException {
        String sql = BASE_SELECT + " WHERE rm.id = ?";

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

    public List<Room> search(String keyword, String building, String status) throws SQLException {
        StringBuilder sql = new StringBuilder(BASE_SELECT).append(" WHERE 1=1");
        List<Object> params = new ArrayList<>();

        if (keyword != null && !keyword.isBlank()) {
            sql.append(" AND (rm.name ILIKE ? OR rm.building ILIKE ? OR COALESCE(rm.facilities, '') ILIKE ?)");
            String pattern = "%" + keyword.trim() + "%";
            params.add(pattern);
            params.add(pattern);
            params.add(pattern);
        }

        if (building != null && !building.isBlank() && !"Semua Gedung".equalsIgnoreCase(building.trim())) {
            sql.append(" AND rm.building = ?");
            params.add(building.trim());
        }

        if (status != null && !status.isBlank() && !"Semua Status".equalsIgnoreCase(status.trim())) {
            String trimmedStatus = status.trim();
            if ("Aktif".equalsIgnoreCase(trimmedStatus)) {
                sql.append(" AND rm.is_active = TRUE");
            } else if ("Tidak Aktif".equalsIgnoreCase(trimmedStatus)) {
                sql.append(" AND rm.is_active = FALSE");
            } else {
                sql.append(" AND LOWER(COALESCE(v.status, CASE WHEN rm.is_active THEN 'kosong' ELSE 'nonaktif' END)) = LOWER(?)");
                params.add(trimmedStatus);
            }
        }

        sql.append(" ORDER BY rm.building ASC, rm.floor ASC, rm.name ASC");

        List<Room> rooms = new ArrayList<>();
        try (Connection conn = DBHelper.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql.toString())) {

            for (int i = 0; i < params.size(); i++) {
                stmt.setObject(i + 1, params.get(i));
            }

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    rooms.add(mapRow(rs));
                }
            }
        }
        return rooms;
    }

    public List<String> findAllBuildings() throws SQLException {
        String sql = "SELECT DISTINCT building FROM rooms WHERE building IS NOT NULL AND building <> '' ORDER BY building ASC";
        List<String> buildings = new ArrayList<>();

        try (Connection conn = DBHelper.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql);
                ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                buildings.add(rs.getString("building"));
            }
        }
        return buildings;
    }

    @Override
    public boolean insert(Room entity) throws SQLException {
        String sql = """
                INSERT INTO rooms (
                    name, building, floor, capacity, chairs, tables,
                    facilities, is_active, image_path, room_type
                )
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, CAST(? AS room_type))
                RETURNING id
                """;

        try (Connection conn = DBHelper.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            bindRoomParams(stmt, entity);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    entity.setId(rs.getObject("id", UUID.class));
                    entity.setStatus(entity.isActive() ? "kosong" : "nonaktif");
                    return true;
                }
            }
        }
        return false;
    }

    @Override
    public boolean update(Room entity) throws SQLException {
        String sql = """
                UPDATE rooms
                SET name = ?, building = ?, floor = ?, capacity = ?, chairs = ?,
                    tables = ?, facilities = ?, is_active = ?, image_path = ?,
                    room_type = CAST(? AS room_type)
                WHERE id = ?
                """;

        try (Connection conn = DBHelper.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            bindRoomParams(stmt, entity);
            stmt.setObject(11, entity.getId());

            return stmt.executeUpdate() > 0;
        }
    }

    @Override
    public boolean delete(UUID id) throws SQLException {
        String sql = "DELETE FROM rooms WHERE id = ?";

        try (Connection conn = DBHelper.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setObject(1, id);
            return stmt.executeUpdate() > 0;
        }
    }

    private void bindRoomParams(PreparedStatement stmt, Room entity) throws SQLException {
        stmt.setString(1, entity.getName());
        stmt.setString(2, entity.getBuilding());
        stmt.setInt(3, entity.getFloor());
        stmt.setInt(4, entity.getCapacity());
        stmt.setInt(5, entity.getChairs());
        stmt.setInt(6, entity.getTables());
        stmt.setString(7, entity.getFacilities());
        stmt.setBoolean(8, entity.isActive());
        stmt.setString(9, entity.getImagePath());

        String roomType = entity.getRoomType();
        if (roomType == null || roomType.isBlank()) {
            stmt.setNull(10, Types.VARCHAR);
        } else {
            stmt.setString(10, roomType);
        }
    }

    private Room mapRow(ResultSet rs) throws SQLException {
        Room room = new Room();
        room.setId(rs.getObject("id", UUID.class));
        room.setName(rs.getString("name"));
        room.setBuilding(rs.getString("building"));
        room.setFloor(rs.getInt("floor"));
        room.setCapacity(rs.getInt("capacity"));
        room.setChairs(rs.getInt("chairs"));
        room.setTables(rs.getInt("tables"));
        room.setFacilities(rs.getString("facilities"));
        room.setActive(rs.getBoolean("is_active"));
        room.setImagePath(rs.getString("image_path"));
        room.setRoomType(rs.getString("room_type"));
        room.setStatus(rs.getString("status"));
        return room;
    }
}
