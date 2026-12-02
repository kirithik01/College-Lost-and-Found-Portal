package com.lostfound.web;

import com.lostfound.exception.InvalidInputException;
import com.lostfound.exception.ItemNotFoundException;
import com.lostfound.model.FoundItem;
import com.lostfound.model.Item;
import com.lostfound.model.LostItem;
import com.lostfound.model.Person;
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
 * HTTP handler for student item reporting, dashboard, search, and item details (/api/items/*).
 */
public class ItemHandler extends BaseHandler {
    private final ItemService itemService;
    private final ClaimService claimService;

    public ItemHandler(AuthService authService, ItemService itemService, ClaimService claimService) {
        super(authService);
        this.itemService = itemService;
        this.claimService = claimService;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        Person user = getAuthenticatedUser(exchange);
        if (user == null) {
            sendError(exchange, 401, "Please log in to continue.");
            return;
        }

        String path = exchange.getRequestURI().getPath();
        String method = exchange.getRequestMethod();

        try {
            if ("GET".equalsIgnoreCase(method) && "/api/items/dashboard".equals(path)) {
                handleStudentDashboard(exchange, user);
            } else if ("GET".equalsIgnoreCase(method) && "/api/items/my".equals(path)) {
                List<Item> myItems = itemService.getItemsByReporter(user.getId());
                sendItemList(exchange, myItems, user);
            } else if ("GET".equalsIgnoreCase(method) && "/api/items".equals(path)) {
                handleSearch(exchange, user);
            } else if ("POST".equalsIgnoreCase(method) && "/api/items/lost".equals(path)) {
                if (!"STUDENT".equals(user.getRole())) {
                    sendError(exchange, 403, "Only students can report lost items.");
                    return;
                }
                Map<String, String> body = JsonUtil.parseObject(readRequestBody(exchange));
                LostItem created = itemService.reportLostItem(
                        body.get("itemName"),
                        body.get("category"),
                        body.get("location"),
                        body.get("date"),
                        body.get("description"),
                        body.get("contactNumber"),
                        user.getId()
                );
                sendJson(exchange, 201, itemToJson(created, false, false, true));
            } else if ("POST".equalsIgnoreCase(method) && "/api/items/found".equals(path)) {
                if (!"STUDENT".equals(user.getRole())) {
                    sendError(exchange, 403, "Only students can report found items.");
                    return;
                }
                Map<String, String> body = JsonUtil.parseObject(readRequestBody(exchange));
                FoundItem created = itemService.reportFoundItem(
                        body.get("itemName"),
                        body.get("category"),
                        body.get("location"),
                        body.get("date"),
                        body.get("description"),
                        body.get("contactNumber"),
                        body.get("handedOverAt"),
                        user.getId()
                );
                sendJson(exchange, 201, itemToJson(created, false, false, true));
            } else if ("GET".equalsIgnoreCase(method) && path.startsWith("/api/items/")) {
                String itemId = path.substring("/api/items/".length()).trim();
                Item item = itemService.getItemById(itemId);
                boolean isAdmin = "ADMIN".equals(user.getRole());
                boolean isOwn = item.getReportedBy().equalsIgnoreCase(user.getId());
                if (!isAdmin && !isOwn && !item.isPublic()) {
                    throw new ItemNotFoundException("Item '" + itemId + "' is awaiting verification and is not public yet.");
                }
                boolean alreadyClaimed = claimService.hasStudentClaimedItem(item.getItemId(), user.getId());
                boolean canClaim = "STUDENT".equals(user.getRole())
                        && item instanceof FoundItem
                        && "VERIFIED".equalsIgnoreCase(item.getStatus())
                        && !isOwn
                        && !alreadyClaimed;
                sendJson(exchange, 200, itemToJson(item, canClaim, alreadyClaimed, isOwn));
            } else {
                sendError(exchange, 404, "Item endpoint not found.");
            }
        } catch (InvalidInputException e) {
            sendError(exchange, 400, e.getMessage());
        } catch (ItemNotFoundException e) {
            sendError(exchange, 404, e.getMessage());
        } catch (Exception e) {
            sendError(exchange, 500, "Server error: " + e.getMessage());
        }
    }

    private void handleSearch(HttpExchange exchange, Person user) throws IOException {
        Map<String, String> params = parseQueryParams(exchange.getRequestURI().getRawQuery());
        String keyword = params.getOrDefault("keyword", "");
        String category = params.getOrDefault("category", "");
        String location = params.getOrDefault("location", "");
        String date = params.getOrDefault("date", "");
        String type = params.getOrDefault("type", "");

        boolean hasFilters = !category.isEmpty() || !location.isEmpty() || !date.isEmpty() || !type.isEmpty();
        List<Item> results = hasFilters
                ? itemService.search(keyword, category, location, date, type)
                : itemService.search(keyword);

        sendItemList(exchange, results, user);
    }

    private void handleStudentDashboard(HttpExchange exchange, Person user) throws IOException {
        List<Item> all = itemService.getAllItemsNewestFirst();
        int myLost = 0;
        int myFound = 0;
        int campusLost = 0;
        int readyToClaim = 0;
        List<String> recentJson = new ArrayList<>();

        for (Item item : all) {
            boolean isOwn = item.getReportedBy().equalsIgnoreCase(user.getId());
            if (isOwn) {
                if (item instanceof LostItem) {
                    myLost++;
                } else {
                    myFound++;
                }
            }
            if (item instanceof LostItem && "OPEN".equalsIgnoreCase(item.getStatus())) {
                campusLost++;
            }
            if (item instanceof FoundItem && "VERIFIED".equalsIgnoreCase(item.getStatus())) {
                readyToClaim++;
            }
            if (item.isPublic() && recentJson.size() < 8) {
                boolean alreadyClaimed = claimService.hasStudentClaimedItem(item.getItemId(), user.getId());
                boolean canClaim = item instanceof FoundItem
                        && "VERIFIED".equalsIgnoreCase(item.getStatus())
                        && !isOwn
                        && !alreadyClaimed;
                recentJson.add(itemToJson(item, canClaim, alreadyClaimed, isOwn));
            }
        }

        String json = "{"
                + "\"myLostCount\":" + myLost + ","
                + "\"myFoundCount\":" + myFound + ","
                + "\"campusLostCount\":" + campusLost + ","
                + "\"readyToClaimCount\":" + readyToClaim + ","
                + "\"recentItems\":" + JsonUtil.arrayJson(recentJson)
                + "}";
        sendJson(exchange, 200, json);
    }

    private void sendItemList(HttpExchange exchange, List<Item> items, Person user) throws IOException {
        List<String> jsonList = new ArrayList<>();
        for (Item item : items) {
            boolean isOwn = item.getReportedBy().equalsIgnoreCase(user.getId());
            boolean alreadyClaimed = claimService.hasStudentClaimedItem(item.getItemId(), user.getId());
            boolean canClaim = "STUDENT".equals(user.getRole())
                    && item instanceof FoundItem
                    && "VERIFIED".equalsIgnoreCase(item.getStatus())
                    && !isOwn
                    && !alreadyClaimed;
            jsonList.add(itemToJson(item, canClaim, alreadyClaimed, isOwn));
        }
        sendJson(exchange, 200, JsonUtil.arrayJson(jsonList));
    }
}
