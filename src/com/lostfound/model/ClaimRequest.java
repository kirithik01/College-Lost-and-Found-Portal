package com.lostfound.model;

/**
 * COLLEGE LOST AND FOUND PORTAL
 * Represents a student's claim request for a verified found item.
 */
public class ClaimRequest {
    private final String claimId;
    private final String itemId;
    private final String studentRollNumber;
    private final String proofDescription;
    private final String requestDate;
    private String status;

    public ClaimRequest(String claimId, String itemId, String studentRollNumber,
                        String proofDescription, String requestDate, String status) {
        this.claimId = claimId;
        this.itemId = itemId;
        this.studentRollNumber = studentRollNumber;
        this.proofDescription = proofDescription;
        this.requestDate = requestDate;
        this.status = status;
    }

    public String getClaimId() {
        return claimId;
    }

    public String getItemId() {
        return itemId;
    }

    public String getStudentRollNumber() {
        return studentRollNumber;
    }

    public String getProofDescription() {
        return proofDescription;
    }

    public String getRequestDate() {
        return requestDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
