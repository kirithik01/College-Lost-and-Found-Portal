import java.util.*;
import  java.util.io;
package com.lostfound.model;

/**
 * COLLEGE LOST AND FOUND PORTAL
 * Represents a lost item reported by a student.
 */
public class LostItem extends Item {
    public LostItem(String itemId, String itemName, String category, String location,
                    String date, String description, String contactNumber,
                    String reportedBy, String status) {
        super(itemId, itemName, category, location, date, description, contactNumber, reportedBy, status);
    }

    @Override
    public String getItemType() {
        return "LOST";
    }

    @Override
    public boolean isPublic() {
        return "OPEN".equalsIgnoreCase(getStatus());
    }

    @Override
    public String getSummary() {
        return "[LOST] " + getItemName() + " (" + getCategory() + ") lost near "
                + getLocation() + " on " + getDate();
    }
}
