package com.unimindwell.filter;

import com.unimindwell.entity.User;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

@WebFilter("/*")
public class AuthenticationFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request,
                         ServletResponse response,
                         FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest req =
                (HttpServletRequest) request;

        HttpServletResponse resp =
                (HttpServletResponse) response;

        String path = req.getRequestURI();

        if (path.contains("/login")
                || path.contains("/register")
                || path.contains("/css/")
                || path.contains("/js/")
                || path.contains("/images/")) {

            chain.doFilter(request, response);
            return;
        }

        HttpSession session = req.getSession(false);

        if (session == null ||
                session.getAttribute("loggedUser") == null) {

            resp.sendRedirect(req.getContextPath() + "/login");

            return;
        }

        chain.doFilter(request, response);

    }
}