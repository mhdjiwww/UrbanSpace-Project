/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package servlet;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dao.BookingDAO;
import dao.SpaceDAO;
import java.io.BufferedReader;
import java.io.IOException;
import java.sql.Date;
import java.sql.SQLException;
import java.sql.Time;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import model.Booking;
import model.PaymentProcessor;
import model.Space;
import model.User;

/**
 * Servlet untuk halaman Reservasi, Tukar Poin, & Konfirmasi Pembayaran Non-Cash.
 * Dilindungi oleh AuthFilter (@WebFilter("/reservasi", "/reservasi/*")).
 */
@WebServlet(name = "BookingServlet", urlPatterns = {
    "/reservasi",
    "/reservasi/*"
})
public class BookingServlet extends HttpServlet {

    private static final LocalTime OPEN_TIME = LocalTime.of(8, 0);
    private static final LocalTime LAST_START_TIME = LocalTime.of(16, 0);
    private static final LocalTime CLOSE_TIME = LocalTime.of(17, 0);

    private final BookingDAO bookingDAO = new BookingDAO();
    private final SpaceDAO spaceDAO = new SpaceDAO();
    private final Gson gson = new Gson();

    /**
     * Override service() agar Servlet Java EE 7 mendukung HTTP PATCH
     * (dipakai oleh reservasi.js untuk PATCH /reservasi/{code}/pay).
     */
    @Override
    protected void service(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        if ("PATCH".equalsIgnoreCase(req.getMethod())) {
            doPatch(req, res);
            return;
        }
        super.service(req, res);
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        User currentUser = (session != null) ? (User) session.getAttribute("user") : null;
        if (currentUser == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        try {
            // 1. Sinkronkan saldo poin terbaru dari MySQL ke session & halaman
            int userPoints = bookingDAO.getUserPoints(currentUser.getId());
            currentUser.setPoints(userPoints);

            // 2. Ambil seluruh 88 unit ruang untuk dropdown pemilihan langsung
            List<Space> allSpaces = spaceDAO.findAll();
            List<Map<String, Object>> spacesList = new ArrayList<>();
            for (Space s : allSpaces) {
                spacesList.add(toSpaceMap(s));
            }

            // 3. Cek apakah ada unit_id yang dikirim dari halaman Denah (/fasilitas)
            String unitIdParam = request.getParameter("unit_id");
            Space selectedSpace = null;
            if (unitIdParam != null && !unitIdParam.trim().isEmpty()) {
                selectedSpace = spaceDAO.findByUnitId(unitIdParam.trim());
            }

            request.setAttribute("userPoints", userPoints);
            request.setAttribute("spacesJson", gson.toJson(spacesList));
            request.setAttribute("selectedSpace", selectedSpace);
            request.setAttribute("selectedSpaceJson",
                    selectedSpace != null ? gson.toJson(toSpaceMap(selectedSpace)) : "null");

            request.getRequestDispatcher("/WEB-INF/views/pages/reservasi.jsp")
                    .forward(request, response);

        } catch (SQLException e) {
            throw new ServletException("Gagal memuat halaman reservasi.", e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String pathInfo = request.getPathInfo();
        if (pathInfo != null && pathInfo.endsWith("/pay")) {
            handleCustomerPay(request, response, pathInfo);
            return;
        }

        handleCreateBooking(request, response);
    }

    protected void doPatch(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String pathInfo = request.getPathInfo();
        if (pathInfo != null && pathInfo.endsWith("/pay")) {
            handleCustomerPay(request, response, pathInfo);
            return;
        }

        sendJsonError(response, HttpServletResponse.SC_NOT_FOUND, "Endpoint tidak ditemukan.");
    }

    // =========================================================================
    // POST /reservasi — Buat Reservasi Baru + Tukar Poin
    // =========================================================================

    private void handleCreateBooking(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        HttpSession session = request.getSession(false);
        User currentUser = (session != null) ? (User) session.getAttribute("user") : null;
        if (currentUser == null) {
            sendJsonError(response, HttpServletResponse.SC_UNAUTHORIZED, "Silakan login terlebih dahulu.");
            return;
        }

        JsonObject body = parseJsonBody(request);
        if (body == null) {
            sendJsonError(response, HttpServletResponse.SC_BAD_REQUEST, "Format request JSON tidak valid.");
            return;
        }

        String unitId = getString(body, "unit_id");
        String spaceType = getString(body, "space_type");
        String customerName = getString(body, "customer_name");
        String customerEmail = getString(body, "customer_email");
        String bookingDateStr = getString(body, "booking_date");
        String startTimeStr = getString(body, "start_time");
        int duration = getInt(body, "duration", 0);
        String paymentMethod = getString(body, "payment_method");
        String paymentProvider = getString(body, "payment_provider");
        int requestedPoints = Math.max(0, getInt(body, "points_used", 0));

        // Validasi input dasar
        if (customerName == null || customerName.trim().isEmpty()) {
            sendJsonError(response, 422, "Nama pemesan wajib diisi.");
            return;
        }
        if (customerEmail == null || !customerEmail.trim().matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
            sendJsonError(response, 422, "Format alamat email tidak valid.");
            return;
        }
        if (bookingDateStr == null || startTimeStr == null) {
            sendJsonError(response, 422, "Tanggal dan jam mulai reservasi wajib diisi.");
            return;
        }
        if (duration < 1 || duration > 9) {
            sendJsonError(response, 422, "Durasi reservasi harus antara 1 sampai 9 jam.");
            return;
        }

        LocalDate bookingDate;
        LocalTime startTime;
        try {
            bookingDate = LocalDate.parse(bookingDateStr.trim());
            String normalizedTime = startTimeStr.trim().length() == 5
                    ? startTimeStr.trim() + ":00"
                    : startTimeStr.trim();
            startTime = LocalTime.parse(normalizedTime);
        } catch (DateTimeParseException e) {
            sendJsonError(response, 422, "Format tanggal atau jam tidak valid.");
            return;
        }

        // Validasi jam operasional (08.00 - 17.00 WIB)
        if (startTime.isBefore(OPEN_TIME) || startTime.isAfter(LAST_START_TIME)) {
            sendJsonError(response, 422, "Jam mulai reservasi harus berada antara pukul 08.00 sampai 16.00 WIB.");
            return;
        }
        LocalTime endTime = startTime.plusHours(duration);
        if (endTime.isAfter(CLOSE_TIME) || endTime.isBefore(startTime)) {
            sendJsonError(response, 422, "Durasi reservasi melewati jam operasional (maksimal 17.00 WIB).");
            return;
        }
        if (LocalDateTime.of(bookingDate, startTime).isBefore(LocalDateTime.now())) {
            sendJsonError(response, 422, "Tanggal dan jam reservasi tidak boleh berada di waktu yang sudah lewat.");
            return;
        }

        // Siapkan objek Booking menggunakan OOP PaymentProcessor
        Booking booking = new Booking();
        booking.setUserId(currentUser.getId());
        booking.setCustomerName(customerName.trim());
        booking.setCustomerEmail(customerEmail.trim());
        String phone = (currentUser.getPhone() != null && !currentUser.getPhone().trim().isEmpty())
                ? currentUser.getPhone().trim()
                : "-";
        booking.setCustomerPhone(phone);
        booking.setBookingDate(Date.valueOf(bookingDate));
        booking.setStartTime(Time.valueOf(startTime));
        booking.setEndTime(Time.valueOf(endTime));
        booking.setDuration(duration);

        PaymentProcessor processor = PaymentProcessor.forMethod(paymentMethod);
        processor.prepareBooking(booking, paymentProvider);

        try {
            BookingDAO.BookingCreateResult result = bookingDAO.createBookingWithPoints(
                    booking, unitId, spaceType, requestedPoints);

            // Perbarui saldo poin di session
            currentUser.setPoints(result.remainingPoints);

            Booking saved = result.booking;
            Space space = saved.getSpace();

            Map<String, Object> data = new LinkedHashMap<>();
            data.put("id", saved.getId());
            data.put("booking_code", saved.getBookingCode());
            data.put("customer_name", saved.getCustomerName());
            data.put("customer_email", saved.getCustomerEmail());
            data.put("space_name", space != null ? space.getName() : "");
            data.put("space_code", space != null ? space.getCode() : "");
            data.put("unit_id", space != null ? space.getUnitId() : "");
            data.put("booking_date", saved.getBookingDate().toString());
            data.put("start_time", formatHHMM(saved.getStartTime()));
            data.put("end_time", formatHHMM(saved.getEndTime()));
            data.put("duration", saved.getDuration());
            data.put("payment_method", saved.getPaymentMethod());
            data.put("payment_provider", saved.getPaymentProvider());
            data.put("points_used", saved.getPointsUsed());
            data.put("points_earned", saved.getPointsEarned());
            data.put("total_price", saved.getTotalPrice());
            data.put("status", saved.getStatus());
            data.put("snap_token", saved.getSnapToken());
            data.put("remaining_points", result.remainingPoints);

            Map<String, Object> payload = new LinkedHashMap<>();
            payload.put("success", true);
            payload.put("message", "Reservasi berhasil dibuat.");
            payload.put("data", data);

            sendJson(response, HttpServletResponse.SC_CREATED, gson.toJson(payload));

        } catch (IllegalStateException ex) {
            sendJsonError(response, 422, ex.getMessage());
        } catch (SQLException ex) {
            sendJsonError(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Terjadi kesalahan database saat menyimpan reservasi: " + ex.getMessage());
        }
    }

    // =========================================================================
    // PATCH / POST /reservasi/{code}/pay — Konfirmasi Pembayaran Non-Cash
    // =========================================================================

    private void handleCustomerPay(HttpServletRequest request, HttpServletResponse response, String pathInfo)
            throws IOException {

        HttpSession session = request.getSession(false);
        User currentUser = (session != null) ? (User) session.getAttribute("user") : null;
        if (currentUser == null) {
            sendJsonError(response, HttpServletResponse.SC_UNAUTHORIZED, "Silakan login terlebih dahulu.");
            return;
        }

        // pathInfo contoh: "/US-20261231-ABC123/pay"
        String code = pathInfo.replaceAll("^/+", "").replaceAll("/pay$", "").trim();
        if (code.isEmpty()) {
            sendJsonError(response, HttpServletResponse.SC_BAD_REQUEST, "Kode reservasi tidak valid.");
            return;
        }

        try {
            Booking updated = bookingDAO.markNonCashWaitingVerification(code, currentUser.getId());
            int latestPoints = bookingDAO.getUserPoints(currentUser.getId());
            currentUser.setPoints(latestPoints);

            Map<String, Object> data = new LinkedHashMap<>();
            data.put("booking_code", updated.getBookingCode());
            data.put("payment_provider", updated.getPaymentProvider());
            data.put("status", updated.getStatus());

            Map<String, Object> payload = new LinkedHashMap<>();
            payload.put("success", true);
            payload.put("payment_status", updated.getStatus());
            payload.put("remaining_points", latestPoints);
            payload.put("data", data);

            if (updated.isVerified()) {
                payload.put("message", "Pembayaran telah terverifikasi (Lunas).");
            } else {
                payload.put("message", "Pembayaran non-cash berhasil dikirim dan menunggu verifikasi admin.");
            }

            sendJson(response, HttpServletResponse.SC_OK, gson.toJson(payload));

        } catch (IllegalStateException ex) {
            sendJsonError(response, 422, ex.getMessage());
        } catch (SQLException ex) {
            sendJsonError(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Gagal memproses pembayaran: " + ex.getMessage());
        }
    }

    // =========================================================================
    // Helper JSON
    // =========================================================================

    private Map<String, Object> toSpaceMap(Space s) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", s.getId());
        map.put("unit_id", s.getUnitId());
        map.put("code", s.getCode());
        map.put("name", s.getName());
        map.put("category", s.getCategory());
        map.put("floor", s.getFloor());
        map.put("price", s.getPrice());
        map.put("status", s.getStatus());
        map.put("facilities", s.getFacilities());
        return map;
    }

    private JsonObject parseJsonBody(HttpServletRequest request) throws IOException {
        request.setCharacterEncoding("UTF-8");
        StringBuilder sb = new StringBuilder();
        try (BufferedReader reader = request.getReader()) {
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line);
            }
        }
        String raw = sb.toString().trim();
        if (raw.isEmpty()) {
            return null;
        }
        try {
            JsonElement el = JsonParser.parseString(raw);
            return el.isJsonObject() ? el.getAsJsonObject() : null;
        } catch (RuntimeException e) {
            return null;
        }
    }

    private String getString(JsonObject obj, String key) {
        if (!obj.has(key) || obj.get(key).isJsonNull()) {
            return null;
        }
        return obj.get(key).getAsString();
    }

    private int getInt(JsonObject obj, String key, int defaultValue) {
        if (!obj.has(key) || obj.get(key).isJsonNull()) {
            return defaultValue;
        }
        try {
            return obj.get(key).getAsInt();
        } catch (RuntimeException e) {
            return defaultValue;
        }
    }

    private String formatHHMM(Time time) {
        if (time == null) {
            return "00:00";
        }
        String s = time.toString();
        return s.length() >= 5 ? s.substring(0, 5) : s;
    }

    private void sendJsonError(HttpServletResponse response, int statusCode, String message)
            throws IOException {
        Map<String, Object> err = new LinkedHashMap<>();
        err.put("success", false);
        err.put("message", message);
        sendJson(response, statusCode, gson.toJson(err));
    }

    private void sendJson(HttpServletResponse response, int statusCode, String jsonBody)
            throws IOException {
        response.setStatus(statusCode);
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.getWriter().print(jsonBody);
    }
}
