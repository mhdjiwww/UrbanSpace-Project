package servlet;

import dao.SpaceDAO;
import java.io.BufferedReader;
import java.io.IOException;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import model.Space;
import com.google.gson.Gson;
import dao.BookingDAO;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import model.Booking;

/**
 * Servlet untuk seluruh fitur Administrator (/admin/*).
 * Catatan: Sudah dilindungi oleh StaffFilter (@WebFilter("/admin/*")).
 *
 * Pembagian kerja file ini (Kelompok 7):
 * - Bagian ATAS  : Muhammad Jiwa (dashboard, denah, manajemen spaces)
 * - Bagian BAWAH : Muhammad Yusril Malakaini (transaksi, verify, cancel, export CSV)
 */
@WebServlet(name = "AdminServlet", urlPatterns = {
    "/admin/dashboard",
    "/admin/denah",
    "/admin/spaces/*",
    "/admin/transaksi",
    "/admin/transaksi/*"
})
public class AdminServlet extends HttpServlet {

    private static final Set<String> VALID_SPACE_STATUSES =
            new HashSet<>(Arrays.asList("available", "occupied", "maintenance"));

    private final SpaceDAO spaceDAO = new SpaceDAO();
    private final BookingDAO bookingDAO = new BookingDAO();
    private final Gson gson = new Gson();

    /**
     * Override service() agar Servlet Java EE 7 bisa menerima HTTP method PATCH
     * (dipakai oleh admin-dashboard.js & admin-transaksi.js).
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

        String path = request.getServletPath();

        if ("/admin/dashboard".equals(path)) {
            handleDashboard(request, response);
        } else if ("/admin/denah".equals(path)) {
            handleDenah(request, response);
        } else if ("/admin/transaksi".equals(path)) {
            // ===== BAGIAN YUSRIL =====
            String pathInfo = request.getPathInfo();
            if ("/export".equals(pathInfo)) {
                handleExportCsv(response);
            } else {
                handleTransaksi(request, response);
            }
        } else {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String path = request.getServletPath();
        String pathInfo = request.getPathInfo();

        if ("/admin/spaces".equals(path) && "/set-all-available".equals(pathInfo)) {
            handleSetAllAvailable(response);
            return;
        }
        
        if ("/admin/transaksi".equals(path) && pathInfo != null) {
            handleTransaksiAction(request, response, pathInfo);
            return;
        }

        response.sendError(HttpServletResponse.SC_NOT_FOUND);
    }

    @Override
    protected void doPut(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String path = request.getServletPath();
        String pathInfo = request.getPathInfo(); // contoh: "/12"

        if ("/admin/spaces".equals(path) && pathInfo != null) {
            handleUpdateSpace(request, response, pathInfo);
            return;
        }

        response.sendError(HttpServletResponse.SC_NOT_FOUND);
    }

    protected void doPatch(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String path = request.getServletPath();
        String pathInfo = request.getPathInfo(); // contoh: "/12/status"

        if ("/admin/spaces".equals(path) && pathInfo != null && pathInfo.endsWith("/status")) {
            handleUpdateSpaceStatus(request, response, pathInfo);
            return;
        }

        if ("/admin/transaksi".equals(path) && pathInfo != null) {
            handleTransaksiAction(request, response, pathInfo);
            return;
        }

        response.sendError(HttpServletResponse.SC_NOT_FOUND);
    }

    // =========================================================================
    // BAGIAN JIWA — Dashboard Inventaris, Denah Admin, & Update Data Ruang
    // =========================================================================

    private void handleDashboard(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        try {
            List<Space> allSpaces = spaceDAO.findAll();

            int totalUnits = allSpaces.size();
            int availUnits = 0;
            int occUnits = 0;
            int maintUnits = 0;
            int individualCount = 0;
            int meetingCount = 0;
            long maxRevenue = 0;

            for (Space s : allSpaces) {
                maxRevenue += s.getPrice();
                if ("available".equalsIgnoreCase(s.getStatus())) {
                    availUnits++;
                } else if ("occupied".equalsIgnoreCase(s.getStatus())) {
                    occUnits++;
                } else if ("maintenance".equalsIgnoreCase(s.getStatus())) {
                    maintUnits++;
                }

                if ("Individual Desk".equalsIgnoreCase(s.getCategory())) {
                    individualCount++;
                } else if ("Meeting Room".equalsIgnoreCase(s.getCategory())) {
                    meetingCount++;
                }
            }

            request.setAttribute("totalUnits", totalUnits);
            request.setAttribute("availUnits", availUnits);
            request.setAttribute("occUnits", occUnits);
            request.setAttribute("maintUnits", maintUnits);
            request.setAttribute("individualCount", individualCount);
            request.setAttribute("meetingCount", meetingCount);
            request.setAttribute("maxRevenue", maxRevenue);
            request.setAttribute("spacesJson", buildSpacesJson(allSpaces));

            request.getRequestDispatcher("/WEB-INF/views/admin/dashboard.jsp")
                    .forward(request, response);

        } catch (SQLException e) {
            throw new ServletException("Gagal memuat data Admin Dashboard.", e);
        }
    }

    private void handleDenah(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String today = new SimpleDateFormat("yyyy-MM-dd").format(new Date());
        request.setAttribute("defaultDate", today);
        request.getRequestDispatcher("/WEB-INF/views/admin/denah.jsp")
                .forward(request, response);
    }

    /**
     * PUT /admin/spaces/{id}
     * Body JSON: { "name": "...", "price": 15000, "status": "available", "facilities": "..." }
     */
    private void handleUpdateSpace(HttpServletRequest request, HttpServletResponse response, String pathInfo)
            throws IOException {

        Long spaceId = parseIdFromPath(pathInfo);
        if (spaceId == null) {
            sendJson(response, HttpServletResponse.SC_BAD_REQUEST,
                    "{\"success\":false,\"message\":\"ID unit tidak valid.\"}");
            return;
        }

        Map<String, String> body = parseFlatJsonBody(request);
        String name = body.get("name");
        String status = body.get("status");
        String facilities = body.get("facilities");
        int price;

        if (name == null || name.trim().isEmpty()) {
            sendJson(response, HttpServletResponse.SC_BAD_REQUEST,
                    "{\"success\":false,\"message\":\"Nama meja/ruangan wajib diisi.\"}");
            return;
        }
        if (status == null || !VALID_SPACE_STATUSES.contains(status.trim().toLowerCase())) {
            sendJson(response, HttpServletResponse.SC_BAD_REQUEST,
                    "{\"success\":false,\"message\":\"Status unit tidak valid.\"}");
            return;
        }
        try {
            price = Integer.parseInt(body.getOrDefault("price", "0").trim());
            if (price < 0) {
                throw new NumberFormatException("Harga negatif");
            }
        } catch (NumberFormatException e) {
            sendJson(response, HttpServletResponse.SC_BAD_REQUEST,
                    "{\"success\":false,\"message\":\"Tarif per jam harus berupa angka >= 0.\"}");
            return;
        }

        try {
            Space existing = spaceDAO.findById(spaceId);
            if (existing == null) {
                sendJson(response, HttpServletResponse.SC_NOT_FOUND,
                        "{\"success\":false,\"message\":\"Unit tidak ditemukan.\"}");
                return;
            }

            existing.setName(name.trim());
            existing.setPrice(price);
            existing.setStatus(status.trim().toLowerCase());
            existing.setFacilities((facilities == null || facilities.trim().isEmpty()) ? null : facilities.trim());

            boolean updated = spaceDAO.updateSpace(existing);
            if (!updated) {
                sendJson(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                        "{\"success\":false,\"message\":\"Gagal memperbarui data unit.\"}");
                return;
            }

            Space fresh = spaceDAO.findById(spaceId);
            String msg = "Unit " + fresh.getCode() + " berhasil diperbarui.";
            sendJson(response, HttpServletResponse.SC_OK,
                    "{\"success\":true,\"message\":\"" + escapeJson(msg)
                    + "\",\"data\":" + buildSingleSpaceJson(fresh) + "}");

        } catch (SQLException e) {
            sendJson(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "{\"success\":false,\"message\":\"Error database: " + escapeJson(e.getMessage()) + "\"}");
        }
    }

    /**
     * PATCH /admin/spaces/{id}/status
     * Body JSON: { "status": "available" | "occupied" | "maintenance" }
     */
    private void handleUpdateSpaceStatus(HttpServletRequest request, HttpServletResponse response, String pathInfo)
            throws IOException {

        String idPart = pathInfo.replace("/status", "");
        Long spaceId = parseIdFromPath(idPart);
        if (spaceId == null) {
            sendJson(response, HttpServletResponse.SC_BAD_REQUEST,
                    "{\"success\":false,\"message\":\"ID unit tidak valid.\"}");
            return;
        }

        Map<String, String> body = parseFlatJsonBody(request);
        String newStatus = body.get("status");
        if (newStatus == null || !VALID_SPACE_STATUSES.contains(newStatus.trim().toLowerCase())) {
            sendJson(response, HttpServletResponse.SC_BAD_REQUEST,
                    "{\"success\":false,\"message\":\"Status harus available, occupied, atau maintenance.\"}");
            return;
        }
        newStatus = newStatus.trim().toLowerCase();

        try {
            Space existing = spaceDAO.findById(spaceId);
            if (existing == null) {
                sendJson(response, HttpServletResponse.SC_NOT_FOUND,
                        "{\"success\":false,\"message\":\"Unit tidak ditemukan.\"}");
                return;
            }

            spaceDAO.updateStatus(spaceId, newStatus);
            Space fresh = spaceDAO.findById(spaceId);
            String msg = "Status unit " + fresh.getCode() + " diubah menjadi " + fresh.getStatus() + ".";
            sendJson(response, HttpServletResponse.SC_OK,
                    "{\"success\":true,\"message\":\"" + escapeJson(msg)
                    + "\",\"data\":" + buildSingleSpaceJson(fresh) + "}");

        } catch (SQLException e) {
            sendJson(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "{\"success\":false,\"message\":\"Error database: " + escapeJson(e.getMessage()) + "\"}");
        }
    }

    /**
     * POST /admin/spaces/set-all-available
     */
    private void handleSetAllAvailable(HttpServletResponse response) throws IOException {
        try {
            spaceDAO.setAllAvailable();
            sendJson(response, HttpServletResponse.SC_OK,
                    "{\"success\":true,\"message\":\"Seluruh 88 unit berhasil diatur menjadi tersedia (available).\"}");
        } catch (SQLException e) {
            sendJson(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "{\"success\":false,\"message\":\"Error database: " + escapeJson(e.getMessage()) + "\"}");
        }
    }

    // =========================================================================
    // BAGIAN YUSRIL — Manajemen Transaksi, Verifikasi, Pembatalan, & Export CSV
    // =========================================================================

    private void handleTransaksi(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String today = new SimpleDateFormat("yyyy-MM-dd").format(new Date());
        String monitorDate = request.getParameter("monitor_date");
        if (monitorDate == null || !monitorDate.trim().matches("\\d{4}-\\d{2}-\\d{2}")) {
            monitorDate = today;
        } else {
            monitorDate = monitorDate.trim();
        }

        int page = parseIntOrDefault(request.getParameter("page"), 1);
        String search = request.getParameter("search");
        String statusFilter = request.getParameter("status");
        String partial = request.getParameter("partial");

        boolean isAjax = "XMLHttpRequest".equalsIgnoreCase(request.getHeader("X-Requested-With"))
                || (request.getHeader("Accept") != null && request.getHeader("Accept").contains("application/json"))
                || (partial != null && !partial.trim().isEmpty());

        try {
            if (isAjax) {
                Map<String, Object> payload = new LinkedHashMap<>();
                payload.put("success", true);

                if ("table".equalsIgnoreCase(partial)) {
                    BookingDAO.PaginatedBookings paginated =
                            bookingDAO.findPaginated(page, 10, statusFilter, search);
                    payload.put("paginated", buildPaginatedMap(paginated));
                } else if ("monitor".equalsIgnoreCase(partial)) {
                    payload.put("monitoring_bookings",
                            buildMonitoringBookingsList(bookingDAO.findMonitoringBookingsByDate(monitorDate)));
                    payload.put("spaces", buildMonitoringSpacesList(spaceDAO.findAll()));
                } else {
                    payload.put("summary", bookingDAO.getAdminSummary());
                    payload.put("paginated",
                            buildPaginatedMap(bookingDAO.findPaginated(page, 10, statusFilter, search)));
                    payload.put("monitoring_bookings",
                            buildMonitoringBookingsList(bookingDAO.findMonitoringBookingsByDate(monitorDate)));
                    payload.put("spaces", buildMonitoringSpacesList(spaceDAO.findAll()));
                }

                sendJson(response, HttpServletResponse.SC_OK, gson.toJson(payload));
                return;
            }

            // Render halaman HTML /WEB-INF/views/admin/transaksi.jsp
            Map<String, Object> summary = bookingDAO.getAdminSummary();
            BookingDAO.PaginatedBookings paginated = bookingDAO.findPaginated(page, 10, statusFilter, search);
            List<Booking> monitoringBookings = bookingDAO.findMonitoringBookingsByDate(monitorDate);
            List<Space> allSpaces = spaceDAO.findAll();

            request.setAttribute("totalTransactions", summary.get("total_transactions"));
            request.setAttribute("pendingTransactions", summary.get("pending_transactions"));
            request.setAttribute("verifiedTransactions", summary.get("verified_transactions"));
            request.setAttribute("verifiedRevenue", summary.get("verified_revenue"));
            request.setAttribute("cashCount", summary.get("cash_count"));
            request.setAttribute("cashRevenue", summary.get("cash_revenue"));
            request.setAttribute("noncashCount", summary.get("noncash_count"));
            request.setAttribute("noncashRevenue", summary.get("noncash_revenue"));

            request.setAttribute("monitorDate", monitorDate);
            request.setAttribute("summaryJson", gson.toJson(summary));
            request.setAttribute("paginatedJson", gson.toJson(buildPaginatedMap(paginated)));
            request.setAttribute("monitoringBookingsJson",
                    gson.toJson(buildMonitoringBookingsList(monitoringBookings)));
            request.setAttribute("spacesJson", gson.toJson(buildMonitoringSpacesList(allSpaces)));

            request.getRequestDispatcher("/WEB-INF/views/admin/transaksi.jsp")
                    .forward(request, response);

        } catch (SQLException e) {
            if (isAjax) {
                Map<String, Object> err = new LinkedHashMap<>();
                err.put("success", false);
                err.put("message", "Error database: " + e.getMessage());
                sendJson(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, gson.toJson(err));
            } else {
                throw new ServletException("Gagal memuat halaman Manajemen Transaksi.", e);
            }
        }
    }

    /**
     * PATCH / POST /admin/transaksi/{id}/verify dan /admin/transaksi/{id}/cancel
     */
    private void handleTransaksiAction(HttpServletRequest request, HttpServletResponse response, String pathInfo)
            throws IOException {

        boolean isVerify = pathInfo.endsWith("/verify");
        boolean isCancel = pathInfo.endsWith("/cancel");
        if (!isVerify && !isCancel) {
            sendJson(response, HttpServletResponse.SC_NOT_FOUND,
                    "{\"success\":false,\"message\":\"Endpoint aksi transaksi tidak ditemukan.\"}");
            return;
        }

        String idPart = isVerify ? pathInfo.replace("/verify", "") : pathInfo.replace("/cancel", "");
        Long bookingId = parseIdFromPath(idPart);
        if (bookingId == null) {
            sendJson(response, HttpServletResponse.SC_BAD_REQUEST,
                    "{\"success\":false,\"message\":\"ID transaksi tidak valid.\"}");
            return;
        }

        String today = new SimpleDateFormat("yyyy-MM-dd").format(new Date());
        String monitorDate = request.getParameter("monitor_date");
        if (monitorDate == null || !monitorDate.trim().matches("\\d{4}-\\d{2}-\\d{2}")) {
            monitorDate = today;
        } else {
            monitorDate = monitorDate.trim();
        }
        int page = parseIntOrDefault(request.getParameter("page"), 1);
        String search = request.getParameter("search");
        String statusFilter = request.getParameter("status");

        try {
            Booking result = isVerify
                    ? bookingDAO.verifyBooking(bookingId)
                    : bookingDAO.cancelBooking(bookingId);

            Map<String, Object> payload = new LinkedHashMap<>();
            payload.put("success", true);
            payload.put("message", isVerify
                    ? "Transaksi " + result.getBookingCode() + " berhasil diverifikasi."
                    : "Transaksi " + result.getBookingCode() + " berhasil dibatalkan.");
            payload.put("summary", bookingDAO.getAdminSummary());
            payload.put("paginated",
                    buildPaginatedMap(bookingDAO.findPaginated(page, 10, statusFilter, search)));
            payload.put("monitoring_bookings",
                    buildMonitoringBookingsList(bookingDAO.findMonitoringBookingsByDate(monitorDate)));

            sendJson(response, HttpServletResponse.SC_OK, gson.toJson(payload));

        } catch (IllegalStateException ex) {
            Map<String, Object> err = new LinkedHashMap<>();
            err.put("success", false);
            err.put("message", ex.getMessage());
            try {
                err.put("summary", bookingDAO.getAdminSummary());
                err.put("paginated",
                        buildPaginatedMap(bookingDAO.findPaginated(page, 10, statusFilter, search)));
                err.put("monitoring_bookings",
                        buildMonitoringBookingsList(bookingDAO.findMonitoringBookingsByDate(monitorDate)));
            } catch (SQLException ignored) {
                // Abaikan jika refresh state gagal
            }
            sendJson(response, 409, gson.toJson(err));
        } catch (SQLException e) {
            Map<String, Object> err = new LinkedHashMap<>();
            err.put("success", false);
            err.put("message", "Error database: " + e.getMessage());
            sendJson(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, gson.toJson(err));
        }
    }

    /**
     * GET /admin/transaksi/export — Unduh laporan transaksi format CSV.
     */
    private void handleExportCsv(HttpServletResponse response) throws IOException {
        String dateStamp = new SimpleDateFormat("yyyyMMdd").format(new Date());
        response.setContentType("text/csv; charset=UTF-8");
        response.setCharacterEncoding("UTF-8");
        response.setHeader("Content-Disposition",
                "attachment; filename=\"laporan-transaksi-urbanspace-" + dateStamp + ".csv\"");

        try (PrintWriter out = response.getWriter()) {
            // UTF-8 BOM agar Excel membaca karakter dengan rapi
            out.write('\uFEFF');
            out.println("Kode Booking,Tanggal,Jam Mulai,Jam Selesai,Durasi (Jam),Kode Unit,Nama Ruang,"
                    + "Nama Pemesan,Email,Metode Pembayaran,Provider,Harga Satuan,Poin Digunakan,"
                    + "Total Bayar,Cashback Poin,Status,Waktu Verifikasi,Dibuat Pada");

            List<Booking> all = bookingDAO.findAllForExport();
            for (Booking b : all) {
                Space s = b.getSpace();
                out.println(
                        escapeCsv(b.getBookingCode()) + ","
                        + escapeCsv(b.getBookingDate() != null ? b.getBookingDate().toString() : "") + ","
                        + escapeCsv(formatTimeHHMM(b.getStartTime())) + ","
                        + escapeCsv(formatTimeHHMM(b.getEndTime())) + ","
                        + b.getDuration() + ","
                        + escapeCsv(s != null ? s.getCode() : "") + ","
                        + escapeCsv(s != null ? s.getName() : "") + ","
                        + escapeCsv(b.getCustomerName()) + ","
                        + escapeCsv(b.getCustomerEmail()) + ","
                        + escapeCsv(b.getPaymentMethod()) + ","
                        + escapeCsv(b.getPaymentProvider()) + ","
                        + b.getUnitPrice() + ","
                        + b.getPointsUsed() + ","
                        + b.getTotalPrice() + ","
                        + b.getPointsEarned() + ","
                        + escapeCsv(b.getStatusLabel()) + ","
                        + escapeCsv(b.getVerifiedAt() != null ? b.getVerifiedAt().toString() : "") + ","
                        + escapeCsv(b.getCreatedAt() != null ? b.getCreatedAt().toString() : "")
                );
            }
        } catch (SQLException e) {
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Gagal mengekspor laporan CSV: " + e.getMessage());
        }
    }

    private Map<String, Object> buildPaginatedMap(BookingDAO.PaginatedBookings p) {
        List<Map<String, Object>> items = new ArrayList<>();
        for (BookingDAO.AdminBookingItem item : p.items) {
            Booking b = item.booking;
            Space s = b.getSpace();
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("db_id", b.getId());
            row.put("booking_code", b.getBookingCode());
            row.put("customer_name", b.getCustomerName());
            row.put("customer_email", b.getCustomerEmail());
            row.put("space_name", s != null ? s.getName() : "");
            row.put("space_code", s != null ? s.getCode() : "");
            row.put("unit_id", s != null ? s.getUnitId() : "");
            row.put("date", b.getBookingDate() != null ? b.getBookingDate().toString() : "");
            row.put("start_time", formatTimeHHMM(b.getStartTime()));
            row.put("end_time", formatTimeHHMM(b.getEndTime()));
            row.put("duration", b.getDuration());
            row.put("payment_method", b.getPaymentMethod());
            row.put("payment_provider", b.getPaymentProvider());
            row.put("total_price", b.getTotalPrice());
            row.put("points_used", b.getPointsUsed());
            row.put("points_earned", b.getPointsEarned());
            row.put("status", b.getStatus());
            row.put("status_label", b.getStatusLabel());
            row.put("has_verified_conflict", item.hasVerifiedConflict);
            items.add(row);
        }

        Map<String, Object> meta = new LinkedHashMap<>();
        meta.put("current_page", p.currentPage);
        meta.put("last_page", p.lastPage);
        meta.put("per_page", p.perPage);
        meta.put("total", p.total);
        meta.put("from", p.from);
        meta.put("to", p.to);

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("items", items);
        result.put("pagination", meta);
        return result;
    }

    private List<Map<String, Object>> buildMonitoringBookingsList(List<Booking> bookings) {
        List<Map<String, Object>> list = new ArrayList<>();
        for (Booking b : bookings) {
            Space s = b.getSpace();
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("booking_code", b.getBookingCode());
            row.put("unit_id", s != null ? s.getUnitId() : "");
            row.put("customer_name", b.getCustomerName());
            row.put("date", b.getBookingDate() != null ? b.getBookingDate().toString() : "");
            row.put("start_time", formatTimeHHMM(b.getStartTime()));
            row.put("end_time", formatTimeHHMM(b.getEndTime()));
            row.put("status", b.getStatus());
            list.add(row);
        }
        return list;
    }

    private List<Map<String, Object>> buildMonitoringSpacesList(List<Space> spaces) {
        List<Map<String, Object>> list = new ArrayList<>();
        for (Space s : spaces) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", s.getId());
            row.put("unit_id", s.getUnitId());
            row.put("code", s.getCode());
            row.put("name", s.getName());
            row.put("category", s.getCategory());
            row.put("floor", s.getFloor());
            row.put("physical_status", s.getStatus());
            row.put("status", s.getStatus());
            list.add(row);
        }
        return list;
    }

    private int parseIntOrDefault(String value, int defaultValue) {
        if (value == null || value.trim().isEmpty()) {
            return defaultValue;
        }
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    private String formatTimeHHMM(java.sql.Time time) {
        if (time == null) {
            return "00:00";
        }
        String s = time.toString();
        return s.length() >= 5 ? s.substring(0, 5) : s;
    }

    private String escapeCsv(String value) {
        if (value == null) {
            return "\"\"";
        }
        return "\"" + value.replace("\"", "\"\"") + "\"";
    }

    // =========================================================================
    // Helper JSON & Parsing Sederhana (tanpa library eksternal)
    // =========================================================================

    private Long parseIdFromPath(String pathInfo) {
        if (pathInfo == null) {
            return null;
        }
        String cleaned = pathInfo.replaceAll("^/+|/+$", "");
        try {
            return Long.parseLong(cleaned);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private Map<String, String> parseFlatJsonBody(HttpServletRequest request) throws IOException {
        request.setCharacterEncoding("UTF-8");
        StringBuilder raw = new StringBuilder();
        try (BufferedReader reader = request.getReader()) {
            String line;
            while ((line = reader.readLine()) != null) {
                raw.append(line);
            }
        }

        Map<String, String> result = new HashMap<>();
        String json = raw.toString().trim();
        if (json.startsWith("{") && json.endsWith("}")) {
            json = json.substring(1, json.length() - 1).trim();
        }
        if (json.isEmpty()) {
            return result;
        }

        // Split berdasarkan koma yang tidak berada di dalam tanda kutip
        String[] pairs = json.split(",(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)");
        for (String pair : pairs) {
            int colonIdx = pair.indexOf(':');
            if (colonIdx == -1) {
                continue;
            }
            String key = stripQuotes(pair.substring(0, colonIdx).trim());
            String val = pair.substring(colonIdx + 1).trim();
            if ("null".equalsIgnoreCase(val)) {
                result.put(key, null);
            } else {
                result.put(key, unescapeJson(stripQuotes(val)));
            }
        }
        return result;
    }

    private String stripQuotes(String s) {
        if (s.length() >= 2 && s.startsWith("\"") && s.endsWith("\"")) {
            return s.substring(1, s.length() - 1);
        }
        return s;
    }

    private String unescapeJson(String s) {
        return s.replace("\\\"", "\"")
                .replace("\\n", "\n")
                .replace("\\r", "\r")
                .replace("\\t", "\t")
                .replace("\\\\", "\\");
    }

    private String buildSpacesJson(List<Space> spaces) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < spaces.size(); i++) {
            if (i > 0) {
                sb.append(",");
            }
            sb.append(buildSingleSpaceJson(spaces.get(i)));
        }
        sb.append("]");
        return sb.toString();
    }

    private String buildSingleSpaceJson(Space s) {
        String facilitiesJson = (s.getFacilities() == null)
                ? "null"
                : "\"" + escapeJson(s.getFacilities()) + "\"";
        return "{"
                + "\"id\":" + s.getId() + ","
                + "\"unit_id\":\"" + escapeJson(s.getUnitId()) + "\","
                + "\"code\":\"" + escapeJson(s.getCode()) + "\","
                + "\"name\":\"" + escapeJson(s.getName()) + "\","
                + "\"category\":\"" + escapeJson(s.getCategory()) + "\","
                + "\"floor\":\"" + escapeJson(s.getFloor()) + "\","
                + "\"price\":" + s.getPrice() + ","
                + "\"status\":\"" + escapeJson(s.getStatus()) + "\","
                + "\"facilities\":" + facilitiesJson
                + "}";
    }

    private void sendJson(HttpServletResponse response, int statusCode, String jsonBody)
            throws IOException {
        response.setStatus(statusCode);
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.getWriter().print(jsonBody);
    }

    private String escapeJson(String value) {
        if (value == null) {
            return "";
        }
        return value
                .replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\r", "\\r")
                .replace("\n", "\\n")
                .replace("\t", "\\t");
    }
}
