package com.lostfound.web;

import com.lostfound.exception.DuplicateClaimException;
import com.lostfound.exception.InvalidInputException;
import com.lostfound.exception.ItemNotFoundException;
import com.lostfound.model.ClaimRequest;
import com.lostfound.model.FoundItem;
import com.lostfound.model.Item;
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
 * HTTP handler for student claim submission and viewing claim status (/api/claims/*).
 */
public class ClaimHandler extends BaseHandler {
    private final ClaimService claimService;
    private final ItemService itemService;

    public ClaimHandler(AuthService authService, ClaimService claimService, ItemService itemService) {
        super(authService);
        this.claimService = claimService;
        this.itemService = itemService;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        Person user = getAuthenticatedUser(exchange);
        if (user == null) {
            sendError(exchange, 401, "Please log in to continue.");
            return;
        }
        if (!"STUDENT".equals(user.getRole())) {
            sendError(exchange, 403, "Only students can access student claim routes.");
            return;
        }

        String path = exchange.getRequestURI().getPath();
        String method = exchange.getRequestMethod();

        try {
            if ("POST".equalsIgnoreCase(method) && "/api/claims".equals(path)) {
                Map<String, String> body = JsonUtil.parseObject(readRequestBody(exchange));
                ClaimRequest created = claimService.submitClaim(
                        body.get("itemId"),
                        user.getId(),
                        body.get("proofDescription")
                );
                sendJson(exchange, 201, buildClaimJson(created));
            } else if ("GET".equalsIgnoreCase(method) && "/api/claims/my".equals(path)) {
                List<ClaimRequest> myClaims = claimService.getClaimsByStudent(user.getId());
                List<String> list = new ArrayList<>();
                for (ClaimRequest c : myClaims) {
                    list.add(buildClaimJson(c));
                }
                sendJson(exchange, 200, JsonUtil.arrayJson(list));
            } else {
                sendError(exchange, 404, "Claim endpoint not found.");
            }
        } catch (InvalidInputException e) {
            sendError(exchange, 400, e.getMessage());
        } catch (ItemNotFoundException e) {
            sendError(exchange, 404, e.getMessage());
        } catch (DuplicateClaimException e) {
            sendError(exchange, 409, e.getMessage());
        } catch (Exception e) {
            sendError(exchange, 500, "Server error: " + e.getMessage());
        }
    }

    private String buildClaimJson(ClaimRequest c) {
        String itemName = "Unknown Item";
        String category = "";
        String location = "";
        String handedOverAt = "";
        try {
            Item item = itemService.getItemById(c.getItemId());
            itemName = item.getItemName();
            category = item.getCategory();
            location = item.getLocation();
            if (item instanceof FoundItem) {
                handedOverAt = ((FoundItem) item).getHandedOverAt();
            }
        } catch (ItemNotFoundException ignored) {
        }

        String nextStep;
        if ("APPROVED".equalsIgnoreCase(c.getStatus())) {
            String office = handedOverAt.isEmpty() ? "Campus Office" : handedOverAt;
            nextStep = "Approved! Collect your item from " + office + " with your College ID card.";
        } else if ("REJECTED".equalsIgnoreCase(c.getStatus())) {
            nextStep = "Claim rejected by Administrator.";
        } else {
            nextStep = "Waiting for Administrator review.";
        }

        return "{"
                + "\"claimId\":" + JsonUtil.quote(c.getClaimId()) + ","
                + "\"itemId\":" + JsonUtil.quote(c.getItemId()) + ","
                + "\"itemName\":" + JsonUtil.quote(itemName) + ","
                + "\"category\":" + JsonUtil.quote(category) + ","
                + "\"location\":" + JsonUtil.quote(location) + ","
                + "\"handedOverAt\":" + JsonUtil.quote(handedOverAt) + ","
                + "\"studentRollNumber\":" + JsonUtil.quote(c.getStudentRollNumber()) + ","
                + "\"proofDescription\":" + JsonUtil.quote(c.getProofDescription()) + ","
                + "\"requestDate\":" + JsonUtil.quote(c.getRequestDate()) + ","
                + "\"status\":" + JsonUtil.quote(c.getStatus()) + ","
                + "\"nextStep\":" + JsonUtil.quote(nextStep)
                + "}";
    }
}
