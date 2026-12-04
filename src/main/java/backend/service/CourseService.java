/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package backend.service;

import backend.model.Course;
import backend.repository.CourseRepository;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class CourseService {
    private final CourseRepository repository;

    public CourseService() {
        this.repository = new CourseRepository();
    }

    public List<Course> getAll() throws SQLException {
        return repository.findAll();
    }

    public Optional<Course> getById(UUID id) throws SQLException {
        return repository.findById(id);
    }

    public boolean create(Course course) throws SQLException {
        validate(course);
        if (repository.findByKodeMk(course.getKodeMk().trim()).isPresent()) {
            throw new IllegalArgumentException("Kode mata kuliah '" + course.getKodeMk() + "' sudah terdaftar.");
        }
        course.setKodeMk(course.getKodeMk().trim());
        course.setName(course.getName().trim());
        return repository.insert(course);
    }

    public boolean update(Course course) throws SQLException {
        if (course.getId() == null) {
            throw new IllegalArgumentException("ID mata kuliah tidak boleh kosong.");
        }
        validate(course);

        Optional<Course> existing = repository.findByKodeMk(course.getKodeMk().trim());
        if (existing.isPresent() && !existing.get().getId().equals(course.getId())) {
            throw new IllegalArgumentException("Kode mata kuliah '" + course.getKodeMk() + "' sudah dipakai mata kuliah lain.");
        }

        course.setKodeMk(course.getKodeMk().trim());
        course.setName(course.getName().trim());
        return repository.update(course);
    }

    public boolean delete(UUID id) throws SQLException {
        if (id == null) {
            throw new IllegalArgumentException("Pilih mata kuliah yang akan dihapus.");
        }
        return repository.delete(id);
    }

    private void validate(Course course) {
        if (course.getKodeMk() == null || course.getKodeMk().isBlank()) {
            throw new IllegalArgumentException("Kode mata kuliah wajib diisi.");
        }
        if (course.getName() == null || course.getName().isBlank()) {
            throw new IllegalArgumentException("Nama mata kuliah wajib diisi.");
        }
    }
}
