/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package backend.model;

import java.util.UUID;

public class Lecturer {
    private UUID id;
    private String kode;
    private String name;
    private String telepon;

    public Lecturer() {
    }

    public Lecturer(UUID id, String kode, String name, String telepon) {
        this.id = id;
        this.kode = kode;
        this.name = name;
        this.telepon = telepon;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getKode() {
        return kode;
    }

    public void setKode(String kode) {
        this.kode = kode;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getTelepon() {
        return telepon;
    }

    public void setTelepon(String telepon) {
        this.telepon = telepon;
    }

    @Override
    public String toString() {
        return (kode != null ? kode + " - " : "") + (name != null ? name : "");
    }
}
