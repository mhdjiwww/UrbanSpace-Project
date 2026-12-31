/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package servlet;

/**
 *
 * @author Jiwa
 */
import dao.UserDAO;
import java.io.IOException;
import java.sql.SQLException;
import java.util.Locale;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import model.User;

/**
 * Menangani login, registrasi customer, dan logout.
 */
@WebServlet(urlPatterns = {"/login", "/register", "/logout"})
public class AuthServlet extends HttpServlet {

    private final UserDAO userDAO = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        String path = request.getServletPath();

        // Logout melalui GET
        if ("/logout".equals(path)) {
            handleLogout(request, response);
            return;
        }

        // Registrasi hanya diproses melalui POST
        if ("/register".equals(path)) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        // Cek session pengguna
        HttpSession session = request.getSession(false);

        User currentUser = session == null
                ? null
                : (User) session.getAttribute("user");

        if (currentUser != null) {
            redirectAfterLogin(request, response, currentUser);
            return;
        }

        // Menampilkan pesan sukses registrasi
        if (session != null) {
            Object success = session.getAttribute("authSuccess");

            if (success != null) {
                request.setAttribute("success", success);
                session.removeAttribute("authSuccess");
            }
        }

        request.getRequestDispatcher(
                "/WEB-INF/views/pages/login.jsp"
        ).forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        String path = request.getServletPath();

        switch (path) {
            case "/login":
                handleLogin(request, response);
                break;

            case "/register":
                handleRegister(request, response);
                break;

            case "/logout":
                handleLogout(request, response);
                break;

            default:
                response.sendError(
                        HttpServletResponse.SC_NOT_FOUND
                );
        }
    }

    // =========================
    // LOGIN
    // =========================

    private void handleLogin(HttpServletRequest request,
                             HttpServletResponse response)
            throws ServletException, IOException {

        String email = trim(request.getParameter("email"));
        String password = request.getParameter("password");
        String requestedRole = trim(
                request.getParameter("role")
        ).toLowerCase(Locale.ROOT);

        if (email.isEmpty()
                || password == null
                || password.isEmpty()
                || !("customer".equals(requestedRole)
                || "staff".equals(requestedRole))) {

            showLoginError(
                    request,
                    response,
                    "Email, password, dan jenis akun wajib diisi.",
                    email,
                    requestedRole
            );
            return;
        }

        try {
            User user = userDAO.authenticate(email, password);

            if (user == null) {
                showLoginError(
                        request,
                        response,
                        "Email atau password salah.",
                        email,
                        requestedRole
                );
                return;
            }

            boolean isStaff = user.isStaff();

            if (("staff".equals(requestedRole) && !isStaff)
                    || ("customer".equals(requestedRole) && isStaff)) {

                showLoginError(
                        request,
                        response,
                        "Jenis akun tidak sesuai. Pilih tab login yang benar.",
                        email,
                        requestedRole
                );
                return;
            }

            // Hapus session lama untuk mencegah session fixation
            HttpSession oldSession = request.getSession(false);

            if (oldSession != null) {
                oldSession.invalidate();
            }

            // Buat session baru
            HttpSession session = request.getSession(true);

            session.setAttribute("user", user);
            session.setMaxInactiveInterval(30 * 60);

            redirectAfterLogin(request, response, user);

        } catch (SQLException ex) {
            log("Gagal memproses login", ex);

            showLoginError(
                    request,
                    response,
                    "Terjadi masalah saat mengakses database. Coba lagi.",
                    email,
                    requestedRole
            );
        }
    }

    // =========================
    // REGISTER
    // =========================

    private void handleRegister(HttpServletRequest request,
                                HttpServletResponse response)
            throws ServletException, IOException {

        String name = trim(request.getParameter("name"));
        String email = trim(request.getParameter("email"));

        String password = request.getParameter("password");

        String confirmation = request.getParameter(
                "password_confirmation"
        );

        String error = null;

        if (name.isEmpty()
                || email.isEmpty()
                || password == null
                || confirmation == null) {

            error = "Semua field wajib diisi.";

        } else if (name.length() > 255) {

            error = "Nama maksimal 255 karakter.";

        } else if (!email.matches(
                "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"
        ) || email.length() > 255) {

            error = "Format email tidak valid.";

        } else if (password.length() < 8) {

            error = "Password minimal 8 karakter.";

        } else if (!password.equals(confirmation)) {

            error = "Konfirmasi password tidak cocok.";
        }

        if (error != null) {
            showRegisterError(
                    request,
                    response,
                    error,
                    name,
                    email
            );
            return;
        }

        try {
            // Cek apakah email sudah terdaftar
            if (userDAO.emailExists(email)) {

                showRegisterError(
                        request,
                        response,
                        "Email sudah terdaftar. Gunakan email lain atau login.",
                        name,
                        email
                );
                return;
            }

            // Buat akun customer baru
            userDAO.createCustomer(name, email, password);

            HttpSession session = request.getSession();

            session.setAttribute(
                    "authSuccess",
                    "Registrasi berhasil. Silakan login dengan akun baru."
            );

            response.sendRedirect(
                    request.getContextPath() + "/login"
            );

        } catch (SQLException ex) {

            log("Gagal melakukan registrasi", ex);

            String message = ex.getErrorCode() == 1062
                    ? "Email sudah terdaftar. Gunakan email lain atau login."
                    : "Registrasi gagal karena masalah database. Coba lagi.";

            showRegisterError(
                    request,
                    response,
                    message,
                    name,
                    email
            );
        }
    }

    // =========================
    // LOGOUT
    // =========================

    private void handleLogout(HttpServletRequest request,
                              HttpServletResponse response)
            throws IOException {

        HttpSession session = request.getSession(false);

        if (session != null) {
            session.invalidate();
        }

        response.sendRedirect(
                request.getContextPath() + "/beranda"
        );
    }

    // =========================
    // LOGIN ERROR
    // =========================

    private void showLoginError(HttpServletRequest request,
                                HttpServletResponse response,
                                String message,
                                String email,
                                String role)
            throws ServletException, IOException {

        request.setAttribute("error", message);
        request.setAttribute("oldEmail", email);
        request.setAttribute("oldRole", role);

        request.getRequestDispatcher(
                "/WEB-INF/views/pages/login.jsp"
        ).forward(request, response);
    }

    // =========================
    // REGISTER ERROR
    // =========================

    private void showRegisterError(HttpServletRequest request,
                                   HttpServletResponse response,
                                   String message,
                                   String name,
                                   String email)
            throws ServletException, IOException {

        request.setAttribute("registerError", message);
        request.setAttribute("formType", "register");
        request.setAttribute("oldName", name);
        request.setAttribute("oldEmail", email);

        request.getRequestDispatcher(
                "/WEB-INF/views/pages/login.jsp"
        ).forward(request, response);
    }

    // =========================
    // REDIRECT ROLE
    // =========================

    private void redirectAfterLogin(HttpServletRequest request,
                                    HttpServletResponse response,
                                    User user)
            throws IOException {

        String destination = user.isStaff()
                ? "/admin/dashboard"
                : "/beranda";

        response.sendRedirect(
                request.getContextPath() + destination
        );
    }

    // =========================
    // HELPER
    // =========================

    private String trim(String value) {
        return value == null ? "" : value.trim();
    }
}
