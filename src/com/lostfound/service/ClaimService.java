package com.lostfound.service;

import com.lostfound.exception.DuplicateClaimException;
import com.lostfound.exception.InvalidInputException;
import com.lostfound.exception.ItemNotFoundException;
import com.lostfound.model.ClaimRequest;
import com.lostfound.model.FoundItem;
import com.lostfound.model.Item;
import com.lostfound.util.FileManager;
import com.lostfound.util.Validator;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * COLLEGE LOST AND FOUND PORTAL
 * Manages claim requests with synchronized submission and approval to prevent race conditions.
 */
public class ClaimService {
    private final FileManager fileManager;
    private final ItemService itemService;
    private final ArrayList<ClaimRequest> claims = new ArrayList<>();
    private int claimCounter = 1000;

    public ClaimService(FileManager fileManager, ItemService itemService) {
        this.fileManager = fileManager;
        this.itemService = itemService;
        List<ClaimRequest> loaded = fileManager.loadClaims();
        for (ClaimRequest claim : loaded) {
            claims.add(claim);
            updateCounterFromId(claim.getClaimId());
        }
    }

    private void updateCounterFromId(String claimId) {
        if (claimId != null && claimId.startsWith("CLM-")) {
            try {
                int num = Integer.parseInt(claimId.substring(4));
                if (num > claimCounter) {
                    claimCounter = num;
                }
            } catch (NumberFormatException ignored) {
            }
        }
    }

    public synchronized ClaimRequest submitClaim(String itemId, String studentRollNumber,
                                                 String proofDescription)
            throws InvalidInputException, ItemNotFoundException, DuplicateClaimException {
        String validItemId = Validator.requireNonEmpty(itemId, "Item ID");
        String validProof = Validator.validateProof(proofDescription);

        Item item = itemService.getItemById(validItemId);
        if (!(item instanceof FoundItem)) {
            throw new InvalidInputException("Claims can only be submitted for found items.");
        }
        if (!"VERIFIED".equalsIgnoreCase(item.getStatus())) {
            throw new InvalidInputException("This item is not available for claiming (status: " + item.getStatus() + ").");
        }
        if (item.getReportedBy().equalsIgnoreCase(studentRollNumber)) {
            throw new InvalidInputException("You cannot claim an item that you reported yourself.");
        }

        for (ClaimRequest existing : claims) {
            if (existing.getItemId().equalsIgnoreCase(validItemId)
                    && existing.getStudentRollNumber().equalsIgnoreCase(studentRollNumber)) {
                throw new DuplicateClaimException("You have already submitted a claim request for item " + validItemId + ".");
            }
        }

        String claimId = "CLM-" + (++claimCounter);
        ClaimRequest claim = new ClaimRequest(
                claimId,
                validItemId,
                studentRollNumber,
                validProof,
                LocalDate.now().toString(),
                "PENDING"
        );
        claims.add(claim);
        fileManager.saveClaimsAsync(claims);
        return claim;
    }

    public synchronized ClaimRequest processClaim(String claimId, boolean approve)
            throws ItemNotFoundException, InvalidInputException {
        ClaimRequest target = null;
        for (ClaimRequest c : claims) {
            if (c.getClaimId().equalsIgnoreCase(claimId)) {
                target = c;
                break;
            }
        }
        if (target == null) {
            throw new ItemNotFoundException("Claim request '" + claimId + "' was not found.");
        }
        if (!"PENDING".equalsIgnoreCase(target.getStatus())) {
            throw new InvalidInputException("Claim " + claimId + " has already been processed (" + target.getStatus() + ").");
        }

        if (approve) {
            Item item = itemService.getItemById(target.getItemId());
            if (!"VERIFIED".equalsIgnoreCase(item.getStatus())) {
                throw new InvalidInputException("Item " + target.getItemId() + " is no longer available for approval.");
            }
            target.setStatus("APPROVED");
            itemService.markItemClaimed(target.getItemId());

            // Automatically reject other pending claims for the same item
            for (ClaimRequest other : claims) {
                if (!other.getClaimId().equals(target.getClaimId())
                        && other.getItemId().equalsIgnoreCase(target.getItemId())
                        && "PENDING".equalsIgnoreCase(other.getStatus())) {
                    other.setStatus("REJECTED");
                }
            }
        } else {
            target.setStatus("REJECTED");
        }

        fileManager.saveClaimsAsync(claims);
        return target;
    }

    public synchronized boolean hasStudentClaimedItem(String itemId, String studentRollNumber) {
        for (ClaimRequest c : claims) {
            if (c.getItemId().equalsIgnoreCase(itemId)
                    && c.getStudentRollNumber().equalsIgnoreCase(studentRollNumber)) {
                return true;
            }
        }
        return false;
    }

    public synchronized List<ClaimRequest> getClaimsByStudent(String rollNumber) {
        List<ClaimRequest> result = new ArrayList<>();
        for (ClaimRequest c : claims) {
            if (c.getStudentRollNumber().equalsIgnoreCase(rollNumber)) {
                result.add(c);
            }
        }
        Collections.reverse(result);
        return result;
    }

    public synchronized List<ClaimRequest> getAllClaimsNewestFirst() {
        List<ClaimRequest> copy = new ArrayList<>(claims);
        Collections.reverse(copy);
        return copy;
    }
}
