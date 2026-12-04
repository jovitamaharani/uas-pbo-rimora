package backend.service;

import backend.model.OccupancyLog;
import backend.repository.OccupancyLogRepository;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class OccupancyLogService {
    private final OccupancyLogRepository repository;

    public OccupancyLogService() {
        this.repository = new OccupancyLogRepository();
    }

    public List<OccupancyLog> getAll() throws SQLException {
        return repository.findAll();
    }

    public Optional<OccupancyLog> getById(UUID id) throws SQLException {
        if (id == null) {
            return Optional.empty();
        }
        return repository.findById(id);
    }

    public List<OccupancyLog> search(String keyword, String roomName, String status, String usageDate) throws SQLException {
        return repository.search(keyword, roomName, status, usageDate);
    }

    public List<String> getRoomNames() throws SQLException {
        return repository.findRoomNames();
    }

    public List<String> getUsageDates() throws SQLException {
        return repository.findUsageDates();
    }
}
