package com.lostfound.web;

import com.lostfound.service.AuthService;
import com.lostfound.service.ClaimService;
import com.lostfound.service.ItemService;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.util.concurrent.Executors;

/**
 * COLLEGE LOST AND FOUND PORTAL
 * Configures and starts the built-in Java HttpServer and registers all route handlers.
 */
public class ApiServer {
    private final int port;
    private final HttpServer server;

    public ApiServer(int port, AuthService authService, ItemService itemService,
                     ClaimService claimService, String webDir) throws IOException {
        this.port = port;
        this.server = HttpServer.create(new InetSocketAddress(port), 0);

        // One HttpHandler class per route
        this.server.createContext("/api/auth", new AuthHandler(authService));
        this.server.createContext("/api/items", new ItemHandler(authService, itemService, claimService));
        this.server.createContext("/api/claims", new ClaimHandler(authService, claimService, itemService));
        this.server.createContext("/api/admin", new AdminHandler(authService, itemService, claimService));
        this.server.createContext("/", new StaticFileHandler(webDir));

        this.server.setExecutor(Executors.newFixedThreadPool(8));
    }

    public void start() {
        server.start();
        System.out.println("==========================================");
        System.out.println("  COLLEGE LOST AND FOUND PORTAL");
        System.out.println("  Running at http://localhost:" + port);
        System.out.println("==========================================");
    }

    public void stop() {
        server.stop(0);
    }
}
