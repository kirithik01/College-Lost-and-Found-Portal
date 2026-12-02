package com.lostfound.service;

import com.lostfound.exception.InvalidInputException;
import com.lostfound.exception.ItemNotFoundException;
import com.lostfound.model.FoundItem;
import com.lostfound.model.Item;
import com.lostfound.model.LostItem;
import com.lostfound.util.FileManager;
import com.lostfound.util.Validator;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;

/**
 * COLLEGE LOST AND FOUND PORTAL
 * Manages lost and found items, overloaded search methods, and admin verification.
 */
public class ItemService {
    private final FileManager fileManager;
    private final ArrayList<Item> itemList = new ArrayList<>();
    private final HashMap<String, Item> itemMap = new HashMap<>();
    private int lostCounter = 1000;
    private int foundCounter = 1000;

    public ItemService(FileManager fileManager) {
        this.fileManager = fileManager;
        List<Item> loaded = fileManager.loadItems();
        for (Item item : loaded) {
            itemList.add(item);
            itemMap.put(item.getItemId(), item);
            updateCounterFromId(item.getItemId());
        }
    }

    private void updateCounterFromId(String itemId) {
        if (itemId == null) {
            return;
        }
        try {
            if (itemId.startsWith("LST-")) {
                int num = Integer.parseInt(itemId.substring(4));
                if (num > lostCounter) {
                    lostCounter = num;
                }
            } else if (itemId.startsWith("FND-")) {
                int num = Integer.parseInt(itemId.substring(4));
                if (num > foundCounter) {
                    foundCounter = num;
                }
            }
        } catch (NumberFormatException ignored) {
        }
    }

    public synchronized LostItem reportLostItem(String itemName, String category, String location,
                                              String date, String description, String contactNumber,
                                              String reportedBy) throws InvalidInputException {
        String validName = Validator.requireNonEmpty(itemName, "Item name");
        String validCategory = Validator.requireNonEmpty(category, "Category");
        String validLocation = Validator.requireNonEmpty(location, "Location");
        String validDate = Validator.validateDate(date);
        String validDesc = Validator.requireNonEmpty(description, "Description");
        String validPhone = Validator.validatePhone(contactNumber);

        String itemId = "LST-" + (++lostCounter);
        LostItem item = new LostItem(
                itemId, validName, validCategory, validLocation,
                validDate, validDesc, validPhone, reportedBy, "OPEN"
        );
        itemList.add(item);
        itemMap.put(itemId, item);
        fileManager.saveItemsAsync(itemList);
        return item;
    }

    public synchronized FoundItem reportFoundItem(String itemName, String category, String location,
                                                String date, String description, String contactNumber,
                                                String handedOverAt, String reportedBy) throws InvalidInputException {
        String validName = Validator.requireNonEmpty(itemName, "Item name");
        String validCategory = Validator.requireNonEmpty(category, "Category");
        String validLocation = Validator.requireNonEmpty(location, "Location");
        String validDate = Validator.validateDate(date);
        String validDesc = Validator.requireNonEmpty(description, "Description");
        String validPhone = Validator.validatePhone(contactNumber);
        String validHandedOver = Validator.requireNonEmpty(handedOverAt, "Handed over location");

        String itemId = "FND-" + (++foundCounter);
        FoundItem item = new FoundItem(
                itemId, validName, validCategory, validLocation,
                validDate, validDesc, validPhone, reportedBy, "PENDING", validHandedOver
        );
        itemList.add(item);
        itemMap.put(itemId, item);
        fileManager.saveItemsAsync(itemList);
        return item;
    }

    public synchronized Item getItemById(String itemId) throws ItemNotFoundException {
        Item item = itemMap.get(itemId);
        if (item == null) {
            throw new ItemNotFoundException("Item with ID '" + itemId + "' was not found.");
        }
        return item;
    }

    /**
     * Overloaded search #1: keyword only (public student items).
     */
    public synchronized List<Item> search(String keyword) {
        List<Item> results = new ArrayList<>();
        for (Item item : itemList) {
            if (item.isPublic() && item.matches(keyword)) {
                results.add(item);
            }
        }
        Collections.reverse(results);
        return results;
    }

    /**
     * Overloaded search #2: keyword + category + location + date + type (public student items).
     */
    public synchronized List<Item> search(String keyword, String category, String location,
                                          String date, String type) {
        return filterItems(keyword, category, location, date, type, false);
    }

    /**
     * Searches across all items regardless of status (used by Administrator).
     */
    public synchronized List<Item> searchAll(String keyword, String category, String location,
                                             String date, String type) {
        return filterItems(keyword, category, location, date, type, true);
    }

    private List<Item> filterItems(String keyword, String category, String location,
                                   String date, String type, boolean includeHidden) {
        List<Item> results = new ArrayList<>();
        String cat = category == null ? "" : category.trim();
        String loc = location == null ? "" : location.trim();
        String dt = date == null ? "" : date.trim();
        String tp = type == null ? "" : type.trim();

        for (Item item : itemList) {
            if (!includeHidden && !item.isPublic()) {
                continue;
            }
            if (!item.matches(keyword)) {
                continue;
            }
            if (!cat.isEmpty() && !cat.equalsIgnoreCase("ALL") && !item.getCategory().equalsIgnoreCase(cat)) {
                continue;
            }
            if (!loc.isEmpty() && !loc.equalsIgnoreCase("ALL") && !item.getLocation().equalsIgnoreCase(loc)) {
                continue;
            }
            if (!dt.isEmpty() && !item.getDate().equals(dt)) {
                continue;
            }
            if (!tp.isEmpty() && !tp.equalsIgnoreCase("ALL") && !item.getItemType().equalsIgnoreCase(tp)) {
                continue;
            }
            results.add(item);
        }
        Collections.reverse(results);
        return results;
    }

    public synchronized List<Item> getItemsByReporter(String rollNumber) {
        List<Item> results = new ArrayList<>();
        for (Item item : itemList) {
            if (item.getReportedBy().equalsIgnoreCase(rollNumber)) {
                results.add(item);
            }
        }
        Collections.reverse(results);
        return results;
    }

    public synchronized List<FoundItem> getPendingFoundItems() {
        List<FoundItem> results = new ArrayList<>();
        for (Item item : itemList) {
            if (item instanceof FoundItem && "PENDING".equalsIgnoreCase(item.getStatus())) {
                results.add((FoundItem) item);
            }
        }
        Collections.reverse(results);
        return results;
    }

    public synchronized FoundItem verifyFoundItem(String itemId, boolean verify)
            throws ItemNotFoundException, InvalidInputException {
        Item item = getItemById(itemId);
        if (!(item instanceof FoundItem)) {
            throw new InvalidInputException("Only found items require verification.");
        }
        if (!"PENDING".equalsIgnoreCase(item.getStatus())) {
            throw new InvalidInputException("Item " + itemId + " has already been processed (" + item.getStatus() + ").");
        }
        item.setStatus(verify ? "VERIFIED" : "REJECTED");
        fileManager.saveItemsAsync(itemList);
        return (FoundItem) item;
    }

    public synchronized void markItemClaimed(String itemId) throws ItemNotFoundException {
        Item item = getItemById(itemId);
        item.setStatus("CLAIMED");
        fileManager.saveItemsAsync(itemList);
    }

    public synchronized List<Item> getAllItemsNewestFirst() {
        List<Item> copy = new ArrayList<>(itemList);
        Collections.reverse(copy);
        return copy;
    }
}
