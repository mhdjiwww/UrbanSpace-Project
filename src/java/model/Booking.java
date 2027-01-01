package model;

import java.io.Serializable;
import java.sql.Date;
import java.sql.Time;
import java.sql.Timestamp;

/**
 * Model entitas reservasi / transaksi (table: bookings).
 */
public class Booking implements Serializable {

    private static final long serialVersionUID = 1L;
    public static final int POINT_VALUE = 50;
    public static final double CASHBACK_RATE = 0.10;
    
    private long id;
    private String bookingCode;
    private Long userId;
    private long spaceId;
    private String customerName;
    private String customerPhone;
    private String customerEmail;
    private Date bookingDate;
    private Time startTime;
    private Time endTime;
    private int duration;
    private int unitPrice;
    private int totalPrice;
    private int pointsUsed;
    private boolean pointsRefunded;
    private int pointsEarned;
    private String paymentMethod;   // "cash" / "noncash"
    private String paymentProvider;
    private String snapToken;
    private String status;          // "pending_payment", "waiting_verification", "verified", "cancelled"
    private Timestamp expiresAt;
    private Timestamp verifiedAt;
    private Timestamp createdAt;
    private Timestamp updatedAt;

    // Relasi opsional (diisi saat JOIN di DAO)
    private User user;
    private Space space;

    public Booking() {
        this.status = "pending_payment";
    }

    public boolean isPendingPayment() {
        return "pending_payment".equalsIgnoreCase(this.status);
    }

    public boolean isWaitingVerification() {
        return "waiting_verification".equalsIgnoreCase(this.status);
    }

    public boolean isVerified() {
        return "verified".equalsIgnoreCase(this.status);
    }

    public boolean isCancelled() {
        return "cancelled".equalsIgnoreCase(this.status);
    }

    public boolean isExpired() {
        return isPendingPayment()
                && this.expiresAt != null
                && this.expiresAt.getTime() < System.currentTimeMillis();
    }

    /**
     * Menghitung ulang total harga berdasarkan harga satuan, durasi, dan potongan poin.
     */
    public int calculateSubtotal() {
        return Math.max(0, this.unitPrice) * Math.max(0, this.duration);
    }

    public int calculateDiscount() {
        int subtotal = calculateSubtotal();
        int rawDiscount = Math.max(0, this.pointsUsed) * POINT_VALUE;
        return Math.min(rawDiscount, subtotal);
    }

    /**
     * Menghitung ulang total harga berdasarkan harga satuan, durasi, dan potongan poin (1 Poin = Rp50).
     */
    public int calculateTotalPrice() {
        return Math.max(0, calculateSubtotal() - calculateDiscount());
    }

    /**
     * Menghitung estimasi cashback poin 10% dari total pembayaran setelah diskon poin.
     */
    public int calculatePointsEarned() {
        return (int) Math.floor((calculateTotalPrice() * CASHBACK_RATE) / POINT_VALUE);
    }

    /**
     * Label status berbahasa Indonesia untuk ditampilkan di tabel Admin Transaksi.
     */
    public String getStatusLabel() {
        if ("verified".equalsIgnoreCase(this.status)) {
            return "Terverifikasi";
        }
        if ("waiting_verification".equalsIgnoreCase(this.status)) {
            return "Menunggu verifikasi";
        }
        if ("cancelled".equalsIgnoreCase(this.status)) {
            return "Dibatalkan";
        }
        return "Menunggu pembayaran";
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getBookingCode() {
        return bookingCode;
    }

    public void setBookingCode(String bookingCode) {
        this.bookingCode = bookingCode;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public long getSpaceId() {
        return spaceId;
    }

    public void setSpaceId(long spaceId) {
        this.spaceId = spaceId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public String getCustomerPhone() {
        return customerPhone;
    }

    public void setCustomerPhone(String customerPhone) {
        this.customerPhone = customerPhone;
    }

    public String getCustomerEmail() {
        return customerEmail;
    }

    public void setCustomerEmail(String customerEmail) {
        this.customerEmail = customerEmail;
    }

    public Date getBookingDate() {
        return bookingDate;
    }

    public void setBookingDate(Date bookingDate) {
        this.bookingDate = bookingDate;
    }

    public Time getStartTime() {
        return startTime;
    }

    public void setStartTime(Time startTime) {
        this.startTime = startTime;
    }

    public Time getEndTime() {
        return endTime;
    }

    public void setEndTime(Time endTime) {
        this.endTime = endTime;
    }

    public int getDuration() {
        return duration;
    }

    public void setDuration(int duration) {
        this.duration = Math.max(0, duration);
    }

    public int getUnitPrice() {
        return unitPrice;
    }

    public void setUnitPrice(int unitPrice) {
        this.unitPrice = Math.max(0, unitPrice);
    }

    public int getTotalPrice() {
        return totalPrice;
    }

    public void setTotalPrice(int totalPrice) {
        this.totalPrice = Math.max(0, totalPrice);
    }

    public int getPointsUsed() {
        return pointsUsed;
    }

    public void setPointsUsed(int pointsUsed) {
        this.pointsUsed = Math.max(0, pointsUsed);
    }

    public boolean isPointsRefunded() {
        return pointsRefunded;
    }

    public void setPointsRefunded(boolean pointsRefunded) {
        this.pointsRefunded = pointsRefunded;
    }

    public int getPointsEarned() {
        return pointsEarned;
    }

    public void setPointsEarned(int pointsEarned) {
        this.pointsEarned = Math.max(0, pointsEarned);
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public String getPaymentProvider() {
        return paymentProvider;
    }

    public void setPaymentProvider(String paymentProvider) {
        this.paymentProvider = paymentProvider;
    }

    public String getSnapToken() {
        return snapToken;
    }

    public void setSnapToken(String snapToken) {
        this.snapToken = snapToken;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Timestamp getExpiresAt() {
        return expiresAt;
    }

    public void setExpiresAt(Timestamp expiresAt) {
        this.expiresAt = expiresAt;
    }

    public Timestamp getVerifiedAt() {
        return verifiedAt;
    }

    public void setVerifiedAt(Timestamp verifiedAt) {
        this.verifiedAt = verifiedAt;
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

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public Space getSpace() {
        return space;
    }

    public void setSpace(Space space) {
        this.space = space;
    }
}
