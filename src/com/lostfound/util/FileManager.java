package com.lostfound.util;

import com.lostfound.model.ClaimRequest;
import com.lostfound.model.FoundItem;
import com.lostfound.model.Item;
import com.lostfound.model.LostItem;
import com.lostfound.model.Student;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * COLLEGE LOST AND FOUND PORTAL
 * Handles CSV persistence using BufferedReader/BufferedWriter and a background thread.
 */
public class FileManager {
    private final File dataDir;
    private final File usersFile;
    private final File itemsFile;
    private final File claimsFile;
    private final ExecutorService saveExecutor;

    public FileManager(String dataDirectoryPath) {
        this.dataDir = new File(dataDirectoryPath);
        this.usersFile = new File(this.dataDir, "users.txt");
        this.itemsFile = new File(this.dataDir, "items.txt");
        this.claimsFile = new File(this.dataDir, "claims.txt");
        this.saveExecutor = Executors.newSingleThreadExecutor();
        if (!this.dataDir.exists()) {
            this.dataDir.mkdirs();
        }
    }

    public boolean hasExistingData() {
        return usersFile.exists() && usersFile.length() > 0;
    }

    public List<Student> loadUsers() {
        List<Student> students = new ArrayList<>();
        if (!usersFile.exists()) {
            return students;
        }
        BufferedReader reader = null;
        try {
            reader = new BufferedReader(new InputStreamReader(new FileInputStream(usersFile), StandardCharsets.UTF_8));
            String line;
            boolean header = true;
            while ((line = reader.readLine()) != null) {
                if (header) {
                    header = false;
                    if (line.startsWith("rollNumber,")) {
                        continue;
                    }
                }
                if (line.trim().isEmpty()) {
                    continue;
                }
                List<String> cols = parseCsvLine(line);
                if (cols.size() >= 4) {
                    students.add(new Student(cols.get(0), cols.get(1), cols.get(2), cols.get(3)));
                }
            }
        } catch (IOException e) {
            System.err.println("Error loading users: " + e.getMessage());
        } finally {
            closeQuietly(reader);
        }
        return students;
    }

    public List<Item> loadItems() {
        List<Item> items = new ArrayList<>();
        if (!itemsFile.exists()) {
            return items;
        }
        BufferedReader reader = null;
        try {
            reader = new BufferedReader(new InputStreamReader(new FileInputStream(itemsFile), StandardCharsets.UTF_8));
            String line;
            boolean header = true;
            while ((line = reader.readLine()) != null) {
                if (header) {
                    header = false;
                    if (line.startsWith("itemType,")) {
                        continue;
                    }
                }
                if (line.trim().isEmpty()) {
                    continue;
                }
                List<String> cols = parseCsvLine(line);
                if (cols.size() >= 10) {
                    String type = cols.get(0);
                    String itemId = cols.get(1);
                    String itemName = cols.get(2);
                    String category = cols.get(3);
                    String location = cols.get(4);
                    String date = cols.get(5);
                    String description = cols.get(6);
                    String contactNumber = cols.get(7);
                    String reportedBy = cols.get(8);
                    String status = cols.get(9);
                    String handedOverAt = cols.size() > 10 ? cols.get(10) : "";

                    if ("LOST".equalsIgnoreCase(type)) {
                        items.add(new LostItem(itemId, itemName, category, location, date,
                                description, contactNumber, reportedBy, status));
                    } else if ("FOUND".equalsIgnoreCase(type)) {
                        items.add(new FoundItem(itemId, itemName, category, location, date,
                                description, contactNumber, reportedBy, status, handedOverAt));
                    }
                }
            }
        } catch (IOException e) {
            System.err.println("Error loading items: " + e.getMessage());
        } finally {
            closeQuietly(reader);
        }
        return items;
    }

    public List<ClaimRequest> loadClaims() {
        List<ClaimRequest> claims = new ArrayList<>();
        if (!claimsFile.exists()) {
            return claims;
        }
        BufferedReader reader = null;
        try {
            reader = new BufferedReader(new InputStreamReader(new FileInputStream(claimsFile), StandardCharsets.UTF_8));
            String line;
            boolean header = true;
            while ((line = reader.readLine()) != null) {
                if (header) {
                    header = false;
                    if (line.startsWith("claimId,")) {
                        continue;
                    }
                }
                if (line.trim().isEmpty()) {
                    continue;
                }
                List<String> cols = parseCsvLine(line);
                if (cols.size() >= 6) {
                    claims.add(new ClaimRequest(cols.get(0), cols.get(1), cols.get(2),
                            cols.get(3), cols.get(4), cols.get(5)));
                }
            }
        } catch (IOException e) {
            System.err.println("Error loading claims: " + e.getMessage());
        } finally {
            closeQuietly(reader);
        }
        return claims;
    }

    public void saveUsersAsync(List<Student> studentsSnapshot) {
        final List<Student> copy = new ArrayList<>(studentsSnapshot);
        saveExecutor.submit(() -> writeUsers(copy));
    }

    public void saveItemsAsync(List<Item> itemsSnapshot) {
        final List<Item> copy = new ArrayList<>(itemsSnapshot);
        saveExecutor.submit(() -> writeItems(copy));
    }

    public void saveClaimsAsync(List<ClaimRequest> claimsSnapshot) {
        final List<ClaimRequest> copy = new ArrayList<>(claimsSnapshot);
        saveExecutor.submit(() -> writeClaims(copy));
    }

    public void writeUsers(List<Student> students) {
        BufferedWriter writer = null;
        try {
            writer = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(usersFile), StandardCharsets.UTF_8));
            writer.write("rollNumber,name,department,password");
            writer.newLine();
            for (Student s : students) {
                writer.write(toCsvLine(s.getRollNumber(), s.getName(), s.getDepartment(), s.getPassword()));
                writer.newLine();
            }
        } catch (IOException e) {
            System.err.println("Error saving users: " + e.getMessage());
        } finally {
            closeQuietly(writer);
        }
    }

    public void writeItems(List<Item> items) {
        BufferedWriter writer = null;
        try {
            writer = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(itemsFile), StandardCharsets.UTF_8));
            writer.write("itemType,itemId,itemName,category,location,date,description,contactNumber,reportedBy,status,handedOverAt");
            writer.newLine();
            for (Item item : items) {
                String handedOverAt = (item instanceof FoundItem) ? ((FoundItem) item).getHandedOverAt() : "";
                writer.write(toCsvLine(
                        item.getItemType(),
                        item.getItemId(),
                        item.getItemName(),
                        item.getCategory(),
                        item.getLocation(),
                        item.getDate(),
                        item.getDescription(),
                        item.getContactNumber(),
                        item.getReportedBy(),
                        item.getStatus(),
                        handedOverAt
                ));
                writer.newLine();
            }
        } catch (IOException e) {
            System.err.println("Error saving items: " + e.getMessage());
        } finally {
            closeQuietly(writer);
        }
    }

    public void writeClaims(List<ClaimRequest> claims) {
        BufferedWriter writer = null;
        try {
            writer = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(claimsFile), StandardCharsets.UTF_8));
            writer.write("claimId,itemId,studentRollNumber,proofDescription,requestDate,status");
            writer.newLine();
            for (ClaimRequest c : claims) {
                writer.write(toCsvLine(
                        c.getClaimId(),
                        c.getItemId(),
                        c.getStudentRollNumber(),
                        c.getProofDescription(),
                        c.getRequestDate(),
                        c.getStatus()
                ));
                writer.newLine();
            }
        } catch (IOException e) {
            System.err.println("Error saving claims: " + e.getMessage());
        } finally {
            closeQuietly(writer);
        }
    }

    public void shutdown() {
        saveExecutor.shutdown();
    }

    private String toCsvLine(String... fields) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < fields.length; i++) {
            if (i > 0) {
                sb.append(",");
            }
            sb.append(escapeCsv(fields[i]));
        }
        return sb.toString();
    }

    private String escapeCsv(String field) {
        if (field == null) {
            return "";
        }
        String sanitized = field.replace("\r", " ").replace("\n", " ");
        if (sanitized.contains(",") || sanitized.contains("\"")) {
            return "\"" + sanitized.replace("\"", "\"\"") + "\"";
        }
        return sanitized;
    }

    private List<String> parseCsvLine(String line) {
        List<String> fields = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inQuotes = false;
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (inQuotes) {
                if (c == '"') {
                    if (i + 1 < line.length() && line.charAt(i + 1) == '"') {
                        current.append('"');
                        i++;
                    } else {
                        inQuotes = false;
                    }
                } else {
                    current.append(c);
                }
            } else {
                if (c == '"') {
                    inQuotes = true;
                } else if (c == ',') {
                    fields.add(current.toString());
                    current.setLength(0);
                } else {
                    current.append(c);
                }
            }
        }
        fields.add(current.toString());
        return fields;
    }

    private void closeQuietly(BufferedReader reader) {
        if (reader != null) {
            try {
                reader.close();
            } catch (IOException ignored) {
            }
        }
    }

    private void closeQuietly(BufferedWriter writer) {
        if (writer != null) {
            try {
                writer.close();
            } catch (IOException ignored) {
            }
        }
    }
}
