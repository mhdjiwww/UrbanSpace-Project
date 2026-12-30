package model;

import java.io.Serializable;
import java.sql.Timestamp;

/**
 * Model entitas notifikasi booking (table: booking_notifications).
 */
public class BookingNotification implements Serializable {

    private static final long serialVersionUID = 1L;

    private long id;
    private long userId;
    private Long bookingId;
    private String type; // "info" / "warning" / "success"
    private String title;
    private String description;
    private boolean isRead;
    private Timestamp readAt;
    private Timestamp createdAt;
    private Timestamp updatedAt;

    // Relasi opsional (diisi saat JOIN di DAO)
    private Booking booking;

    public BookingNotification() {
        this.type = "info";
        this.isRead = false;
    }

    public BookingNotification(long userId, Long bookingId, String type, String title, String description) {
        this.userId = userId;
        this.bookingId = bookingId;
        this.type = type;
        this.title = title;
        this.description = description;
        this.isRead = false;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public Long getBookingId() {
        return bookingId;
    }

    public void setBookingId(Long bookingId) {
        this.bookingId = bookingId;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public boolean isRead() {
        return isRead;
    }

    public void setRead(boolean isRead) {
        this.isRead = isRead;
    }

    public Timestamp getReadAt() {
        return readAt;
    }

    public void setReadAt(Timestamp readAt) {
        this.readAt = readAt;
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

    public Booking getBooking() {
        return booking;
    }

    public void setBooking(Booking booking) {
        this.booking = booking;
    }
}
