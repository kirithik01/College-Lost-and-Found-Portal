package com.lostfound.model;

/**
 * COLLEGE LOST AND FOUND PORTAL
 * Abstract base class for lost and found campus items.
 */
public abstract class Item implements Matchable {
    private final String itemId;
    private final String itemName;
    private final String category;
    private final String location;
    private final String date;
    private final String description;
    private final String contactNumber;
    private final String reportedBy;
    private String status;

    public Item(String itemId, String itemName, String category, String location,
                String date, String description, String contactNumber,
                String reportedBy, String status) {
        this.itemId = itemId;
        this.itemName = itemName;
        this.category = category;
        this.location = location;
        this.date = date;
        this.description = description;
        this.contactNumber = contactNumber;
        this.reportedBy = reportedBy;
        this.status = status;
    }

    public String getItemId() {
        return itemId;
    }

    public String getItemName() {
        return itemName;
    }

    public String getCategory() {
        return category;
    }

    public String getLocation() {
        return location;
    }

    public String getDate() {
        return date;
    }

    public String getDescription() {
        return description;
    }

    public String getContactNumber() {
        return contactNumber;
    }

    public String getReportedBy() {
        return reportedBy;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public abstract String getItemType();

    public abstract boolean isPublic();

    public String getSummary() {
        return itemId + " - " + itemName + " (" + category + ") at " + location + " on " + date;
    }

    @Override
    public boolean matches(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return true;
        }
        String k = keyword.trim().toLowerCase();
        return containsIgnoreCase(itemId, k)
                || containsIgnoreCase(itemName, k)
                || containsIgnoreCase(category, k)
                || containsIgnoreCase(location, k)
                || containsIgnoreCase(description, k)
                || containsIgnoreCase(date, k);
    }

    private boolean containsIgnoreCase(String value, String lowerKeyword) {
        return value != null && value.toLowerCase().contains(lowerKeyword);
    }
}
