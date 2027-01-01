/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */


package dao;

import config.DBConnection;
import model.Booking;
import model.BookingNotification;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class NotificationDAO {

    /**
     * Mengambil seluruh notifikasi milik pengguna.
     * Relasi booking diambil melalui LEFT JOIN.
     */
    public List<BookingNotification> getByUserId(long userId) {

        List<BookingNotification> notifications = new ArrayList<>();

        String sql =
            "SELECT n.*, " +
            "b.id AS related_booking_id, " +
            "b.booking_code AS related_booking_code " +
            "FROM booking_notifications n " +
            "LEFT JOIN bookings b " +
            "ON n.booking_id = b.id " +
            "AND n.user_id = b.user_id " +
            "WHERE n.user_id = ? " +
            "ORDER BY n.created_at DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, userId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    BookingNotification notification =
                            new BookingNotification();

                    notification.setId(rs.getLong("id"));
                    notification.setUserId(rs.getLong("user_id"));

                    long bookingId = rs.getLong("booking_id");

                    if (rs.wasNull()) {
                        notification.setBookingId(null);
                    } else {
                        notification.setBookingId(bookingId);
                    }

                    notification.setType(rs.getString("type"));
                    notification.setTitle(rs.getString("title"));
                    notification.setDescription(
                            rs.getString("description"));

                    notification.setRead(
                            rs.getBoolean("is_read"));

                    notification.setReadAt(
                            rs.getTimestamp("read_at"));

                    notification.setCreatedAt(
                            rs.getTimestamp("created_at"));

                    notification.setUpdatedAt(
                            rs.getTimestamp("updated_at"));

                    // Mengisi relasi booking jika tersedia.
                    long relatedBookingId =
                            rs.getLong("related_booking_id");

                    if (!rs.wasNull()) {

                        Booking booking = new Booking();

                        booking.setId(relatedBookingId);

                        booking.setBookingCode(
                                rs.getString("related_booking_code"));

                        notification.setBooking(booking);
                    }

                    notifications.add(notification);
                }
            }

        } catch (SQLException e) {
            System.err.println(
                    "Gagal mengambil notifikasi pengguna: "
                    + e.getMessage());
            e.printStackTrace();
        }

        return notifications;
    }

    /**
     * Menghitung jumlah notifikasi yang belum dibaca.
     */
    public int countUnread(long userId) {

        String sql =
                "SELECT COUNT(*) FROM booking_notifications "
                + "WHERE user_id = ? AND is_read = 0";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, userId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return rs.getInt(1);
                }
            }

        } catch (SQLException e) {
            System.err.println(
                    "Gagal menghitung notifikasi: "
                    + e.getMessage());
            e.printStackTrace();
        }

        return 0;
    }

    /**
     * Menandai satu notifikasi sebagai sudah dibaca.
     * Notifikasi hanya dapat diubah oleh pemiliknya.
     */
    public boolean markAsRead(long notificationId, long userId) {

        String sql =
                "UPDATE booking_notifications "
                + "SET is_read = 1, "
                + "read_at = CURRENT_TIMESTAMP "
                + "WHERE id = ? "
                + "AND user_id = ? "
                + "AND is_read = 0";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, notificationId);
            ps.setLong(2, userId);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println(
                    "Gagal menandai notifikasi dibaca: "
                    + e.getMessage());
            e.printStackTrace();
        }

        return false;
    }

    /**
     * Menandai seluruh notifikasi pengguna sebagai sudah dibaca.
     */
    public boolean markAllAsRead(long userId) {

        String sql =
                "UPDATE booking_notifications "
                + "SET is_read = 1, "
                + "read_at = CURRENT_TIMESTAMP "
                + "WHERE user_id = ? "
                + "AND is_read = 0";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, userId);

            ps.executeUpdate();

            return true;

        } catch (SQLException e) {
            System.err.println(
                    "Gagal menandai seluruh notifikasi dibaca: "
                    + e.getMessage());
            e.printStackTrace();
        }

        return false;
    }
}
