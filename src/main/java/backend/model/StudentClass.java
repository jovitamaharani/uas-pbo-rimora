package backend.model;

import java.util.UUID;

public class StudentClass {
    private UUID id;
    private UUID academic_year_id;
    private String name;

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public UUID getAcademic_year_id() {
        return academic_year_id;
    }

    public void setAcademic_year_id(UUID academic_year_id) {
        this.academic_year_id = academic_year_id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
