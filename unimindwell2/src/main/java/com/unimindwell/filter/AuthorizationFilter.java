package com.unimindwell.filter;

import com.unimindwell.entity.User;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.*;

import java.io.IOException;

@WebFilter("/*")
public class AuthorizationFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request,
                         ServletResponse response,
                         FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest req =
                (HttpServletRequest) request;

        HttpServletResponse resp =
                (HttpServletResponse) response;

        HttpSession session = req.getSession(false);

        if (session != null &&
                session.getAttribute("loggedUser") != null) {

            User user =
                    (User) session.getAttribute("loggedUser");

            String path = req.getRequestURI();

            if (path.contains("/admin")
                    && !user.getRole().equals("ADMIN")) {

                resp.sendRedirect(req.getContextPath());

                return;

            }

            if (path.contains("/student")
                    && !user.getRole().equals("STUDENT")) {

                resp.sendRedirect(req.getContextPath());

                return;

            }

            if (path.contains("/counsellor")
                    && !user.getRole().equals("COUNSELLOR")) {

                resp.sendRedirect(req.getContextPath());

                return;

            }

        }

        chain.doFilter(request, response);

    }

}