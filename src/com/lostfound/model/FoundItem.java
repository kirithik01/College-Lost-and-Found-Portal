package com.lostfound.model;

/**
 * COLLEGE LOST AND FOUND PORTAL
 * Represents a found item handed over to a campus office.
 */
public class FoundItem extends Item {
    private final String handedOverAt;

    public FoundItem(String itemId, String itemName, String category, String location,
                     String date, String description, String contactNumber,
                     String reportedBy, String status, String handedOverAt) {
        super(itemId, itemName, category, location, date, description, contactNumber, reportedBy, status);
        this.handedOverAt = handedOverAt;
    }

    public String getHandedOverAt() {
        return handedOverAt;
    }

    @Override
    public String getItemType() {
        return "FOUND";
    }

    @Override
    public boolean isPublic() {
        // Hidden from students while PENDING or REJECTED; visible once VERIFIED or CLAIMED
        return "VERIFIED".equalsIgnoreCase(getStatus()) || "CLAIMED".equalsIgnoreCase(getStatus());
    }

    @Override
    public String getSummary() {
        return "[FOUND] " + getItemName() + " (" + getCategory() + ") found at "
                + getLocation() + " - Handed over at: " + handedOverAt;
    }
}
