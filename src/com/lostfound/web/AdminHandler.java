package com.lostfound.web;

import com.lostfound.exception.InvalidInputException;
import com.lostfound.exception.ItemNotFoundException;
import com.lostfound.model.ClaimRequest;
import com.lostfound.model.FoundItem;
import com.lostfound.model.Item;
import com.lostfound.model.LostItem;
import com.lostfound.model.Person;
import com.lostfound.model.Student;
import com.lostfound.service.AuthService;
import com.lostfound.service.ClaimService;
import com.lostfound.service.ItemService;
import com.lostfound.util.JsonUtil;
import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * COLLEGE LOST AND FOUND PORTAL
 * HTTP handler for administrator dashboard, item verification, claim approval, and all-items view (/api/admin/*).
 */
public class AdminHandler extends BaseHandler {
    private final ItemService itemService;
    private final ClaimService claimService;

    public AdminHandler(AuthService authService, ItemService itemService, ClaimService claimService) {
        super(authService);
        this.itemService = itemService;
        this.claimService = claimService;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        Person user = getAuthenticatedUser(exchange);
        if (user == null) {
            sendError(exchange, 401, "Please log in as Administrator.");
            return;
        }
        if (!"ADMIN".equals(user.getRole())) {
            sendError(exchange, 403, "Administrator access required.");
            return;
        }

        String path = exchange.getRequestURI().getPath();
        String method = exchange.getRequestMethod();

        try {
            if ("GET".equalsIgnoreCase(method) && "/api/admin/dashboard".equals(path)) {
                handleDashboard(exchange);
            } else if ("GET".equalsIgnoreCase(method) && "/api/admin/pending-items".equals(path)) {
                List<FoundItem> pending = itemService.getPendingFoundItems();
                List<String> jsonList = new ArrayList<>();
                for (FoundItem item : pending) {
                    jsonList.add(itemToJson(item, false, false, false));
                }
                sendJson(exchange, 200, JsonUtil.arrayJson(jsonList));
            } else if ("POST".equalsIgnoreCase(method) && path.startsWith("/api/admin/items/") && path.endsWith("/verify")) {
                String itemId = extractMiddleSegment(path, "/api/admin/items/", "/verify");
                Map<String, String> body = JsonUtil.parseObject(readRequestBody(exchange));
                String action = body.getOrDefault("action", "");
                if (!"VERIFY".equalsIgnoreCase(action) && !"REJECT".equalsIgnoreCase(action)) {
                    throw new InvalidInputException("Action must be VERIFY or REJECT.");
                }
                FoundItem updated = itemService.verifyFoundItem(itemId, "VERIFY".equalsIgnoreCase(action));
                sendJson(exchange, 200, itemToJson(updated, false, false, false));
            } else if ("GET".equalsIgnoreCase(method) && "/api/admin/claims".equals(path)) {
                List<ClaimRequest> allClaims = claimService.getAllClaimsNewestFirst();
                List<String> jsonList = new ArrayList<>();
                for (ClaimRequest c : allClaims) {
                    jsonList.add(buildAdminClaimJson(c));
                }
                sendJson(exchange, 200, JsonUtil.arrayJson(jsonList));
            } else if ("POST".equalsIgnoreCase(method) && path.startsWith("/api/admin/claims/") && path.endsWith("/decide")) {
                String claimId = extractMiddleSegment(path, "/api/admin/claims/", "/decide");
                Map<String, String> body = JsonUtil.parseObject(readRequestBody(exchange));
                String action = body.getOrDefault("action", "");
                if (!"APPROVE".equalsIgnoreCase(action) && !"REJECT".equalsIgnoreCase(action)) {
                    throw new InvalidInputException("Action must be APPROVE or REJECT.");
                }
                ClaimRequest updated = claimService.processClaim(claimId, "APPROVE".equalsIgnoreCase(action));
                sendJson(exchange, 200, buildAdminClaimJson(updated));
            } else if ("GET".equalsIgnoreCase(method) && "/api/admin/all-items".equals(path)) {
                Map<String, String> params = parseQueryParams(exchange.getRequestURI().getRawQuery());
                List<Item> items = itemService.searchAll(
                        params.getOrDefault("keyword", ""),
                        params.getOrDefault("category", ""),
                        params.getOrDefault("location", ""),
                        params.getOrDefault("date", ""),
                        params.getOrDefault("type", "")
                );
                List<String> jsonList = new ArrayList<>();
                for (Item item : items) {
                    jsonList.add(itemToJson(item, false, false, false));
                }
                sendJson(exchange, 200, JsonUtil.arrayJson(jsonList));
            } else {
                sendError(exchange, 404, "Admin endpoint not found.");
            }
        } catch (InvalidInputException e) {
            sendError(exchange, 400, e.getMessage());
        } catch (ItemNotFoundException e) {
            sendError(exchange, 404, e.getMessage());
        } catch (Exception e) {
            sendError(exchange, 500, "Server error: " + e.getMessage());
        }
    }

    private void handleDashboard(HttpExchange exchange) throws IOException {
        List<Item> allItems = itemService.getAllItemsNewestFirst();
        List<ClaimRequest> allClaims = claimService.getAllClaimsNewestFirst();

        int lostReports = 0;
        int foundReports = 0;
        int awaitingVerification = 0;
        int itemsReturned = 0;
        List<String> latestJson = new ArrayList<>();

        for (Item item : allItems) {
            if (item instanceof LostItem) {
                lostReports++;
            } else if (item instanceof FoundItem) {
                foundReports++;
                if ("PENDING".equalsIgnoreCase(item.getStatus())) {
                    awaitingVerification++;
                } else if ("CLAIMED".equalsIgnoreCase(item.getStatus())) {
                    itemsReturned++;
                }
            }
            if (latestJson.size() < 8) {
                latestJson.add(itemToJson(item, false, false, false));
            }
        }

        int pendingClaims = 0;
        for (ClaimRequest c : allClaims) {
            if ("PENDING".equalsIgnoreCase(c.getStatus())) {
                pendingClaims++;
            }
        }

        String json = "{"
                + "\"lostReports\":" + lostReports + ","
                + "\"foundReports\":" + foundReports + ","
                + "\"awaitingVerification\":" + awaitingVerification + ","
                + "\"pendingClaims\":" + pendingClaims + ","
                + "\"itemsReturned\":" + itemsReturned + ","
                + "\"latestReports\":" + JsonUtil.arrayJson(latestJson)
                + "}";
        sendJson(exchange, 200, json);
    }

    private String buildAdminClaimJson(ClaimRequest c) {
        String itemName = "Unknown Item";
        String handedOverAt = "";
        try {
            Item item = itemService.getItemById(c.getItemId());
            itemName = item.getItemName();
            if (item instanceof FoundItem) {
                handedOverAt = ((FoundItem) item).getHandedOverAt();
            }
        } catch (ItemNotFoundException ignored) {
        }

        Student student = authService.getStudentByRoll(c.getStudentRollNumber());
        String studentName = student != null ? student.getName() : c.getStudentRollNumber();

        return "{"
                + "\"claimId\":" + JsonUtil.quote(c.getClaimId()) + ","
                + "\"itemId\":" + JsonUtil.quote(c.getItemId()) + ","
                + "\"itemName\":" + JsonUtil.quote(itemName) + ","
                + "\"handedOverAt\":" + JsonUtil.quote(handedOverAt) + ","
                + "\"studentRollNumber\":" + JsonUtil.quote(c.getStudentRollNumber()) + ","
                + "\"studentName\":" + JsonUtil.quote(studentName) + ","
                + "\"proofDescription\":" + JsonUtil.quote(c.getProofDescription()) + ","
                + "\"requestDate\":" + JsonUtil.quote(c.getRequestDate()) + ","
                + "\"status\":" + JsonUtil.quote(c.getStatus())
                + "}";
    }

    private String extractMiddleSegment(String path, String prefix, String suffix) {
        return path.substring(prefix.length(), path.length() - suffix.length()).trim();
    }
}
