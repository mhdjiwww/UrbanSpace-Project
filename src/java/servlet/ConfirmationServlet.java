
package servlet;

import com.google.gson.FieldNamingPolicy;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import dao.BookingDAO;
import dao.NotificationDAO;
import model.Booking;
import model.BookingNotification;
import model.User;
import com.google.gson.JsonPrimitive;
import com.google.gson.JsonSerializer;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.sql.Time;
import java.time.format.DateTimeFormatter;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

@WebServlet(urlPatterns = {
    "/konfirmasi",
    "/riwayat-booking",
    "/konfirmasi/notifications/*"
})
public class ConfirmationServlet extends HttpServlet {

    private final BookingDAO bookingDAO = new BookingDAO();
    private final NotificationDAO notificationDAO = new NotificationDAO();

    private final Gson gson = new GsonBuilder()
          .setFieldNamingPolicy(FieldNamingPolicy.LOWER_CASE_WITH_UNDERSCORES)
          .setDateFormat("yyyy-MM-dd'T'HH:mm:ss")
          .registerTypeAdapter(Time.class, (JsonSerializer<Time>) (src, typeOfSrc, context) -> {
              if (src == null) {
                  return null;
              }

              String formattedTime = src.toLocalTime()
                      .format(DateTimeFormatter.ofPattern("HH:mm:ss"));

              return new JsonPrimitive(formattedTime);
          })
          .create();

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        User user = getLoggedInUser(request, response);

        if (user == null) {
            return;
        }

        String path = request.getServletPath();

        try {
            if ("/konfirmasi".equals(path)) {
                showConfirmation(request, response, user);

            } else if ("/riwayat-booking".equals(path)) {
                showBookingHistory(request, response, user);
            }

        } catch (SQLException e) {
            e.printStackTrace();
            response.sendError(
                    HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Gagal mengambil data reservasi."
            );
        }
    }

    /**
     * Menampilkan halaman invoice, riwayat, dan notifikasi.
     */
    private void showConfirmation(
            HttpServletRequest request,
            HttpServletResponse response,
            User user)
            throws SQLException, ServletException, IOException {

        long userId = user.getId();

        String code = request.getParameter("code");

        List<Booking> bookings =
                bookingDAO.findAllByUserId(userId);

        Booking booking = null;

        if (code != null && !code.trim().isEmpty()) {
            booking = bookingDAO.findByCodeAndUser(
                    code.trim(),
                    userId
            );
        } else {
            booking = bookingDAO.findLatestByUserId(userId);
        }

        List<BookingNotification> notifications =
                notificationDAO.getByUserId(userId);

        int userPoints = bookingDAO.getUserPoints(userId);

        request.setAttribute("booking", booking);
        request.setAttribute("bookings", bookings);
        request.setAttribute("notifications", notifications);
        request.setAttribute("userPoints", userPoints);

        request.setAttribute("bookingJson", safeJson(booking));
        request.setAttribute("bookingsJson", safeJson(bookings));
        request.setAttribute("notificationsJson", safeJson(notifications));

        request.getRequestDispatcher(
                "/WEB-INF/views/pages/konfirmasi.jsp"
        ).forward(request, response);
    }

    /**
     * Menampilkan riwayat booking dengan filter dan pencarian.
     */
    private void showBookingHistory(
            HttpServletRequest request,
            HttpServletResponse response,
            User user)
            throws SQLException, ServletException, IOException {

        long userId = user.getId();

        String status = request.getParameter("status");
        String search = request.getParameter("search");

        if (status == null || status.trim().isEmpty()) {
            status = "all";
        }

        if (search == null) {
            search = "";
        }

        status = status.trim().toLowerCase(Locale.ROOT);

        List<Booking> allBookings =
                bookingDAO.findAllByUserId(userId);

        List<Booking> filteredBookings = new ArrayList<>();

        int totalBookings = allBookings.size();
        int verifiedHours = 0;

        for (Booking booking : allBookings) {

            if (booking.isVerified()) {
                verifiedHours += booking.getDuration();
            }

            boolean matchStatus = matchesStatus(booking, status);
            boolean matchSearch = matchesSearch(booking, search);

            if (matchStatus && matchSearch) {
                filteredBookings.add(booking);
            }
        }

        int userPoints = bookingDAO.getUserPoints(userId);

        request.setAttribute("bookings", filteredBookings);
        request.setAttribute("totalBookings", totalBookings);
        request.setAttribute("verifiedHours", verifiedHours);
        request.setAttribute("userPoints", userPoints);

        request.setAttribute("status", status);
        request.setAttribute("search", search);

        request.getRequestDispatcher(
                "/WEB-INF/views/pages/riwayat-booking.jsp"
        ).forward(request, response);
    }

    /**
     * Memeriksa filter status booking.
     */
    private boolean matchesStatus(Booking booking, String status) {

        if ("all".equals(status)) {
            return true;
        }

        if ("active".equals(status)) {
            return booking.isVerified();
        }

        if ("pending".equals(status)) {
            return booking.isPendingPayment()
                    || booking.isWaitingVerification();
        }

        if ("cancelled".equals(status)) {
            return booking.isCancelled();
        }

        if ("completed".equals(status)) {
            return booking.isVerified()
                    && booking.getBookingDate() != null
                    && booking.getEndTime() != null
                    && isSessionCompleted(booking);
        }

        return false;
    }

    /**
     * Memeriksa apakah sesi booking sudah berakhir.
     */
    private boolean isSessionCompleted(Booking booking) {

        java.time.LocalDate bookingDate =
                booking.getBookingDate().toLocalDate();

        java.time.LocalTime endTime =
                booking.getEndTime().toLocalTime();

        java.time.LocalDateTime endDateTime =
                java.time.LocalDateTime.of(bookingDate, endTime);

        java.time.LocalDateTime now =
                java.time.LocalDateTime.now(
                        java.time.ZoneId.of("Asia/Jakarta")
                );

        return now.isAfter(endDateTime);
    }

    /**
     * Memeriksa pencarian berdasarkan kode booking atau nama tempat.
     */
    private boolean matchesSearch(Booking booking, String search) {

        if (search == null || search.trim().isEmpty()) {
            return true;
        }

        String keyword =
                search.trim().toLowerCase(Locale.ROOT);

        String bookingCode =
                booking.getBookingCode() == null
                ? ""
                : booking.getBookingCode().toLowerCase(Locale.ROOT);

        String spaceName = "";
        String spaceCode = "";

        if (booking.getSpace() != null) {

            if (booking.getSpace().getName() != null) {
                spaceName = booking.getSpace()
                        .getName()
                        .toLowerCase(Locale.ROOT);
            }

            if (booking.getSpace().getCode() != null) {
                spaceCode = booking.getSpace()
                        .getCode()
                        .toLowerCase(Locale.ROOT);
            }
        }

        return bookingCode.contains(keyword)
                || spaceName.contains(keyword)
                || spaceCode.contains(keyword);
    }

    /**
     * Menangani POST dan PATCH untuk endpoint notifikasi.
     */
    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        handleNotificationAction(request, response);
    }

   
    @Override
    protected void service(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        if ("PATCH".equalsIgnoreCase(request.getMethod())) {
            handleNotificationAction(request, response);
        } else {
            super.service(request, response);
        }
    }
    /**
     * Memproses tandai satu notifikasi atau seluruh notifikasi.
     */
    private void handleNotificationAction(
            HttpServletRequest request,
            HttpServletResponse response)
            throws IOException {

        User user = getLoggedInUser(request, response);

        if (user == null) {
            return;
        }

        String path = request.getPathInfo();

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        if (path == null || path.isEmpty()) {
            sendJson(response, HttpServletResponse.SC_BAD_REQUEST,
                    false, "Endpoint notifikasi tidak valid.");
            return;
        }

        try {

            if ("/read-all".equals(path)) {

                boolean success =
                        notificationDAO.markAllAsRead(user.getId());

                sendJson(
                        response,
                        success
                                ? HttpServletResponse.SC_OK
                                : HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                        success,
                        success
                                ? "Seluruh notifikasi berhasil ditandai dibaca."
                                : "Gagal memperbarui notifikasi."
                );

                return;
            }

            if (path.endsWith("/read")) {

                String idText = path.substring(
                        1,
                        path.length() - "/read".length()
                );

                long notificationId;

                try {
                    notificationId = Long.parseLong(idText);
                } catch (NumberFormatException e) {
                    sendJson(response,
                            HttpServletResponse.SC_BAD_REQUEST,
                            false,
                            "ID notifikasi tidak valid.");
                    return;
                }

                if (notificationId <= 0) {
                    sendJson(response,
                            HttpServletResponse.SC_BAD_REQUEST,
                            false,
                            "ID notifikasi tidak valid.");
                    return;
                }

                boolean success = notificationDAO.markAsRead(
                        notificationId,
                        user.getId()
                );

                sendJson(
                        response,
                        success
                                ? HttpServletResponse.SC_OK
                                : HttpServletResponse.SC_NOT_FOUND,
                        success,
                        success
                                ? "Notifikasi berhasil ditandai dibaca."
                                : "Notifikasi tidak ditemukan atau sudah dibaca."
                );

                return;
            }

            sendJson(
                    response,
                    HttpServletResponse.SC_NOT_FOUND,
                    false,
                    "Endpoint tidak ditemukan."
            );

        } catch (RuntimeException e) {
            e.printStackTrace();

            sendJson(
                    response,
                    HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    false,
                    "Terjadi kesalahan saat memperbarui notifikasi."
            );
        }
    }

    /**
     * Memeriksa user yang sedang login.
     */
    private User getLoggedInUser(
            HttpServletRequest request,
            HttpServletResponse response)
            throws IOException {

        HttpSession session = request.getSession(false);

        if (session == null) {
            response.sendRedirect(
                    request.getContextPath() + "/login"
            );
            return null;
        }

        Object sessionUser = session.getAttribute("user");

        if (!(sessionUser instanceof User)) {
            response.sendRedirect(
                    request.getContextPath() + "/login"
            );
            return null;
        }

        return (User) sessionUser;
    }

    /**
     * Mengamankan JSON agar aman disisipkan ke dalam script JSP.
     */
    private String safeJson(Object object) {

        String json = gson.toJson(object);

        return json
                .replace("<", "\\u003c")
                .replace(">", "\\u003e")
                .replace("&", "\\u0026");
    }

    /**
     * Mengirim respons JSON untuk endpoint notifikasi.
     */
    private void sendJson(
            HttpServletResponse response,
            int status,
            boolean success,
            String message)
            throws IOException {

        response.setStatus(status);
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        java.util.Map<String, Object> result =
                new java.util.HashMap<>();

        result.put("success", success);
        result.put("message", message);

        response.getWriter().write(gson.toJson(result));
    }
}
