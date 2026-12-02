package com.lostfound.web;

import com.lostfound.model.FoundItem;
import com.lostfound.model.Item;
import com.lostfound.model.Person;
import com.lostfound.service.AuthService;
import com.lostfound.util.JsonUtil;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

/**
 * COLLEGE LOST AND FOUND PORTAL
 * Shared HTTP helper methods for JSON API route handlers.
 */
public abstract class BaseHandler implements HttpHandler {
    protected final AuthService authService;

    protected BaseHandler(AuthService authService) {
        this.authService = authService;
    }

    protected String readRequestBody(HttpExchange exchange) throws IOException {
        InputStream in = exchange.getRequestBody();
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] buffer = new byte[1024];
        int bytesRead;
        while ((bytesRead = in.read(buffer)) != -1) {
            out.write(buffer, 0, bytesRead);
        }
        return new String(out.toByteArray(), StandardCharsets.UTF_8);
    }

    protected void sendJson(HttpExchange exchange, int statusCode, String jsonBody) throws IOException {
        byte[] bytes = jsonBody.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
        exchange.getResponseHeaders().set("Cache-Control", "no-store");
        exchange.sendResponseHeaders(statusCode, bytes.length);
        try (OutputStream out = exchange.getResponseBody()) {
            out.write(bytes);
        }
    }

    protected void sendError(HttpExchange exchange, int statusCode, String message) throws IOException {
        sendJson(exchange, statusCode, JsonUtil.errorJson(message));
    }

    protected Person getAuthenticatedUser(HttpExchange exchange) {
        String token = exchange.getRequestHeaders().getFirst("X-Auth-Token");
        if (token == null || token.trim().isEmpty()) {
            String auth = exchange.getRequestHeaders().getFirst("Authorization");
            if (auth != null && auth.startsWith("Bearer ")) {
                token = auth.substring(7);
            }
        }
        return authService.getPersonByToken(token);
    }

    protected Map<String, String> parseQueryParams(String rawQuery) {
        Map<String, String> params = new HashMap<>();
        if (rawQuery == null || rawQuery.trim().isEmpty()) {
            return params;
        }
        String[] pairs = rawQuery.split("&");
        for (String pair : pairs) {
            int idx = pair.indexOf('=');
            try {
                if (idx > 0) {
                    String key = URLDecoder.decode(pair.substring(0, idx), StandardCharsets.UTF_8.name());
                    String value = URLDecoder.decode(pair.substring(idx + 1), StandardCharsets.UTF_8.name());
                    params.put(key, value);
                }
            } catch (Exception ignored) {
            }
        }
        return params;
    }

    protected String itemToJson(Item item, boolean canClaim, boolean alreadyClaimed, boolean isOwnReport) {
        String handedOverAt = (item instanceof FoundItem) ? ((FoundItem) item).getHandedOverAt() : "";
        return "{"
                + "\"itemId\":" + JsonUtil.quote(item.getItemId()) + ","
                + "\"itemType\":" + JsonUtil.quote(item.getItemType()) + ","
                + "\"itemName\":" + JsonUtil.quote(item.getItemName()) + ","
                + "\"category\":" + JsonUtil.quote(item.getCategory()) + ","
                + "\"location\":" + JsonUtil.quote(item.getLocation()) + ","
                + "\"date\":" + JsonUtil.quote(item.getDate()) + ","
                + "\"description\":" + JsonUtil.quote(item.getDescription()) + ","
                + "\"contactNumber\":" + JsonUtil.quote(item.getContactNumber()) + ","
                + "\"reportedBy\":" + JsonUtil.quote(item.getReportedBy()) + ","
                + "\"status\":" + JsonUtil.quote(item.getStatus()) + ","
                + "\"handedOverAt\":" + JsonUtil.quote(handedOverAt) + ","
                + "\"summary\":" + JsonUtil.quote(item.getSummary()) + ","
                + "\"canClaim\":" + canClaim + ","
                + "\"alreadyClaimed\":" + alreadyClaimed + ","
                + "\"isOwnReport\":" + isOwnReport
                + "}";
    }
}
