package com.lostfound.util;

import com.lostfound.model.ClaimRequest;
import com.lostfound.model.FoundItem;
import com.lostfound.model.Item;
import com.lostfound.model.LostItem;
import com.lostfound.model.Student;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * COLLEGE LOST AND FOUND PORTAL
 * Generates initial sample records on the first run.
 */
public final class SeedData {
    private SeedData() {
    }

    public static void createInitialDataIfEmpty(FileManager fileManager) {
        if (fileManager.hasExistingData()) {
            return;
        }

        LocalDate today = LocalDate.now();
        String d0 = today.toString();
        String d1 = today.minusDays(1).toString();
        String d2 = today.minusDays(2).toString();
        String d3 = today.minusDays(3).toString();

        List<Student> students = new ArrayList<>();
        students.add(new Student("22IT101", "Arun Kumar", "IT", "pass123"));
        students.add(new Student("22IT102", "Priya Dharshini", "IT", "pass123"));
        students.add(new Student("22CS201", "Karthik Raja", "CSE", "pass123"));

        List<Item> items = new ArrayList<>();
        // 3 Lost Items (OPEN)
        items.add(new LostItem(
                "LST-1001",
                "Casio Scientific Calculator",
                "Electronics",
                "IT Department",
                d2,
                "Casio fx-991EX black calculator with initials AK written on the back cover.",
                "9876543210",
                "22IT101",
                "OPEN"
        ));
        items.add(new LostItem(
                "LST-1002",
                "TCE College ID Card",
                "ID Card",
                "Library",
                d1,
                "Blue lanyard with student ID card for 22IT102 lost near the reference section.",
                "9876543211",
                "22IT102",
                "OPEN"
        ));
        items.add(new LostItem(
                "LST-1003",
                "Steel Water Bottle",
                "Water Bottle",
                "Canteen",
                d0,
                "Milton silver stainless steel bottle 750ml with a black cap.",
                "9876543212",
                "22CS201",
                "OPEN"
        ));

        // 4 Found Items (2 VERIFIED, 2 PENDING)
        items.add(new FoundItem(
                "FND-1001",
                "Brown Leather Wallet",
                "Wallet",
                "Main Block",
                d3,
                "Brown bifold wallet containing metro card and two passport photos.",
                "9842101122",
                "22CS201",
                "VERIFIED",
                "Security Office"
        ));
        items.add(new FoundItem(
                "FND-1002",
                "Object Oriented Programming Book",
                "Book",
                "Library",
                d1,
                "Herbert Schildt Java Complete Reference textbook with sticky notes inside.",
                "9842102233",
                "22IT101",
                "VERIFIED",
                "Library Desk"
        ));
        items.add(new FoundItem(
                "FND-1003",
                "Hostel Room Keychain",
                "Keys",
                "Parking Area",
                d1,
                "Two brass keys attached to a green TCE keychain.",
                "9842103344",
                "22IT102",
                "PENDING",
                "Security Office"
        ));
        items.add(new FoundItem(
                "FND-1004",
                "USB-C Pen Drive 64GB",
                "Electronics",
                "IT Department",
                d0,
                "SanDisk silver metallic 64GB USB drive left in Lab 2.",
                "9842104455",
                "22IT101",
                "PENDING",
                "Department Office"
        ));

        // 1 Pending Claim (22IT102 claiming FND-1001 reported by 22CS201)
        List<ClaimRequest> claims = new ArrayList<>();
        claims.add(new ClaimRequest(
                "CLM-1001",
                "FND-1001",
                "22IT102",
                "It has a torn corner on the inner pocket and a Madurai bus pass inside.",
                d1,
                "PENDING"
        ));

        fileManager.writeUsers(students);
        fileManager.writeItems(items);
        fileManager.writeClaims(claims);
    }
}
