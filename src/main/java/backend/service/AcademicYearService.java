/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package backend.service;

import backend.model.AcademicYear;
import backend.repository.AcademicYearRepository;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class AcademicYearService {
    private final AcademicYearRepository repository;

    public AcademicYearService() {
        this.repository = new AcademicYearRepository();
    }

    public List<AcademicYear> getAll() throws SQLException {
        return repository.findAll();
    }

    public Optional<AcademicYear> getById(UUID id) throws SQLException {
        return repository.findById(id);
    }

    public boolean create(AcademicYear ay) throws SQLException {
        validate(ay);
        ay.setName(ay.getName().trim());
        if (ay.isActive()) {
            repository.deactivateAll();
        }
        return repository.insert(ay);
    }

    public boolean update(AcademicYear ay) throws SQLException {
        if (ay.getId() == null) {
            throw new IllegalArgumentException("ID tahun akademik tidak boleh kosong.");
        }
        validate(ay);
        ay.setName(ay.getName().trim());
        if (ay.isActive()) {
            repository.deactivateAll();
        }
        return repository.update(ay);
    }

    public boolean delete(UUID id) throws SQLException {
        if (id == null) {
            throw new IllegalArgumentException("Pilih tahun akademik yang akan dihapus.");
        }
        return repository.delete(id);
    }

    private void validate(AcademicYear ay) {
        if (ay.getName() == null || ay.getName().isBlank()) {
            throw new IllegalArgumentException("Nama tahun akademik wajib diisi (contoh: 2026/2027).");
        }
    }
}
