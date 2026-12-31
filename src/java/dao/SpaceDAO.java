package dao;

import config.DBConnection;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Time;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import model.Booking;
import model.Space;

/**
 * Data Access Object (DAO) untuk tabel spaces
 * serta pengecekan irisan jadwal booking pada denah real-time.
 */
public class SpaceDAO {

    /**
     * Mengambil seluruh unit meja & Meeting Room (88 unit) urut berdasarkan id.
     */
    public List<Space> findAll() throws SQLException {
        List<Space> list = new ArrayList<>();
        String sql = "SELECT * FROM spaces ORDER BY id ASC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(mapRowToSpace(rs));
            }
        }

        return list;
    }

    /**
     * Mengambil daftar unit dengan filter opsional untuk tabel Admin Dashboard.
     */
    public List<Space> findFiltered(String category, String floor, String status, String search) throws SQLException {
        List<Space> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder("SELECT * FROM spaces WHERE 1=1");
        List<Object> params = new ArrayList<>();

        if (category != null && !category.trim().isEmpty() && !"all".equalsIgnoreCase(category)) {
            sql.append(" AND category = ?");
            params.add(category.trim());
        }
        if (floor != null && !floor.trim().isEmpty() && !"all".equalsIgnoreCase(floor)) {
            sql.append(" AND floor = ?");
            params.add(floor.trim());
        }
        if (status != null && !status.trim().isEmpty() && !"all".equalsIgnoreCase(status)) {
            sql.append(" AND status = ?");
            params.add(status.trim());
        }
        if (search != null && !search.trim().isEmpty()) {
            sql.append(" AND (code LIKE ? OR unit_id LIKE ? OR name LIKE ? OR floor LIKE ?)");
            String keyword = "%" + search.trim() + "%";
            params.add(keyword);
            params.add(keyword);
            params.add(keyword);
            params.add(keyword);
        }

        sql.append(" ORDER BY id ASC");

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {

            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRowToSpace(rs));
                }
            }
        }

        return list;
    }

    /**
     * Mencari satu unit berdasarkan primary key id.
     */
    public Space findById(long id) throws SQLException {
        String sql = "SELECT * FROM spaces WHERE id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRowToSpace(rs);
                }
            }
        }

        return null;
    }

    /**
     * Mencari satu unit berdasarkan unit_id (contoh: "1", "42", "MR-1").
     */
    public Space findByUnitId(String unitId) throws SQLException {
        String sql = "SELECT * FROM spaces WHERE unit_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, unitId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRowToSpace(rs);
                }
            }
        }

        return null;
    }

    /**
     * Memperbarui detail unit dari Modal Edit Admin (nama, tarif, fasilitas, status).
     */
    public boolean updateSpace(Space space) throws SQLException {
        String sql = "UPDATE spaces SET name = ?, price = ?, facilities = ?, status = ?, updated_at = NOW() "
                + "WHERE id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, space.getName());
            ps.setInt(2, space.getPrice());
            ps.setString(3, space.getFacilities());
            ps.setString(4, space.getStatus());
            ps.setLong(5, space.getId());

            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Mengubah status ketersediaan fisik satu unit secara cepat dari tabel Dashboard Admin.
     * Nilai status yang valid: "available", "occupied", "maintenance".
     */
    public boolean updateStatus(long id, String status) throws SQLException {
        String sql = "UPDATE spaces SET status = ?, updated_at = NOW() WHERE id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, status);
            ps.setLong(2, id);

            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Mengembalikan status seluruh unit menjadi "available".
     */
    public int setAllAvailable() throws SQLException {
        String sql = "UPDATE spaces SET status = 'available', updated_at = NOW()";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            return ps.executeUpdate();
        }
    }

    /**
     * Mengambil seluruh booking aktif yang beririsan jadwal pada tanggal & rentang jam tertentu,
     * dikelompokkan berdasarkan space_id.
     *
     * Rumus irisan interval waktu:
     * existing.start_time < req.end_time AND existing.end_time > req.start_time
     *
     * @param date      format "YYYY-MM-DD"
     * @param startTime format "HH:MM:SS"
     * @param endTime   format "HH:MM:SS"
     */
    public Map<Long, List<Booking>> findOverlappingBookings(String date, String startTime, String endTime)
            throws SQLException {

        Map<Long, List<Booking>> grouped = new HashMap<>();

        String sql = "SELECT id, booking_code, space_id, customer_name, booking_date, start_time, end_time, status "
                + "FROM bookings "
                + "WHERE booking_date = ? "
                + "AND status IN ('verified', 'waiting_verification', 'pending_payment') "
                + "AND start_time < ? "
                + "AND end_time > ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setDate(1, Date.valueOf(date));
            ps.setTime(2, Time.valueOf(endTime));
            ps.setTime(3, Time.valueOf(startTime));

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Booking b = new Booking();
                    b.setId(rs.getLong("id"));
                    b.setBookingCode(rs.getString("booking_code"));
                    b.setSpaceId(rs.getLong("space_id"));
                    b.setCustomerName(rs.getString("customer_name"));
                    b.setBookingDate(rs.getDate("booking_date"));
                    b.setStartTime(rs.getTime("start_time"));
                    b.setEndTime(rs.getTime("end_time"));
                    b.setStatus(rs.getString("status"));

                    long spaceId = b.getSpaceId();
                    if (!grouped.containsKey(spaceId)) {
                        grouped.put(spaceId, new ArrayList<Booking>());
                    }
                    grouped.get(spaceId).add(b);
                }
            }
        }

        return grouped;
    }

    /**
     * Helper untuk memetakan satu baris ResultSet tabel spaces menjadi objek Space.
     */
    private Space mapRowToSpace(ResultSet rs) throws SQLException {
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
        s.setCreatedAt(rs.getTimestamp("created_at"));
        s.setUpdatedAt(rs.getTimestamp("updated_at"));
        return s;
    }
}
