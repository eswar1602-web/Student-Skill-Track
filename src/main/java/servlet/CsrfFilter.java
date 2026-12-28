package servlet;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * Synchronizer-token CSRF protection. Every session gets a random token, exposed to JSPs as
 * ${sessionScope.csrfToken}; every POST must send it back in the "_csrf" form field.
 */
@WebFilter("/*")
public class CsrfFilter implements Filter {
    static final String SESSION_KEY = "csrfToken";
    static final String PARAM = "_csrf";
    private static final SecureRandom RANDOM = new SecureRandom();

    @Override public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;
        resp.setHeader("X-Content-Type-Options","nosniff");
        resp.setHeader("X-Frame-Options","DENY");
        resp.setHeader("Referrer-Policy","strict-origin-when-cross-origin");
        resp.setHeader("Permissions-Policy","camera=(), microphone=(), geolocation=()");
        HttpSession session = req.getSession();
        String expected = (String) session.getAttribute(SESSION_KEY);
        boolean fresh = expected == null;
        if (fresh) {
            byte[] bytes = new byte[32]; RANDOM.nextBytes(bytes);
            expected = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
            session.setAttribute(SESSION_KEY, expected);
        }
        if ("POST".equalsIgnoreCase(req.getMethod())) {
            String sent = req.getParameter(PARAM);
            if (fresh || sent == null || !MessageDigest.isEqual(expected.getBytes(StandardCharsets.UTF_8), sent.getBytes(StandardCharsets.UTF_8))) {
                // Usually an expired session or a form left open too long; let the user simply retry.
                session.setAttribute("flash", "Your session expired. Please try again.");
                resp.sendRedirect(req.getRequestURI());
                return;
            }
        }
        chain.doFilter(request, response);
    }
}
