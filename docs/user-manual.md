# User Manual — COLLEGE LOST AND FOUND PORTAL

**Institution:** Thiagarajar College of Engineering, Madurai-15  
**Course:** 22IT321 Object Oriented Programming  

---

## Part 1: Student Guide

### 1. Register or Log In
1. Start the application and open `http://localhost:8080` in your browser.
2. **Existing students:** Stay on the **Student Login** tab, enter your **Roll Number** (for example `22IT101`) and **Password** (`pass123`), then click **Login as Student**.
3. **New students:** Click the **Register** tab, fill in your Roll Number, Full Name, Department, and Password (minimum 4 characters), and click **Create Student Account**.

### 2. Student Dashboard
After signing in, the **Dashboard** shows four summary cards:
- **My Lost Reports** – number of lost items you reported.
- **My Found Reports** – number of found items you uploaded.
- **Lost Items on Campus** – currently `OPEN` lost reports across campus.
- **Found Items Ready to Claim** – `VERIFIED` found items awaiting their owner.

Below the cards, the **Recent Campus Items** table shows the latest public items.

### 3. Report a Lost Item
1. Click **Report Lost Item** in the navigation bar.
2. Enter the **Item Name**, select the **Category** and **Campus Location**, choose the **Date Lost** (cannot be a future date), enter a **10-digit Contact Number**, and write a clear **Description**.
3. Click **Submit Lost Item Report**. The portal assigns an ID in the format `LST-1001` with status `OPEN`.

### 4. Report a Found Item
1. Click **Report Found Item** in the navigation bar.
2. Fill in the item details, select where the item was handed over (**Security Office**, **Department Office**, or **Library Desk**), and submit.
3. The portal assigns an ID in the format `FND-1001` with status `PENDING`. It remains hidden from other students until verified by the Administrator.

### 5. Search & Filter Items
1. Click **Search & Filter** in the navigation bar.
2. Type in the **Item Name / Keyword** box for instant live filtering, or filter by **Category**, **Location**, **Date**, and **Type** (`Lost` / `Found`).
3. Click **Clear** to reset all filters.
4. Click **View Details** on any row to see all fields of the item.

### 6. Submit a Claim Request
1. Open the details modal of a `VERIFIED` found item (that you did not report yourself).
2. Click **Claim This Item**.
3. Enter your **Proof of Ownership** (minimum 10 characters describing unique marks, contents, or identifiers) and click **Submit Claim Request**.
4. The system creates a claim with ID format `CLM-1001` and status `PENDING`. Duplicate claims for the same item by the same student are prevented.

### 7. Track Claims in "My Claims"
1. Click **My Claims** in the navigation bar.
2. Check the **Status** column (`PENDING`, `APPROVED`, or `REJECTED`) and the **Next Step** column.
3. When a claim is `APPROVED`, the **Next Step** column tells you which campus office (`Security Office`, `Department Office`, or `Library Desk`) holds your item for collection with your College ID card.

---

## Part 2: Administrator Guide

### 1. Administrator Login
1. Open `http://localhost:8080`.
2. Click the **Admin Login** tab.
3. Enter the administrator password (`admin123`) and click **Login as Administrator**.

### 2. Administrator Dashboard
The Admin Dashboard displays five live counters:
- **Lost Reports**
- **Found Reports**
- **Awaiting Verification** (`PENDING` found items)
- **Pending Claims** (`PENDING` claim requests)
- **Items Returned** (`CLAIMED` found items)

Below the counters is the **Latest Reports** table with a **View** button for inspecting full item details.

### 3. Verify or Reject Found Items
1. Click **Verification & Claims** in the navigation bar.
2. Under **Found Items Awaiting Verification**, review newly reported found items and where they were handed over.
3. Click **Verify** to mark the item `VERIFIED` (making it visible and claimable by students) or **Reject** to mark it `REJECTED`.

### 4. Approve or Reject Claim Requests
1. On the **Verification & Claims** page, scroll to **Claim Requests**.
2. Read the student's **Proof of Ownership** carefully against the found item's description.
3. Click **Approve** to award the claim (`APPROVED`), automatically mark the item as `CLAIMED`, and automatically reject any other pending claims for the same item — or click **Reject** if the proof does not match.

### 5. Search All Records
1. Click **All Items** in the navigation bar.
2. Search or filter across every lost and found item in the system regardless of status (`OPEN`, `PENDING`, `VERIFIED`, `REJECTED`, `CLAIMED`).
