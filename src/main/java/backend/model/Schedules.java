package backend.model;

import java.time.LocalDateTime;
import java.util.UUID;

public class Schedules {
    private UUID id;
    private UUID room_id;
    private UUID student_class_id;
    private UUID lecturer_id;
    private UUID course_id;
    private int days_of_week;
    private LocalDateTime start_time;
    private LocalDateTime end_time;
    private String semester;

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public UUID getRoom_id() {
        return room_id;
    }

    public void setRoom_id(UUID room_id) {
        this.room_id = room_id;
    }

    public UUID getStudent_class_id() {
        return student_class_id;
    }

    public void setStudent_class_id(UUID student_class_id) {
        this.student_class_id = student_class_id;
    }

    public UUID getLecturer_id() {
        return lecturer_id;
    }

    public void setLecturer_id(UUID lecturer_id) {
        this.lecturer_id = lecturer_id;
    }

    public UUID getCourse_id() {
        return course_id;
    }

    public void setCourse_id(UUID course_id) {
        this.course_id = course_id;
    }

    public int getDays_of_week() {
        return days_of_week;
    }

    public void setDays_of_week(int days_of_week) {
        this.days_of_week = days_of_week;
    }

    public LocalDateTime getStart_time() {
        return start_time;
    }

    public void setStart_time(LocalDateTime start_time) {
        this.start_time = start_time;
    }

    public LocalDateTime getEnd_time() {
        return end_time;
    }

    public void setEnd_time(LocalDateTime end_time) {
        this.end_time = end_time;
    }

    public String getSemester() {
        return semester;
    }

    public void setSemester(String semester) {
        this.semester = semester;
    }
}
