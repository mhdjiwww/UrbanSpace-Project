package filter;

import java.io.IOException;
import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import model.User;

/**
 * Filter autentikasi untuk halaman customer.
 * Memastikan pengguna sudah login dan memiliki role customer.
 */
@WebFilter(filterName = "AuthFilter", urlPatterns = {
    "/reservasi",
    "/reservasi/*",
    "/konfirmasi",
    "/konfirmasi/*",
    "/riwayat-booking",
    "/riwayat-booking/*"
})
public class AuthFilter implements Filter {

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        // Tidak ada inisialisasi khusus
    }

    @Override
    public void doFilter(ServletRequest request,
                         ServletResponse response,
                         FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse res = (HttpServletResponse) response;

        HttpSession session = req.getSession(false);

        User currentUser = (session != null)
                ? (User) session.getAttribute("user")
                : null;

        // Pengguna belum login
        if (currentUser == null) {
            res.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        // Hanya customer yang boleh mengakses halaman customer
        if (!currentUser.isCustomer()) {
            res.sendRedirect(req.getContextPath() + "/admin/dashboard");
            return;
        }

        // Pengguna lolos validasi
        chain.doFilter(request, response);
    }

    @Override
    public void destroy() {
        // Tidak ada resource yang perlu dilepas
    }
}
