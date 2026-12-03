/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package backend.model;

import java.util.UUID;

public class Course {
    private UUID id;
    private String kodeMk;
    private String name;

    public Course() {
    }

    public Course(UUID id, String kodeMk, String name) {
        this.id = id;
        this.kodeMk = kodeMk;
        this.name = name;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getKodeMk() {
        return kodeMk;
    }

    public void setKodeMk(String kodeMk) {
        this.kodeMk = kodeMk;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    @Override
    public String toString() {
        return (kodeMk != null ? kodeMk + " - " : "") + (name != null ? name : "");
    }
}
