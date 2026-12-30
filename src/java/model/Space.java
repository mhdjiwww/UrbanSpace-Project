package model;

import java.io.Serializable;
import java.sql.Timestamp;

/**
 * Model entitas ruangan / meja (table: spaces).
 */
public class Space implements Serializable {

    private static final long serialVersionUID = 1L;

    private long id;
    private String unitId;     // "1".."85", "MR-1".."MR-3"
    private String code;       // "M-01".."M-85", "MR-1".."MR-3"
    private String name;
    private String category;   // "Individual Desk" / "Meeting Room"
    private String floor;      // "Lantai 1 - Non-Smoking", dll.
    private int price;
    private String status;     // "available" / "occupied" / "maintenance"
    private String facilities;
    private Timestamp createdAt;
    private Timestamp updatedAt;

    public Space() {
        this.status = "available";
    }

    public Space(long id, String unitId, String code, String name, String category,
                 String floor, int price, String status, String facilities) {
        this.id = id;
        this.unitId = unitId;
        this.code = code;
        this.name = name;
        this.category = category;
        this.floor = floor;
        this.price = price;
        this.status = status;
        this.facilities = facilities;
    }

    public boolean isAvailable() {
        return "available".equalsIgnoreCase(this.status);
    }

    public boolean isOccupied() {
        return "occupied".equalsIgnoreCase(this.status);
    }

    public boolean isMaintenance() {
        return "maintenance".equalsIgnoreCase(this.status);
    }

    public boolean isMeetingRoom() {
        return "Meeting Room".equalsIgnoreCase(this.category);
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getUnitId() {
        return unitId;
    }

    public void setUnitId(String unitId) {
        this.unitId = unitId;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getFloor() {
        return floor;
    }

    public void setFloor(String floor) {
        this.floor = floor;
    }

    public int getPrice() {
        return price;
    }

    public void setPrice(int price) {
        this.price = Math.max(0, price);
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getFacilities() {
        return facilities;
    }

    public void setFacilities(String facilities) {
        this.facilities = facilities;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    public Timestamp getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Timestamp updatedAt) {
        this.updatedAt = updatedAt;
    }
}
