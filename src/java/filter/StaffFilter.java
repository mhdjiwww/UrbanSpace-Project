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
 * Filter otorisasi staff/admin (pengganti middleware EnsureUserIsStaff di Laravel).
 * Hanya pengguna dengan role 'staff' / 'admin' yang boleh mengakses /admin/*.
 */
@WebFilter(filterName = "StaffFilter", urlPatterns = {
    "/admin/*"
})
public class StaffFilter implements Filter {

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        // Tidak ada inisialisasi khusus
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse res = (HttpServletResponse) response;
        HttpSession session = req.getSession(false);

        User currentUser = (session != null) ? (User) session.getAttribute("user") : null;

        if (currentUser == null) {
            res.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        if (!currentUser.isStaff()) {
            res.sendError(HttpServletResponse.SC_FORBIDDEN, "Akses ditolak. Halaman ini khusus staff/admin.");
            return;
        }

        chain.doFilter(request, response);
    }

    @Override
    public void destroy() {
        // Tidak ada resource yang perlu dilepas
    }
}
