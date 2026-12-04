/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package backend.model;

/**
 *
 * @author Dapaa
 */
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.LocalDateTime;
import java.util.UUID;

public class Report {

    private UUID id;
    private UUID scheduleId;
    private UUID userId;
    private UUID activityTypeId;

    private String mode;
    private String description;
    private LocalDate reportDate;
    private LocalTime lecturerEnter;
    private LocalTime lecturerLeave;
    private LocalTime studentLeaving;
    private LocalDateTime createdAt;

    private Integer studentAttendance;
    private String lecturerAttendance;

    // Display fields from vw_reports
    private String activityType;
    private String course;
    private String lecturer;
    private String classroom;
    private String room;
    private String reportedBy;
    private Integer lecturerLateMinutes;

    public Report() {
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public UUID getScheduleId() {
        return scheduleId;
    }

    public void setScheduleId(UUID scheduleId) {
        this.scheduleId = scheduleId;
    }

    public UUID getUserId() {
        return userId;
    }

    public void setUserId(UUID userId) {
        this.userId = userId;
    }

    public UUID getActivityTypeId() {
        return activityTypeId;
    }

    public void setActivityTypeId(UUID activityTypeId) {
        this.activityTypeId = activityTypeId;
    }

    public String getMode() {
        return mode;
    }

    public void setMode(String mode) {
        this.mode = mode;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public LocalDate getReportDate() {
        return reportDate;
    }

    public void setReportDate(LocalDate reportDate) {
        this.reportDate = reportDate;
    }

    public LocalTime getLecturerEnter() {
        return lecturerEnter;
    }

    public void setLecturerEnter(LocalTime lecturerEnter) {
        this.lecturerEnter = lecturerEnter;
    }

    public LocalTime getLecturerLeave() {
        return lecturerLeave;
    }

    public void setLecturerLeave(LocalTime lecturerLeave) {
        this.lecturerLeave = lecturerLeave;
    }

    public LocalTime getStudentLeaving() {
        return studentLeaving;
    }

    public void setStudentLeaving(LocalTime studentLeaving) {
        this.studentLeaving = studentLeaving;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public Integer getStudentAttendance() {
        return studentAttendance;
    }

    public void setStudentAttendance(Integer studentAttendance) {
        this.studentAttendance = studentAttendance;
    }

    public String getLecturerAttendance() {
        return lecturerAttendance;
    }

    public void setLecturerAttendance(String lecturerAttendance) {
        this.lecturerAttendance = lecturerAttendance;
    }

    public String getActivityType() {
        return activityType;
    }

    public void setActivityType(String activityType) {
        this.activityType = activityType;
    }

    public String getCourse() {
        return course;
    }

    public void setCourse(String course) {
        this.course = course;
    }

    public String getLecturer() {
        return lecturer;
    }

    public void setLecturer(String lecturer) {
        this.lecturer = lecturer;
    }

    public String getClassroom() {
        return classroom;
    }

    public void setClassroom(String classroom) {
        this.classroom = classroom;
    }

    public String getRoom() {
        return room;
    }

    public void setRoom(String room) {
        this.room = room;
    }

    public String getReportedBy() {
        return reportedBy;
    }

    public void setReportedBy(String reportedBy) {
        this.reportedBy = reportedBy;
    }

    public Integer getLecturerLateMinutes() {
        return lecturerLateMinutes;
    }

    public void setLecturerLateMinutes(Integer lecturerLateMinutes) {
        this.lecturerLateMinutes = lecturerLateMinutes;
    }
}