/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package backend.model;

/**
 *
 * @author Dapaa
 */
import java.util.UUID;

public class ScheduleOption {

    private UUID id;
    private String course;
    private String studentClass;
    private String lecturer;
    private int dayOfWeek;
    private String startTime;
    private String endTime;
    private String semester;

    public ScheduleOption(UUID id, String course,
            String studentClass, String lecturer,
            int dayOfWeek, String startTime,
            String endTime, String semester) {

        this.id = id;
        this.course = course;
        this.studentClass = studentClass;
        this.lecturer = lecturer;
        this.dayOfWeek = dayOfWeek;
        this.startTime = startTime;
        this.endTime = endTime;
        this.semester = semester;
    }

    public UUID getId() {
        return id;
    }

    @Override
    public String toString() {
        return course + " | " + studentClass
                + " | " + lecturer
                + " | Hari ke-" + dayOfWeek
                + " | " + startTime + " - " + endTime;
    }
}