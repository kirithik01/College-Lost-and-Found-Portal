package com.lostfound;

import com.lostfound.service.AuthService;
import com.lostfound.service.ClaimService;
import com.lostfound.service.ItemService;
import com.lostfound.util.FileManager;
import com.lostfound.util.SeedData;
import com.lostfound.web.ApiServer;

import java.io.IOException;

/**
 * COLLEGE LOST AND FOUND PORTAL
 * Application entry point for Thiagarajar College of Engineering, Madurai.
 */
public class Main {
    private static final int PORT = 8080;

    public static void main(String[] args) {
        FileManager fileManager = new FileManager("data");
        SeedData.createInitialDataIfEmpty(fileManager);

        AuthService authService = new AuthService(fileManager);
        ItemService itemService = new ItemService(fileManager);
        ClaimService claimService = new ClaimService(fileManager, itemService);

        try {
            ApiServer server = new ApiServer(PORT, authService, itemService, claimService, "web");
            Runtime.getRuntime().addShutdownHook(new Thread(() -> {
                server.stop();
                fileManager.shutdown();
            }));
            server.start();
        } catch (IOException e) {
            System.err.println("Failed to start server on port " + PORT + ": " + e.getMessage());
            fileManager.shutdown();
        }
    }
}
