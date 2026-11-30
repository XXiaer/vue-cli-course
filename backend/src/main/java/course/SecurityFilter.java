package course;

import java.io.IOException;
import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.auth0.jwt.exceptions.JWTVerificationException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.web.filter.OncePerRequestFilter;

class SecurityFilter extends OncePerRequestFilter {
    static final String CURRENT_USER = "currentUser";
    static final String CURRENT_ROLE = "currentRole";

    private final JwtUtils jwt;
    private final ObjectMapper json;
    private final UserServiceImpl users;

    SecurityFilter(JwtUtils jwt, ObjectMapper json, UserServiceImpl users) {
        this.jwt = jwt;
        this.json = json;
        this.users = users;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String uri = request.getRequestURI();
        String userPath = request.getContextPath() + "/api/user/";
        return HttpMethod.POST.matches(request.getMethod())
                && (uri.equals(userPath + "login") || uri.equals(userPath + "register"));
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        String authorization = request.getHeader(JwtUtils.AUTHORIZATION_HEADER);
        Long userId = getUserId(authorization);
        UserPo user = userId == null ? null : users.findActiveUser(userId);
        if (user == null) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
            response.setCharacterEncoding("UTF-8");
            json.writeValue(response.getOutputStream(), Result.fail("未授权，请重新登录"));
            return;
        }
        request.setAttribute(CURRENT_USER, userId);
        request.setAttribute(CURRENT_ROLE, user.getRole());
        chain.doFilter(request, response);
    }

    private Long getUserId(String authorization) {
        if (authorization == null || !authorization.startsWith(JwtUtils.TOKEN_PREFIX)) {
            return null;
        }
        try {
            return jwt.getUserId(authorization.substring(JwtUtils.TOKEN_PREFIX.length()));
        } catch (JWTVerificationException invalidToken) {
            return null;
        }
    }
}
