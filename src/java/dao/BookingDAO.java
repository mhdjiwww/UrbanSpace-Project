/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dao;

import config.DBConnection;
import java.security.SecureRandom;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Time;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import model.Booking;
import model.Space;

/**
 * Data Access Object (DAO) untuk transaksi reservasi, tukar poin,
 * verifikasi anti-bentrok, pembatalan, monitoring unit, dan export CSV.
 */
public class BookingDAO {

    private static final String CODE_CHARS = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    private static final SecureRandom RANDOM = new SecureRandom();

    /**
     * Hasil pembuatan booking baru (berisi booking tersimpan & sisa poin terbaru user).
     */
    public static class BookingCreateResult {
        public final Booking booking;
        public final int remainingPoints;

        public BookingCreateResult(Booking booking, int remainingPoints) {
            this.booking = booking;
            this.remainingPoints = remainingPoints;
        }
    }

    /**
     * Item baris tabel Admin Transaksi beserta flag bentrok dengan booking verified.
     */
    public static class AdminBookingItem {
        public final Booking booking;
        public final boolean hasVerifiedConflict;

        public AdminBookingItem(Booking booking, boolean hasVerifiedConflict) {
            this.booking = booking;
            this.hasVerifiedConflict = hasVerifiedConflict;
        }
    }

    /**
     * Hasil pagination tabel Admin Transaksi.
     */
    public static class PaginatedBookings {
        public final List<AdminBookingItem> items;
        public final int currentPage;
        public final int lastPage;
        public final int perPage;
        public final int total;
        public final int from;
        public final int to;

        public PaginatedBookings(List<AdminBookingItem> items, int currentPage, int lastPage,
                                 int perPage, int total, int from, int to) {
            this.items = items;
            this.currentPage = currentPage;
            this.lastPage = lastPage;
            this.perPage = perPage;
            this.total = total;
            this.from = from;
            this.to = to;
        }
    }

    /**
     * Mengambil saldo poin terbaru milik user dari tabel users.
     */
    public int getUserPoints(long userId) throws SQLException {
        String sql = "SELECT points FROM users WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Math.max(0, rs.getInt("points")) : 0;
            }
        }
    }

    /**
     * Menyimpan reservasi baru + memotong poin + membuat notifikasi awal
     * dalam satu transaksi JDBC (anti double-booking & aman terhadap race condition).
     */
    public BookingCreateResult createBookingWithPoints(
            Booking booking,
            String requestedUnitId,
            String spaceType,
            int requestedPoints) throws SQLException {

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                // 1. Tentukan unit ruangan (pilih spesifik atau auto-assign unit kosong)
                Space chosenSpace;
                if (requestedUnitId != null && !requestedUnitId.trim().isEmpty()) {
                    chosenSpace = findSpaceByUnitId(conn, requestedUnitId.trim());
                    if (chosenSpace == null) {
                        throw new IllegalStateException("Unit ruangan yang dipilih tidak ditemukan.");
                    }
                    if (!chosenSpace.isAvailable()) {
                        throw new IllegalStateException(
                                "Unit " + chosenSpace.getCode() + " sedang tidak tersedia (" + chosenSpace.getStatus() + ").");
                    }
                    if (hasOverlappingActiveBooking(conn, chosenSpace.getId(),
                            booking.getBookingDate(), booking.getStartTime(), booking.getEndTime(), null)) {
                        throw new IllegalStateException(
                                "Jadwal pada unit " + chosenSpace.getCode() + " sudah dipesan. Silakan pilih meja atau jam lain.");
                    }
                } else {
                    String targetCategory = "meeting".equalsIgnoreCase(spaceType)
                            ? "Meeting Room"
                            : "Individual Desk";
                    chosenSpace = findFirstAvailableSpace(conn, targetCategory,
                            booking.getBookingDate(), booking.getStartTime(), booking.getEndTime());
                    if (chosenSpace == null) {
                        throw new IllegalStateException(
                                "Maaf, tidak ada unit " + targetCategory + " yang kosong pada jadwal tersebut.");
                    }
                }

                // 2. Kunci saldo poin user & hitung diskon/total/cashback secara akurat di server
                int currentPoints = 0;
                if (booking.getUserId() != null) {
                    currentPoints = lockAndGetUserPoints(conn, booking.getUserId());
                }

                booking.setSpaceId(chosenSpace.getId());
                booking.setSpace(chosenSpace);
                booking.setUnitPrice(chosenSpace.getPrice());

                int subtotal = booking.calculateSubtotal();
                int maxPointsBySubtotal = subtotal / Booking.POINT_VALUE;
                int actualPointsUsed = Math.min(Math.max(0, requestedPoints),
                        Math.min(currentPoints, maxPointsBySubtotal));

                booking.setPointsUsed(actualPointsUsed);
                booking.setTotalPrice(booking.calculateTotalPrice());
                booking.setPointsEarned(booking.calculatePointsEarned());
                booking.setPointsRefunded(false);
                booking.setBookingCode(generateUniqueBookingCode(conn, booking.getBookingDate()));

                // Batas waktu pembayaran 2 jam dari sekarang
                booking.setExpiresAt(new Timestamp(System.currentTimeMillis() + (2L * 60 * 60 * 1000)));

                // 3. Potong saldo poin user jika menggunakan poin
                int remainingPoints = currentPoints;
                if (booking.getUserId() != null && actualPointsUsed > 0) {
                    remainingPoints = currentPoints - actualPointsUsed;
                    updateUserPoints(conn, booking.getUserId(), remainingPoints);
                }

                // 4. Insert ke tabel bookings
                String insertSql = "INSERT INTO bookings ("
                        + "booking_code, user_id, space_id, customer_name, customer_phone, customer_email, "
                        + "booking_date, start_time, end_time, duration, unit_price, total_price, "
                        + "points_used, points_refunded, points_earned, payment_method, payment_provider, "
                        + "snap_token, status, expires_at, created_at, updated_at"
                        + ") VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, NOW(), NOW())";

                long bookingId;
                try (PreparedStatement ps = conn.prepareStatement(insertSql, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, booking.getBookingCode());
                    if (booking.getUserId() != null) {
                        ps.setLong(2, booking.getUserId());
                    } else {
                        ps.setNull(2, java.sql.Types.BIGINT);
                    }
                    ps.setLong(3, booking.getSpaceId());
                    ps.setString(4, booking.getCustomerName());
                    ps.setString(5, booking.getCustomerPhone());
                    ps.setString(6, booking.getCustomerEmail());
                    ps.setDate(7, booking.getBookingDate());
                    ps.setTime(8, booking.getStartTime());
                    ps.setTime(9, booking.getEndTime());
                    ps.setInt(10, booking.getDuration());
                    ps.setInt(11, booking.getUnitPrice());
                    ps.setInt(12, booking.getTotalPrice());
                    ps.setInt(13, booking.getPointsUsed());
                    ps.setBoolean(14, false);
                    ps.setInt(15, booking.getPointsEarned());
                    ps.setString(16, booking.getPaymentMethod());
                    ps.setString(17, booking.getPaymentProvider());
                    ps.setString(18, booking.getSnapToken());
                    ps.setString(19, booking.getStatus());
                    ps.setTimestamp(20, booking.getExpiresAt());
                    ps.executeUpdate();

                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (!keys.next()) {
                            throw new SQLException("Gagal mendapatkan ID booking baru.");
                        }
                        bookingId = keys.getLong(1);
                        booking.setId(bookingId);
                    }
                }

                // 5. Buat notifikasi awal "Menunggu Pembayaran"
                if (booking.getUserId() != null) {
                    String desc = "Reservasi " + booking.getBookingCode() + " untuk "
                            + chosenSpace.getName() + " (" + chosenSpace.getCode() + ") pada "
                            + booking.getBookingDate() + " pukul "
                            + formatHHMM(booking.getStartTime()) + "-" + formatHHMM(booking.getEndTime())
                            + " WIB telah dibuat. Silakan selesaikan pembayaran sebesar Rp"
                            + String.format("%,d", booking.getTotalPrice()).replace(',', '.') + ".";
                    insertNotification(conn, booking.getUserId(), bookingId, "info",
                            "Menunggu Pembayaran", desc);
                }

                conn.commit();
                return new BookingCreateResult(booking, remainingPoints);

            } catch (SQLException | RuntimeException ex) {
                conn.rollback();
                throw ex;
            }
        }
    }

    /**
     * Memproses konfirmasi pembayaran non-cash dari pelanggan:
     * pending_payment -> waiting_verification + notifikasi.
     */
    public Booking markNonCashWaitingVerification(String bookingCode, long userId) throws SQLException {
        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                Booking booking = findBookingByCodeForUpdate(conn, bookingCode);
                if (booking == null) {
                    throw new IllegalStateException("Transaksi tidak ditemukan.");
                }
                if (booking.getUserId() == null || booking.getUserId() != userId) {
                    throw new IllegalStateException("Anda tidak memiliki akses ke transaksi ini.");
                }
                if (booking.isVerified() || booking.isWaitingVerification()) {
                    conn.commit();
                    return booking;
                }
                if (booking.isCancelled()) {
                    throw new IllegalStateException("Transaksi ini sudah dibatalkan.");
                }
                if (!"noncash".equalsIgnoreCase(booking.getPaymentMethod())) {
                    throw new IllegalStateException("Pembayaran tunai (Cash) diverifikasi langsung oleh staf di lokasi.");
                }

                String updateSql = "UPDATE bookings SET status = 'waiting_verification', updated_at = NOW() WHERE id = ?";
                try (PreparedStatement ps = conn.prepareStatement(updateSql)) {
                    ps.setLong(1, booking.getId());
                    ps.executeUpdate();
                }
                booking.setStatus("waiting_verification");

                String desc = "Konfirmasi pembayaran non-cash untuk " + booking.getBookingCode()
                        + " telah diterima dan sedang menunggu verifikasi oleh admin.";
                insertNotification(conn, userId, booking.getId(), "info",
                        "Menunggu Verifikasi Admin", desc);

                conn.commit();
                return booking;
            } catch (SQLException | RuntimeException ex) {
                conn.rollback();
                throw ex;
            }
        }
    }

    /**
     * Menghitung statistik ringkasan transaksi untuk halaman /admin/transaksi.
     */
    public Map<String, Object> getAdminSummary() throws SQLException {
        String sql = "SELECT "
                + "COUNT(*) AS total_transactions, "
                + "SUM(CASE WHEN status IN ('pending_payment', 'waiting_verification') THEN 1 ELSE 0 END) AS pending_transactions, "
                + "SUM(CASE WHEN status = 'verified' THEN 1 ELSE 0 END) AS verified_transactions, "
                + "COALESCE(SUM(CASE WHEN status = 'verified' THEN total_price ELSE 0 END), 0) AS verified_revenue, "
                + "SUM(CASE WHEN payment_method = 'cash' THEN 1 ELSE 0 END) AS cash_count, "
                + "COALESCE(SUM(CASE WHEN payment_method = 'cash' AND status = 'verified' THEN total_price ELSE 0 END), 0) AS cash_revenue, "
                + "SUM(CASE WHEN payment_method = 'noncash' THEN 1 ELSE 0 END) AS noncash_count, "
                + "COALESCE(SUM(CASE WHEN payment_method = 'noncash' AND status = 'verified' THEN total_price ELSE 0 END), 0) AS noncash_revenue "
                + "FROM bookings";

        Map<String, Object> summary = new HashMap<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                summary.put("total_transactions", rs.getInt("total_transactions"));
                summary.put("pending_transactions", rs.getInt("pending_transactions"));
                summary.put("verified_transactions", rs.getInt("verified_transactions"));
                summary.put("verified_revenue", rs.getLong("verified_revenue"));
                summary.put("cash_count", rs.getInt("cash_count"));
                summary.put("cash_revenue", rs.getLong("cash_revenue"));
                summary.put("noncash_count", rs.getInt("noncash_count"));
                summary.put("noncash_revenue", rs.getLong("noncash_revenue"));
            }
        }
        return summary;
    }

    /**
     * Mengambil daftar transaksi terpaginasi dengan filter status dan pencarian.
     */
    public PaginatedBookings findPaginated(int page, int perPage, String statusFilter, String search)
            throws SQLException {

        StringBuilder where = new StringBuilder(" WHERE 1=1 ");
        List<Object> params = new ArrayList<>();

        if (statusFilter != null && !statusFilter.trim().isEmpty() && !"all".equalsIgnoreCase(statusFilter)) {
            where.append(" AND b.status = ? ");
            params.add(statusFilter.trim().toLowerCase());
        }
        if (search != null && !search.trim().isEmpty()) {
            where.append(" AND (b.booking_code LIKE ? OR b.customer_name LIKE ? OR b.customer_email LIKE ? "
                    + "OR s.name LIKE ? OR s.code LIKE ?) ");
            String kw = "%" + search.trim() + "%";
            params.add(kw);
            params.add(kw);
            params.add(kw);
            params.add(kw);
            params.add(kw);
        }

        try (Connection conn = DBConnection.getConnection()) {
            // 1. Hitung total baris
            int total = 0;
            String countSql = "SELECT COUNT(*) FROM bookings b JOIN spaces s ON s.id = b.space_id " + where;
            try (PreparedStatement ps = conn.prepareStatement(countSql)) {
                bindParams(ps, params);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        total = rs.getInt(1);
                    }
                }
            }

            int safePerPage = Math.max(1, perPage);
            int lastPage = Math.max(1, (int) Math.ceil((double) total / safePerPage));
            int currentPage = Math.min(Math.max(1, page), lastPage);
            int offset = (currentPage - 1) * safePerPage;

            // 2. Ambil data halaman aktif + cek bentrok dengan booking verified
            String dataSql = "SELECT b.*, "
                    + "s.unit_id AS s_unit_id, s.code AS s_code, s.name AS s_name, "
                    + "s.category AS s_category, s.floor AS s_floor, s.price AS s_price, s.status AS s_status, "
                    + "EXISTS ("
                    + "  SELECT 1 FROM bookings v "
                    + "  WHERE v.space_id = b.space_id "
                    + "    AND v.booking_date = b.booking_date "
                    + "    AND v.status = 'verified' "
                    + "    AND v.id <> b.id "
                    + "    AND v.start_time < b.end_time "
                    + "    AND v.end_time > b.start_time"
                    + ") AS has_verified_conflict "
                    + "FROM bookings b "
                    + "JOIN spaces s ON s.id = b.space_id "
                    + where
                    + "ORDER BY b.created_at DESC, b.id DESC "
                    + "LIMIT ? OFFSET ?";

            List<AdminBookingItem> items = new ArrayList<>();
            try (PreparedStatement ps = conn.prepareStatement(dataSql)) {
                int idx = bindParams(ps, params);
                ps.setInt(idx++, safePerPage);
                ps.setInt(idx, offset);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        Booking b = mapBookingWithSpace(rs);
                        boolean conflict = !b.isVerified() && !b.isCancelled()
                                && rs.getBoolean("has_verified_conflict");
                        items.add(new AdminBookingItem(b, conflict));
                    }
                }
            }

            int from = total == 0 ? 0 : offset + 1;
            int to = total == 0 ? 0 : offset + items.size();
            return new PaginatedBookings(items, currentPage, lastPage, safePerPage, total, from, to);
        }
    }

    /**
     * Mengambil semua booking non-cancelled pada tanggal tertentu untuk tabel Monitoring 88 Unit.
     */
    public List<Booking> findMonitoringBookingsByDate(String dateStr) throws SQLException {
        List<Booking> list = new ArrayList<>();
        String sql = "SELECT b.*, s.unit_id AS s_unit_id, s.code AS s_code, s.name AS s_name, "
                + "s.category AS s_category, s.floor AS s_floor, s.price AS s_price, s.status AS s_status "
                + "FROM bookings b "
                + "JOIN spaces s ON s.id = b.space_id "
                + "WHERE b.booking_date = ? AND b.status <> 'cancelled' "
                + "ORDER BY b.start_time ASC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(dateStr));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapBookingWithSpace(rs));
                }
            }
        }
        return list;
    }

    /**
     * Mengambil seluruh transaksi urut terbaru untuk Export CSV Admin.
     */
    public List<Booking> findAllForExport() throws SQLException {
        List<Booking> list = new ArrayList<>();
        String sql = "SELECT b.*, s.unit_id AS s_unit_id, s.code AS s_code, s.name AS s_name, "
                + "s.category AS s_category, s.floor AS s_floor, s.price AS s_price, s.status AS s_status "
                + "FROM bookings b "
                + "JOIN spaces s ON s.id = b.space_id "
                + "ORDER BY b.created_at DESC, b.id DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapBookingWithSpace(rs));
            }
        }
        return list;
    }

    /**
     * Verifikasi pembayaran oleh Admin (anti-bentrok):
     * - Cek apakah sudah ada booking verified lain yang bentrok.
     * - Ubah status menjadi verified & isi verified_at.
     * - Otomatis batalkan pesanan pending lain yang bentrok (+ refund poinnya secara idempoten).
     * - Cairkan cashback poin 10% (points_earned) ke akun user.
     * - Kirim notifikasi "Pembayaran Terverifikasi".
     */
    public Booking verifyBooking(long bookingId) throws SQLException {
        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                Booking target = findBookingByIdForUpdate(conn, bookingId);
                if (target == null) {
                    throw new IllegalStateException("Transaksi tidak ditemukan.");
                }
                if (target.isVerified()) {
                    throw new IllegalStateException("Transaksi ini sudah diverifikasi sebelumnya.");
                }
                if (target.isCancelled()) {
                    throw new IllegalStateException("Transaksi yang sudah dibatalkan tidak dapat diverifikasi.");
                }

                // Cek apakah sudah ada booking VERIFIED lain yang bentrok
                if (hasOverlappingVerifiedBooking(conn, target.getSpaceId(),
                        target.getBookingDate(), target.getStartTime(), target.getEndTime(), target.getId())) {
                    throw new IllegalStateException(
                            "Gagal verifikasi: slot unit ini sudah terverifikasi untuk transaksi lain.");
                }

                // 1. Set verified
                String verifySql = "UPDATE bookings SET status = 'verified', verified_at = NOW(), updated_at = NOW() "
                        + "WHERE id = ?";
                try (PreparedStatement ps = conn.prepareStatement(verifySql)) {
                    ps.setLong(1, target.getId());
                    ps.executeUpdate();
                }
                target.setStatus("verified");

                // 2. Batalkan booking pending/waiting lain yang bentrok & refund poinnya
                List<Booking> conflicting = findOverlappingPendingBookingsForUpdate(
                        conn, target.getSpaceId(), target.getBookingDate(),
                        target.getStartTime(), target.getEndTime(), target.getId());

                for (Booking conflict : conflicting) {
                    cancelAndRefundInsideTx(conn, conflict,
                            "Reservasi " + conflict.getBookingCode()
                                    + " dibatalkan otomatis karena slot telah diverifikasi untuk pemesan lain.");
                }

                // 3. Cairkan cashback poin 10% ke user
                if (target.getUserId() != null && target.getPointsEarned() > 0) {
                    int currentPts = lockAndGetUserPoints(conn, target.getUserId());
                    updateUserPoints(conn, target.getUserId(), currentPts + target.getPointsEarned());
                }

                // 4. Notifikasi sukses ke pelanggan
                if (target.getUserId() != null) {
                    String desc = "Pembayaran untuk reservasi " + target.getBookingCode()
                            + " telah diverifikasi oleh admin."
                            + (target.getPointsEarned() > 0
                                    ? " Kamu mendapatkan cashback +" + target.getPointsEarned() + " poin!"
                                    : "");
                    insertNotification(conn, target.getUserId(), target.getId(), "success",
                            "Pembayaran Terverifikasi", desc);
                }

                conn.commit();
                return target;
            } catch (SQLException | RuntimeException ex) {
                conn.rollback();
                throw ex;
            }
        }
    }

    /**
     * Pembatalan transaksi oleh Admin + refund poin idempoten + notifikasi.
     */
    public Booking cancelBooking(long bookingId) throws SQLException {
        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                Booking target = findBookingByIdForUpdate(conn, bookingId);
                if (target == null) {
                    throw new IllegalStateException("Transaksi tidak ditemukan.");
                }
                if (target.isCancelled()) {
                    throw new IllegalStateException("Transaksi ini sudah dibatalkan sebelumnya.");
                }
                if (target.isVerified()) {
                    throw new IllegalStateException("Transaksi yang sudah terverifikasi tidak dapat dibatalkan.");
                }

                cancelAndRefundInsideTx(conn, target,
                        "Reservasi " + target.getBookingCode()
                                + " telah dibatalkan oleh admin. Kursi kini kembali tersedia.");
                target.setStatus("cancelled");

                conn.commit();
                return target;
            } catch (SQLException | RuntimeException ex) {
                conn.rollback();
                throw ex;
            }
        }
    }
    
    public Booking findByCodeAndUser(String bookingCode, long userId) throws SQLException {
    String sql = "SELECT b.*, "
            + "s.unit_id AS s_unit_id, "
            + "s.code AS s_code, "
            + "s.name AS s_name, "
            + "s.category AS s_category, "
            + "s.floor AS s_floor, "
            + "s.price AS s_price, "
            + "s.status AS s_status "
            + "FROM bookings b "
            + "LEFT JOIN spaces s ON b.space_id = s.id "
            + "WHERE b.booking_code = ? AND b.user_id = ? LIMIT 1";

    try (Connection conn = DBConnection.getConnection();
         PreparedStatement ps = conn.prepareStatement(sql)) {

        ps.setString(1, bookingCode);
        ps.setLong(2, userId);

        try (ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return mapBookingWithSpace(rs);
            }
        }
    }

    return null;
}

    public List<Booking> findAllByUserId(long userId) throws SQLException {
        List<Booking> bookings = new ArrayList<>();

        String sql = "SELECT b.*, "
                + "s.unit_id AS s_unit_id, "
                + "s.code AS s_code, "
                + "s.name AS s_name, "
                + "s.category AS s_category, "
                + "s.floor AS s_floor, "
                + "s.price AS s_price, "
                + "s.status AS s_status "
                + "FROM bookings b "
                + "LEFT JOIN spaces s ON b.space_id = s.id "
                + "WHERE b.user_id = ? "
                + "ORDER BY b.created_at DESC, b.id DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, userId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    bookings.add(mapBookingWithSpace(rs));
                }
            }
        }

        return bookings;
    }

    public Booking findLatestByUserId(long userId) throws SQLException {
        String sql = "SELECT b.*, "
                + "s.unit_id AS s_unit_id, "
                + "s.code AS s_code, "
                + "s.name AS s_name, "
                + "s.category AS s_category, "
                + "s.floor AS s_floor, "
                + "s.price AS s_price, "
                + "s.status AS s_status "
                + "FROM bookings b "
                + "LEFT JOIN spaces s ON b.space_id = s.id "
                + "WHERE b.user_id = ? "
                + "ORDER BY b.created_at DESC, b.id DESC LIMIT 1";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, userId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapBookingWithSpace(rs);
                }
            }
        }

        return null;
    }

    // =========================================================================
    // Helper Internal Transaksi JDBC
    // =========================================================================

    private void cancelAndRefundInsideTx(Connection conn, Booking booking, String notifDesc)
            throws SQLException {

        boolean shouldRefund = booking.getUserId() != null
                && booking.getPointsUsed() > 0
                && !booking.isPointsRefunded();

        String updateSql = shouldRefund
                ? "UPDATE bookings SET status = 'cancelled', points_refunded = 1, updated_at = NOW() WHERE id = ?"
                : "UPDATE bookings SET status = 'cancelled', updated_at = NOW() WHERE id = ?";

        try (PreparedStatement ps = conn.prepareStatement(updateSql)) {
            ps.setLong(1, booking.getId());
            ps.executeUpdate();
        }

        if (shouldRefund) {
            int currentPts = lockAndGetUserPoints(conn, booking.getUserId());
            updateUserPoints(conn, booking.getUserId(), currentPts + booking.getPointsUsed());
            notifDesc += " Poin sebesar " + booking.getPointsUsed() + " PTS telah dikembalikan ke akunmu.";
        }

        if (booking.getUserId() != null) {
            insertNotification(conn, booking.getUserId(), booking.getId(), "warning",
                    "Reservasi Dibatalkan", notifDesc);
        }
    }

    private Space findSpaceByUnitId(Connection conn, String unitId) throws SQLException {
        String sql = "SELECT * FROM spaces WHERE LOWER(unit_id) = LOWER(?) LIMIT 1";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, unitId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapSpace(rs) : null;
            }
        }
    }

    private Space findFirstAvailableSpace(Connection conn, String category,
                                          Date date, Time startTime, Time endTime) throws SQLException {
        String sql = "SELECT s.* FROM spaces s "
                + "WHERE s.category = ? AND s.status = 'available' "
                + "AND NOT EXISTS ("
                + "  SELECT 1 FROM bookings b "
                + "  WHERE b.space_id = s.id "
                + "    AND b.booking_date = ? "
                + "    AND b.status IN ('verified', 'waiting_verification', 'pending_payment') "
                + "    AND b.start_time < ? "
                + "    AND b.end_time > ?"
                + ") ORDER BY s.id ASC LIMIT 1";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, category);
            ps.setDate(2, date);
            ps.setTime(3, endTime);
            ps.setTime(4, startTime);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapSpace(rs) : null;
            }
        }
    }

    private boolean hasOverlappingActiveBooking(Connection conn, long spaceId, Date date,
                                                Time startTime, Time endTime, Long excludeId) throws SQLException {
        String sql = "SELECT 1 FROM bookings WHERE space_id = ? AND booking_date = ? "
                + "AND status IN ('verified', 'waiting_verification', 'pending_payment') "
                + "AND start_time < ? AND end_time > ?"
                + (excludeId != null ? " AND id <> ?" : "")
                + " LIMIT 1";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, spaceId);
            ps.setDate(2, date);
            ps.setTime(3, endTime);
            ps.setTime(4, startTime);
            if (excludeId != null) {
                ps.setLong(5, excludeId);
            }
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    private boolean hasOverlappingVerifiedBooking(Connection conn, long spaceId, Date date,
                                                  Time startTime, Time endTime, long excludeId) throws SQLException {
        String sql = "SELECT 1 FROM bookings WHERE space_id = ? AND booking_date = ? "
                + "AND status = 'verified' AND id <> ? "
                + "AND start_time < ? AND end_time > ? LIMIT 1";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, spaceId);
            ps.setDate(2, date);
            ps.setLong(3, excludeId);
            ps.setTime(4, endTime);
            ps.setTime(5, startTime);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    private List<Booking> findOverlappingPendingBookingsForUpdate(
            Connection conn, long spaceId, Date date, Time startTime, Time endTime, long excludeId)
            throws SQLException {
        List<Booking> list = new ArrayList<>();
        String sql = "SELECT * FROM bookings WHERE space_id = ? AND booking_date = ? "
                + "AND status IN ('pending_payment', 'waiting_verification') AND id <> ? "
                + "AND start_time < ? AND end_time > ? FOR UPDATE";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, spaceId);
            ps.setDate(2, date);
            ps.setLong(3, excludeId);
            ps.setTime(4, endTime);
            ps.setTime(5, startTime);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapBookingBasic(rs));
                }
            }
        }
        return list;
    }

    private Booking findBookingByIdForUpdate(Connection conn, long id) throws SQLException {
        String sql = "SELECT * FROM bookings WHERE id = ? FOR UPDATE";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapBookingBasic(rs) : null;
            }
        }
    }

    private Booking findBookingByCodeForUpdate(Connection conn, String code) throws SQLException {
        String sql = "SELECT * FROM bookings WHERE booking_code = ? FOR UPDATE";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, code);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapBookingBasic(rs) : null;
            }
        }
    }

    private int lockAndGetUserPoints(Connection conn, long userId) throws SQLException {
        String sql = "SELECT points FROM users WHERE id = ? FOR UPDATE";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Math.max(0, rs.getInt("points")) : 0;
            }
        }
    }

    private void updateUserPoints(Connection conn, long userId, int newPoints) throws SQLException {
        String sql = "UPDATE users SET points = ?, updated_at = NOW() WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, Math.max(0, newPoints));
            ps.setLong(2, userId);
            ps.executeUpdate();
        }
    }

    private void insertNotification(Connection conn, long userId, Long bookingId,
                                    String type, String title, String description) throws SQLException {
        String sql = "INSERT INTO booking_notifications "
                + "(user_id, booking_id, type, title, description, is_read, created_at, updated_at) "
                + "VALUES (?, ?, ?, ?, ?, 0, NOW(), NOW())";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, userId);
            if (bookingId != null) {
                ps.setLong(2, bookingId);
            } else {
                ps.setNull(2, java.sql.Types.BIGINT);
            }
            ps.setString(3, type);
            ps.setString(4, title);
            ps.setString(5, description);
            ps.executeUpdate();
        }
    }

    private String generateUniqueBookingCode(Connection conn, Date bookingDate) throws SQLException {
        String datePart = new SimpleDateFormat("yyyyMMdd").format(bookingDate);
        for (int attempt = 0; attempt < 10; attempt++) {
            StringBuilder suffix = new StringBuilder();
            for (int i = 0; i < 6; i++) {
                suffix.append(CODE_CHARS.charAt(RANDOM.nextInt(CODE_CHARS.length())));
            }
            String candidate = "US-" + datePart + "-" + suffix;
            String checkSql = "SELECT 1 FROM bookings WHERE booking_code = ? LIMIT 1";
            try (PreparedStatement ps = conn.prepareStatement(checkSql)) {
                ps.setString(1, candidate);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        return candidate;
                    }
                }
            }
        }
        return "US-" + datePart + "-" + System.currentTimeMillis();
    }

    private int bindParams(PreparedStatement ps, List<Object> params) throws SQLException {
        int idx = 1;
        for (Object p : params) {
            ps.setObject(idx++, p);
        }
        return idx;
    }

    private String formatHHMM(Time time) {
        if (time == null) {
            return "00:00";
        }
        String s = time.toString();
        return s.length() >= 5 ? s.substring(0, 5) : s;
    }

    private Space mapSpace(ResultSet rs) throws SQLException {
        Space s = new Space();
        s.setId(rs.getLong("id"));
        s.setUnitId(rs.getString("unit_id"));
        s.setCode(rs.getString("code"));
        s.setName(rs.getString("name"));
        s.setCategory(rs.getString("category"));
        s.setFloor(rs.getString("floor"));
        s.setPrice(rs.getInt("price"));
        s.setStatus(rs.getString("status"));
        s.setFacilities(rs.getString("facilities"));
        return s;
    }

    private Booking mapBookingBasic(ResultSet rs) throws SQLException {
        Booking b = new Booking();
        b.setId(rs.getLong("id"));
        b.setBookingCode(rs.getString("booking_code"));
        long uid = rs.getLong("user_id");
        b.setUserId(rs.wasNull() ? null : uid);
        b.setSpaceId(rs.getLong("space_id"));
        b.setCustomerName(rs.getString("customer_name"));
        b.setCustomerPhone(rs.getString("customer_phone"));
        b.setCustomerEmail(rs.getString("customer_email"));
        b.setBookingDate(rs.getDate("booking_date"));
        b.setStartTime(rs.getTime("start_time"));
        b.setEndTime(rs.getTime("end_time"));
        b.setDuration(rs.getInt("duration"));
        b.setUnitPrice(rs.getInt("unit_price"));
        b.setTotalPrice(rs.getInt("total_price"));
        b.setPointsUsed(rs.getInt("points_used"));
        b.setPointsRefunded(rs.getBoolean("points_refunded"));
        b.setPointsEarned(rs.getInt("points_earned"));
        b.setPaymentMethod(rs.getString("payment_method"));
        b.setPaymentProvider(rs.getString("payment_provider"));
        b.setSnapToken(rs.getString("snap_token"));
        b.setStatus(rs.getString("status"));
        b.setExpiresAt(rs.getTimestamp("expires_at"));
        b.setVerifiedAt(rs.getTimestamp("verified_at"));
        b.setCreatedAt(rs.getTimestamp("created_at"));
        b.setUpdatedAt(rs.getTimestamp("updated_at"));
        return b;
    }

    private Booking mapBookingWithSpace(ResultSet rs) throws SQLException {
        Booking b = mapBookingBasic(rs);
        Space s = new Space();
        s.setId(b.getSpaceId());
        s.setUnitId(rs.getString("s_unit_id"));
        s.setCode(rs.getString("s_code"));
        s.setName(rs.getString("s_name"));
        s.setCategory(rs.getString("s_category"));
        s.setFloor(rs.getString("s_floor"));
        s.setPrice(rs.getInt("s_price"));
        s.setStatus(rs.getString("s_status"));
        b.setSpace(s);
        return b;
    }
}
