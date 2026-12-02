package com.lostfound.web;

import com.lostfound.exception.InvalidInputException;
import com.lostfound.model.Person;
import com.lostfound.model.Student;
import com.lostfound.service.AuthService;
import com.lostfound.util.JsonUtil;
import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;
import java.util.Map;

/**
 * COLLEGE LOST AND FOUND PORTAL
 * HTTP handler for authentication routes (/api/auth/*).
 */
public class AuthHandler extends BaseHandler {
    public AuthHandler(AuthService authService) {
        super(authService);
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        String path = exchange.getRequestURI().getPath();
        String method = exchange.getRequestMethod();

        try {
            if ("POST".equalsIgnoreCase(method) && "/api/auth/register".equals(path)) {
                Map<String, String> body = JsonUtil.parseObject(readRequestBody(exchange));
                Student student = authService.registerStudent(
                        body.get("rollNumber"),
                        body.get("name"),
                        body.get("department"),
                        body.get("password")
                );
                String token = authService.loginStudent(student.getRollNumber(), student.getPassword());
                sendJson(exchange, 201, buildUserSessionJson(token, student));
            } else if ("POST".equalsIgnoreCase(method) && "/api/auth/login".equals(path)) {
                Map<String, String> body = JsonUtil.parseObject(readRequestBody(exchange));
                String token = authService.loginStudent(body.get("rollNumber"), body.get("password"));
                Person user = authService.getPersonByToken(token);
                sendJson(exchange, 200, buildUserSessionJson(token, user));
            } else if ("POST".equalsIgnoreCase(method) && "/api/auth/admin-login".equals(path)) {
                Map<String, String> body = JsonUtil.parseObject(readRequestBody(exchange));
                String token = authService.loginAdmin(body.get("password"));
                Person admin = authService.getPersonByToken(token);
                sendJson(exchange, 200, buildUserSessionJson(token, admin));
            } else if ("POST".equalsIgnoreCase(method) && "/api/auth/logout".equals(path)) {
                String token = exchange.getRequestHeaders().getFirst("X-Auth-Token");
                authService.logout(token);
                sendJson(exchange, 200, JsonUtil.messageJson("Logged out successfully."));
            } else if ("GET".equalsIgnoreCase(method) && "/api/auth/me".equals(path)) {
                Person user = getAuthenticatedUser(exchange);
                if (user == null) {
                    sendError(exchange, 401, "Session expired or invalid. Please log in again.");
                    return;
                }
                String token = exchange.getRequestHeaders().getFirst("X-Auth-Token");
                sendJson(exchange, 200, buildUserSessionJson(token, user));
            } else {
                sendError(exchange, 404, "Auth endpoint not found.");
            }
        } catch (InvalidInputException e) {
            sendError(exchange, 400, e.getMessage());
        } catch (Exception e) {
            sendError(exchange, 500, "Server error: " + e.getMessage());
        }
    }

    private String buildUserSessionJson(String token, Person person) {
        String dept = (person instanceof Student) ? ((Student) person).getDepartment() : "Administration";
        return "{"
                + "\"token\":" + JsonUtil.quote(token) + ","
                + "\"id\":" + JsonUtil.quote(person.getId()) + ","
                + "\"name\":" + JsonUtil.quote(person.getName()) + ","
                + "\"role\":" + JsonUtil.quote(person.getRole()) + ","
                + "\"department\":" + JsonUtil.quote(dept)
                + "}";
    }
}
