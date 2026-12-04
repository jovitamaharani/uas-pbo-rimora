package backend.service;

import backend.model.Room;
import backend.repository.RoomRepository;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class RoomService {
    private final RoomRepository repository;

    public RoomService() {
        this.repository = new RoomRepository();
    }

    public List<Room> getAll() throws SQLException {
        return repository.findAll();
    }

    public Optional<Room> getById(UUID id) throws SQLException {
        if (id == null) {
            return Optional.empty();
        }
        return repository.findById(id);
    }

    public List<Room> search(String keyword, String building, String status) throws SQLException {
        return repository.search(keyword, building, status);
    }

    public List<String> getAllBuildings() throws SQLException {
        return repository.findAllBuildings();
    }

    public boolean create(Room room) throws SQLException {
        validateAndNormalize(room);
        return repository.insert(room);
    }

    public boolean update(Room room) throws SQLException {
        if (room == null || room.getId() == null) {
            throw new IllegalArgumentException("ID ruang tidak boleh kosong.");
        }
        validateAndNormalize(room);
        return repository.update(room);
    }

    public boolean delete(UUID id) throws SQLException {
        if (id == null) {
            throw new IllegalArgumentException("Pilih data ruang yang akan dihapus.");
        }
        return repository.delete(id);
    }

    private void validateAndNormalize(Room room) {
        if (room == null) {
            throw new IllegalArgumentException("Data ruang tidak boleh kosong.");
        }
        if (room.getName() == null || room.getName().isBlank()) {
            throw new IllegalArgumentException("Nama Ruang wajib diisi.");
        }
        if (room.getBuilding() == null || room.getBuilding().isBlank()) {
            throw new IllegalArgumentException("Gedung wajib diisi.");
        }
        if (room.getFloor() < 0 || room.getCapacity() < 0 || room.getChairs() < 0 || room.getTables() < 0) {
            throw new IllegalArgumentException("Lantai, Kapasitas, Kursi, dan Meja tidak boleh negatif.");
        }

        room.setName(room.getName().trim());
        room.setBuilding(room.getBuilding().trim());

        String facilities = room.getFacilities();
        room.setFacilities(facilities == null || facilities.isBlank() ? "-" : facilities.trim());

        String imagePath = room.getImagePath();
        room.setImagePath(imagePath == null ? "" : imagePath.trim());

        String roomType = room.getRoomType();
        room.setRoomType(roomType == null || roomType.isBlank() ? "Lain-lain" : roomType.trim());
    }
}
