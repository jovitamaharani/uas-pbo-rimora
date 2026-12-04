package backend.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

public class OccupancyLog {
    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HH.mm");

    private UUID id;
    private UUID roomId;
    private UUID userId;
    private UUID scheduleId;
    private UUID bookingId;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private LocalDateTime createdAt;

    // Display fields from vw_occupancy_logs
    private String roomName;
    private String userName;
    private String classroom;
    private String course;
    private String purpose;
    private LocalDate usageDate;
    private LocalDateTime displayStartTime;
    private LocalDateTime displayEndTime;
    private boolean ongoing;

    public OccupancyLog() {
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public UUID getRoomId() {
        return roomId;
    }

    public void setRoomId(UUID roomId) {
        this.roomId = roomId;
    }

    public UUID getUserId() {
        return userId;
    }

    public void setUserId(UUID userId) {
        this.userId = userId;
    }

    public UUID getScheduleId() {
        return scheduleId;
    }

    public void setScheduleId(UUID scheduleId) {
        this.scheduleId = scheduleId;
    }

    public UUID getBookingId() {
        return bookingId;
    }

    public void setBookingId(UUID bookingId) {
        this.bookingId = bookingId;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalDateTime startTime) {
        this.startTime = startTime;
    }

    public LocalDateTime getEndTime() {
        return endTime;
    }

    public void setEndTime(LocalDateTime endTime) {
        this.endTime = endTime;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public String getRoomName() {
        return roomName;
    }

    public void setRoomName(String roomName) {
        this.roomName = roomName;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getClassroom() {
        return classroom;
    }

    public void setClassroom(String classroom) {
        this.classroom = classroom;
    }

    public String getCourse() {
        return course;
    }

    public void setCourse(String course) {
        this.course = course;
    }

    public String getPurpose() {
        return purpose;
    }

    public void setPurpose(String purpose) {
        this.purpose = purpose;
    }

    public LocalDate getUsageDate() {
        return usageDate;
    }

    public void setUsageDate(LocalDate usageDate) {
        this.usageDate = usageDate;
    }

    public String getTanggalDipinjam() {
        if (usageDate != null) {
            return usageDate.toString();
        }
        return startTime != null ? startTime.toLocalDate().toString() : "-";
    }

    public LocalDateTime getDisplayStartTime() {
        return displayStartTime;
    }

    public void setDisplayStartTime(LocalDateTime displayStartTime) {
        this.displayStartTime = displayStartTime;
    }

    public LocalDateTime getDisplayEndTime() {
        return displayEndTime;
    }

    public void setDisplayEndTime(LocalDateTime displayEndTime) {
        this.displayEndTime = displayEndTime;
    }

    public boolean isOngoing() {
        return ongoing;
    }

    public void setOngoing(boolean ongoing) {
        this.ongoing = ongoing;
    }

    public String getWaktuPengajuan() {
        LocalDateTime st = displayStartTime != null ? displayStartTime : startTime;
        LocalDateTime et = displayEndTime != null ? displayEndTime : endTime;
        if (st == null) {
            return "-";
        }
        String start = st.format(TIME_FMT);
        String end = et != null ? et.format(TIME_FMT) : "Sekarang";
        return start + " - " + end;
    }

    public String getPeminjam() {
        if (classroom != null && !classroom.isBlank()) {
            return classroom;
        }
        return userName != null ? userName : "-";
    }

    public String getDetailPeminjaman() {
        if (scheduleId != null && course != null && !course.isBlank()) {
            return "Matkul " + course;
        }
        if (purpose != null && !purpose.isBlank()) {
            return purpose;
        }
        return "-";
    }

    public String getStatusDisplay() {
        return ongoing ? "Terpakai" : "Selesai";
    }
}
