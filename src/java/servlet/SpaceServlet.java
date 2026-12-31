package servlet;

import dao.SpaceDAO;
import java.io.IOException;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Map;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import model.Booking;
import model.Space;
import model.User;

/**
 * Servlet untuk halaman katalog/denah interaktif (/fasilitas)
 * dan API JSON ketersediaan real-time 88 unit (/fasilitas/availability).
 */
@WebServlet(name = "SpaceServlet", urlPatterns = {"/fasilitas", "/fasilitas/availability"})
public class SpaceServlet extends HttpServlet {

    private final SpaceDAO spaceDAO = new SpaceDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String path = request.getServletPath();

        if ("/fasilitas/availability".equals(path)) {
            handleAvailability(request, response);
            return;
        }

        // Halaman denah interaktif pelanggan (/fasilitas)
        String today = new SimpleDateFormat("yyyy-MM-dd").format(new Date());
        request.setAttribute("defaultDate", today);
        request.getRequestDispatcher("/WEB-INF/views/pages/fasilitas.jsp")
                .forward(request, response);
    }

    /**
     * Endpoint JSON: GET /fasilitas/availability?date=YYYY-MM-DD&start_time=HH:MM&duration=2
     */
    private void handleAvailability(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        String today = new SimpleDateFormat("yyyy-MM-dd").format(new Date());
        String date = paramOrDefault(request.getParameter("date"), today);
        String startTime = paramOrDefault(request.getParameter("start_time"), "08:00");
        int duration = parseDuration(request.getParameter("duration"), 1);

        // Normalisasi format waktu "HH:MM" -> startHour & endHour
        int startHour = parseStartHour(startTime, 8);
        int endHour = Math.min(23, startHour + duration);

        String startShort = pad2(startHour) + ":00";
        String endShort = pad2(endHour) + ":00";
        String startFormatted = startShort + ":00";
        String endFormatted = endShort + ":00";

        // Cek apakah pengguna yang meminta adalah staff/admin (untuk privasi data booking)
        HttpSession session = request.getSession(false);
        User currentUser = (session != null) ? (User) session.getAttribute("user") : null;
        boolean isStaff = (currentUser != null && currentUser.isStaff());

        try {
            List<Space> spaces = spaceDAO.findAll();
            Map<Long, List<Booking>> overlapping = spaceDAO.findOverlappingBookings(
                    date, startFormatted, endFormatted
            );

            int availableCount = 0;
            int pendingCount = 0;
            int occupiedCount = 0;
            int maintenanceCount = 0;

            StringBuilder spacesJson = new StringBuilder("[");

            for (int i = 0; i < spaces.size(); i++) {
                Space space = spaces.get(i);
                List<Booking> unitBookings = overlapping.getOrDefault(
                        space.getId(), Collections.<Booking>emptyList()
                );

                Booking verifiedBooking = null;
                Booking pendingBooking = null;

                for (Booking b : unitBookings) {
                    if ("verified".equalsIgnoreCase(b.getStatus()) && verifiedBooking == null) {
                        verifiedBooking = b;
                    } else if (("waiting_verification".equalsIgnoreCase(b.getStatus())
                            || "pending_payment".equalsIgnoreCase(b.getStatus()))
                            && pendingBooking == null) {
                        pendingBooking = b;
                    }
                }

                // Prioritas status efektif di denah:
                // 1. maintenance (fisik rusak/perawatan)
                // 2. occupied (fisik dipakai admin atau ada booking verified)
                // 3. pending (sedang dipesan / menunggu bayar atau verifikasi)
                // 4. available (bebas dipesan)
                String effectiveStatus;
                String bookingStatus = null;
                Booking activeBooking = null;

                if ("maintenance".equalsIgnoreCase(space.getStatus())) {
                    effectiveStatus = "maintenance";
                    maintenanceCount++;
                } else if ("occupied".equalsIgnoreCase(space.getStatus()) || verifiedBooking != null) {
                    effectiveStatus = "occupied";
                    bookingStatus = (verifiedBooking != null) ? "verified" : "manual_occupied";
                    activeBooking = verifiedBooking;
                    occupiedCount++;
                } else if (pendingBooking != null) {
                    effectiveStatus = "pending";
                    bookingStatus = pendingBooking.getStatus();
                    activeBooking = pendingBooking;
                    pendingCount++;
                } else {
                    effectiveStatus = "available";
                    availableCount++;
                }

                if (i > 0) {
                    spacesJson.append(",");
                }

                spacesJson.append("{")
                        .append("\"id\":").append(space.getId()).append(",")
                        .append("\"unit_id\":\"").append(escapeJson(space.getUnitId())).append("\",")
                        .append("\"code\":\"").append(escapeJson(space.getCode())).append("\",")
                        .append("\"name\":\"").append(escapeJson(space.getName())).append("\",")
                        .append("\"category\":\"").append(escapeJson(space.getCategory())).append("\",")
                        .append("\"floor\":\"").append(escapeJson(space.getFloor())).append("\",")
                        .append("\"price\":").append(space.getPrice()).append(",")
                        .append("\"facilities\":").append(jsonNullableString(space.getFacilities())).append(",")
                        .append("\"physical_status\":\"").append(escapeJson(space.getStatus())).append("\",")
                        .append("\"booking_status\":").append(jsonNullableString(bookingStatus)).append(",")
                        .append("\"effective_status\":\"").append(effectiveStatus).append("\",")
                        .append("\"is_available\":").append("available".equals(effectiveStatus)).append(",")
                        .append("\"active_booking\":").append(buildActiveBookingJson(activeBooking, isStaff))
                        .append("}");
            }
            spacesJson.append("]");

            StringBuilder json = new StringBuilder();
            json.append("{")
                .append("\"meta\":{")
                    .append("\"date\":\"").append(escapeJson(date)).append("\",")
                    .append("\"start_time\":\"").append(startShort).append("\",")
                    .append("\"end_time\":\"").append(endShort).append("\",")
                    .append("\"duration\":").append(duration)
                .append("},")
                .append("\"summary\":{")
                    .append("\"total\":").append(spaces.size()).append(",")
                    .append("\"available\":").append(availableCount).append(",")
                    .append("\"pending\":").append(pendingCount).append(",")
                    .append("\"occupied\":").append(occupiedCount).append(",")
                    .append("\"maintenance\":").append(maintenanceCount)
                .append("},")
                .append("\"spaces\":").append(spacesJson)
                .append("}");

            response.getWriter().print(json.toString());

        } catch (SQLException e) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            response.getWriter().print("{\"error\":\"Gagal mengambil data ketersediaan: "
                    + escapeJson(e.getMessage()) + "\"}");
        }
    }

    private String buildActiveBookingJson(Booking booking, boolean isStaff) {
        if (booking == null) {
            return "null";
        }
        String startStr = (booking.getStartTime() != null)
                ? booking.getStartTime().toString().substring(0, 5) : "";
        String endStr = (booking.getEndTime() != null)
                ? booking.getEndTime().toString().substring(0, 5) : "";

        StringBuilder sb = new StringBuilder("{");
        if (isStaff) {
            sb.append("\"booking_code\":\"").append(escapeJson(booking.getBookingCode())).append("\",");
            sb.append("\"customer_name\":\"").append(escapeJson(booking.getCustomerName())).append("\",");
        }
        sb.append("\"start_time\":\"").append(escapeJson(startStr)).append("\",");
        sb.append("\"end_time\":\"").append(escapeJson(endStr)).append("\",");
        sb.append("\"status\":\"").append(escapeJson(booking.getStatus())).append("\"");
        sb.append("}");
        return sb.toString();
    }

    private String paramOrDefault(String value, String defaultValue) {
        return (value != null && !value.trim().isEmpty()) ? value.trim() : defaultValue;
    }

    private int parseDuration(String raw, int defaultValue) {
        if (raw == null || raw.trim().isEmpty()) {
            return defaultValue;
        }
        try {
            int val = Integer.parseInt(raw.trim());
            if (val < 1) return 1;
            if (val > 9) return 9;
            return val;
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    private int parseStartHour(String timeStr, int defaultHour) {
        try {
            String hourPart = timeStr.contains(":") ? timeStr.split(":")[0] : timeStr;
            int h = Integer.parseInt(hourPart.trim());
            if (h < 0 || h > 23) return defaultHour;
            return h;
        } catch (NumberFormatException e) {
            return defaultHour;
        }
    }

    private String pad2(int value) {
        return (value < 10 ? "0" : "") + value;
    }

    private String jsonNullableString(String value) {
        if (value == null) {
            return "null";
        }
        return "\"" + escapeJson(value) + "\"";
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
