package backend.service;

import backend.model.Role;
import backend.repository.CrudRepository;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class RoleService {
    private final CrudRepository<Role, UUID> roleRepository;

    public RoleService(CrudRepository<Role, UUID> roleRepository) {
        this.roleRepository = roleRepository;
    }

    public List<Role> getAllRoles() throws SQLException {
        return roleRepository.findAll();
    }

    public Optional<Role> getRoleById(UUID id) throws SQLException {
        if (id == null) {
            return Optional.empty();
        }
        return roleRepository.findById(id);
    }

    public boolean createRole(String name) throws SQLException {
        String cleanedName = validateAndNormalizeName(name);

        Role role = new Role();
        role.setName(cleanedName);
        return roleRepository.insert(role);
    }

    public boolean updateRole(UUID id, String name) throws SQLException {
        if (id == null) {
            throw new IllegalArgumentException("ID role tidak boleh kosong.");
        }
        String cleanedName = validateAndNormalizeName(name);

        Role role = new Role();
        role.setId(id);
        role.setName(cleanedName);
        return roleRepository.update(role);
    }

    public boolean deleteRole(UUID id) throws SQLException {
        if (id == null) {
            throw new IllegalArgumentException("ID role tidak boleh kosong.");
        }
        return roleRepository.delete(id);
    }

    private String validateAndNormalizeName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Nama role wajib diisi.");
        }
        return name.trim();
    }
}