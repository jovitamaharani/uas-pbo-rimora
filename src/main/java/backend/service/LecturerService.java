/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package backend.service;

import backend.model.Lecturer;
import backend.repository.LecturerRepository;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class LecturerService {
    private final LecturerRepository repository;

    public LecturerService() {
        this.repository = new LecturerRepository();
    }

    public List<Lecturer> getAll() throws SQLException {
        return repository.findAll();
    }

    public Optional<Lecturer> getById(UUID id) throws SQLException {
        return repository.findById(id);
    }

    public boolean create(Lecturer lecturer) throws SQLException {
        validate(lecturer);
        if (repository.findByKode(lecturer.getKode().trim()).isPresent()) {
            throw new IllegalArgumentException("Kode dosen '" + lecturer.getKode() + "' sudah terdaftar.");
        }
        lecturer.setKode(lecturer.getKode().trim());
        lecturer.setName(lecturer.getName().trim());
        lecturer.setTelepon(lecturer.getTelepon().trim());
        return repository.insert(lecturer);
    }

    public boolean update(Lecturer lecturer) throws SQLException {
        if (lecturer.getId() == null) {
            throw new IllegalArgumentException("ID dosen tidak boleh kosong.");
        }
        validate(lecturer);

        Optional<Lecturer> existing = repository.findByKode(lecturer.getKode().trim());
        if (existing.isPresent() && !existing.get().getId().equals(lecturer.getId())) {
            throw new IllegalArgumentException("Kode dosen '" + lecturer.getKode() + "' sudah dipakai dosen lain.");
        }

        lecturer.setKode(lecturer.getKode().trim());
        lecturer.setName(lecturer.getName().trim());
        lecturer.setTelepon(lecturer.getTelepon().trim());
        return repository.update(lecturer);
    }

    public boolean delete(UUID id) throws SQLException {
        if (id == null) {
            throw new IllegalArgumentException("Pilih data dosen yang akan dihapus.");
        }
        return repository.delete(id);
    }

    private void validate(Lecturer lecturer) {
        if (lecturer.getKode() == null || lecturer.getKode().isBlank()) {
            throw new IllegalArgumentException("Kode dosen wajib diisi.");
        }
        if (lecturer.getName() == null || lecturer.getName().isBlank()) {
            throw new IllegalArgumentException("Nama dosen wajib diisi.");
        }
        if (lecturer.getTelepon() == null || lecturer.getTelepon().isBlank()) {
            throw new IllegalArgumentException("Nomor telepon wajib diisi.");
        }
    }
}
