package backend.model;

import java.util.UUID;

public class Room {
    public static final String[] ROOM_TYPES = {
        "Ruang Teori",
        "Laboratorium",
        "Auditorium",
        "Lain-lain"
    };

    private UUID id;
    private String name;
    private String building;
    private int floor;
    private int capacity;
    private int chairs;
    private int tables;
    private String facilities;
    private boolean isActive = true;
    private String imagePath;
    private String roomType = "Lain-lain";
    private String status;

    public Room() {
    }

    public Room(UUID id, String name, String building, int floor, int capacity,
                int chairs, int tables, String facilities, boolean isActive,
                String imagePath, String roomType) {
        this.id = id;
        this.name = name;
        this.building = building;
        this.floor = floor;
        this.capacity = capacity;
        this.chairs = chairs;
        this.tables = tables;
        this.facilities = facilities;
        this.isActive = isActive;
        this.imagePath = imagePath;
        this.roomType = roomType;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getBuilding() {
        return building;
    }

    public void setBuilding(String building) {
        this.building = building;
    }

    public int getFloor() {
        return floor;
    }

    public void setFloor(int floor) {
        this.floor = floor;
    }

    public int getCapacity() {
        return capacity;
    }

    public void setCapacity(int capacity) {
        this.capacity = capacity;
    }

    public int getChairs() {
        return chairs;
    }

    public void setChairs(int chairs) {
        this.chairs = chairs;
    }

    public int getTables() {
        return tables;
    }

    public void setTables(int tables) {
        this.tables = tables;
    }

    public String getFacilities() {
        return facilities;
    }

    public void setFacilities(String facilities) {
        this.facilities = facilities;
    }

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean active) {
        isActive = active;
    }

    public String getImagePath() {
        return imagePath;
    }

    public void setImagePath(String imagePath) {
        this.imagePath = imagePath;
    }

    public String getRoomType() {
        return roomType;
    }

    public void setRoomType(String roomType) {
        this.roomType = roomType;
    }

    public String getStatus() {
        if (status != null && !status.isBlank()) {
            return status;
        }
        return isActive ? "kosong" : "nonaktif";
    }

    public void setStatus(String status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return name != null ? name : "";
    }
}
