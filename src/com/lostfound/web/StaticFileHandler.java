package com.lostfound.web;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;

/**
 * COLLEGE LOST AND FOUND PORTAL
 * Serves static HTML, CSS, and JavaScript files from the web/ directory.
 */
public class StaticFileHandler implements HttpHandler {
    private final File webRoot;

    public StaticFileHandler(String webDirectoryPath) {
        this.webRoot = new File(webDirectoryPath).getAbsoluteFile();
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendNotFound(exchange);
            return;
        }

        String path = exchange.getRequestURI().getPath();
        if (path == null || "/".equals(path)) {
            path = "/index.html";
        }
        if (path.contains("..")) {
            sendNotFound(exchange);
            return;
        }

        File file = new File(webRoot, path.substring(1)).getAbsoluteFile();
        if (!file.getPath().startsWith(webRoot.getPath()) || !file.exists() || file.isDirectory()) {
            sendNotFound(exchange);
            return;
        }

        byte[] content = Files.readAllBytes(file.toPath());
        exchange.getResponseHeaders().set("Content-Type", getContentType(file.getName()));
        exchange.sendResponseHeaders(200, content.length);
        try (OutputStream out = exchange.getResponseBody()) {
            out.write(content);
        }
    }

    private void sendNotFound(HttpExchange exchange) throws IOException {
        byte[] msg = "404 Not Found".getBytes();
        exchange.sendResponseHeaders(404, msg.length);
        try (OutputStream out = exchange.getResponseBody()) {
            out.write(msg);
        }
    }

    private String getContentType(String filename) {
        String lower = filename.toLowerCase();
        if (lower.endsWith(".html")) return "text/html; charset=UTF-8";
        if (lower.endsWith(".css")) return "text/css; charset=UTF-8";
        if (lower.endsWith(".js")) return "application/javascript; charset=UTF-8";
        if (lower.endsWith(".png")) return "image/png";
        if (lower.endsWith(".svg")) return "image/svg+xml";
        return "application/octet-stream";
    }
}
