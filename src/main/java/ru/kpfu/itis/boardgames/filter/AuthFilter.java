package ru.kpfu.itis.boardgames.filter;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import ru.kpfu.itis.boardgames.model.User;

import java.io.IOException;

@WebFilter("/*")
public class AuthFilter implements Filter {

    @Override
    public void doFilter(ServletRequest servletRequest,
                         ServletResponse servletResponse,
                         FilterChain filterChain)
            throws IOException, ServletException {

        HttpServletRequest req = (HttpServletRequest) servletRequest;
        HttpServletResponse resp = (HttpServletResponse) servletResponse;

        HttpSession session = req.getSession(false);
        String path = req.getRequestURI();
        String context = req.getContextPath();
        String method = req.getMethod();

        User currentUser = (session != null)
                ? (User) session.getAttribute("currentUser")
                : null;

        boolean loggedIn = (currentUser != null);

        if (loggedIn) {
            req.setAttribute("currentUser", currentUser);
        }

        // ---------- PUBLIC (доступно всем) ----------
        boolean isAuthPage =
                path.equals(context + "/login") ||
                        path.equals(context + "/register");

        boolean isPublic =
                path.equals(context + "/") ||
                        path.startsWith(context + "/static/") ||
                        path.startsWith(context + "/uploads/");

        // ---------- POST-only endpoints ----------
        boolean isPostOnlyPath =
                path.equals(context + "/bookingscreate") ||
                        path.equals(context + "/gamesdeleteedit") ||
                        path.equals(context + "/categoriesadd");   // ← AJAX добавление категорий

        // ---------- ЛОГИКА НЕАВТОРИЗОВАННОГО ----------
        if (!loggedIn) {

            // Разрешаем login/register/static/uploads
            if (isAuthPage || isPublic) {
                filterChain.doFilter(req, resp);
                return;
            }

            // Запрещаем GET на POST-only
            if (isPostOnlyPath && !method.equals("POST")) {
                resp.sendRedirect(context + "/login");
                return;
            }

            // Разрешаем POST на POST-only
            if (isPostOnlyPath && method.equals("POST")) {
                filterChain.doFilter(req, resp);
                return;
            }

            // Всё остальное — запрещаем без логина
            resp.sendRedirect(context + "/login");
            return;
        }

        // ---------- ЛОГИКА АВТОРИЗОВАННОГО ----------

        // Запрещаем GET на POST-only
        if (isPostOnlyPath && !method.equals("POST")) {
            resp.sendRedirect(context + "/games");
            return;
        }

        // Всё норм
        filterChain.doFilter(req, resp);
    }
}
