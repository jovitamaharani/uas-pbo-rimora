package backend.service;

import backend.model.User;
import backend.repository.CrudRepository;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class UserService {
    private final CrudRepository<User, UUID> userRepository;

    public UserService(CrudRepository<User, UUID> userRepository) {
        this.userRepository = userRepository;
    }

    public List<User> getAllUsers() throws SQLException {
        return userRepository.findAll();
    }

    public Optional<User> getUserById(UUID id) throws SQLException {
        if (id == null) {
            return Optional.empty();
        }
        return userRepository.findById(id);
    }

    public boolean createUser(User user) throws SQLException {
        validateUserForCreate(user);
        normalizeUserFields(user);
        return userRepository.insert(user);
    }

    public boolean updateUser(User user) throws SQLException {
        if (user == null || user.getId() == null) {
            throw new IllegalArgumentException("Data user atau ID user tidak valid.");
        }
        validateUserForUpdate(user);
        normalizeUserFields(user);
        return userRepository.update(user);
    }

    public boolean deleteUser(UUID id) throws SQLException {
        if (id == null) {
            throw new IllegalArgumentException("ID user tidak boleh kosong.");
        }
        return userRepository.delete(id);
    }

    private void validateUserForCreate(User user) {
        validateCommonFields(user);
        if (user.getPassword() == null || user.getPassword().isBlank()) {
            throw new IllegalArgumentException("Password wajib diisi.");
        }
    }

    private void validateUserForUpdate(User user) {
        validateCommonFields(user);
        if (user.getPassword() == null || user.getPassword().isBlank()) {
            throw new IllegalArgumentException("Password tidak boleh kosong saat update.");
        }
    }

    private void validateCommonFields(User user) {
        if (user == null) {
            throw new IllegalArgumentException("Data user tidak boleh kosong.");
        }
        if (user.getName() == null || user.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("Nama user wajib diisi.");
        }
        if (user.getEmail() == null || user.getEmail().trim().isEmpty()) {
            throw new IllegalArgumentException("Email user wajib diisi.");
        }
        if (user.getRoleId() == null) {
            throw new IllegalArgumentException("Role user wajib dipilih.");
        }
    }

    private void normalizeUserFields(User user) {
        user.setName(user.getName().trim());
        user.setEmail(user.getEmail().trim());
        if (user.getTelepon() != null) {
            user.setTelepon(user.getTelepon().trim());
        }
        if (user.getNim() != null) {
            user.setNim(user.getNim().trim());
        }
        if (user.getPhotoPath() != null) {
            user.setPhotoPath(user.getPhotoPath().trim());
        }
    }
}