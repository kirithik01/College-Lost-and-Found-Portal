# LOST AND FOUND PORTAL FOR COLLEGE

**Course:** 22IT321 Object Oriented Programming  
**Institution:** Thiagarajar College of Engineering, Madurai-15 (Department of Information Technology)

---

## 1. Project Description

College students frequently lose personal belongings such as ID cards, wallets, books, water bottles, keys and electronic accessories inside the college campus.

Currently, students depend on manually asking friends, security staff or department offices to find their missing belongings.

This project provides a centralized online platform where students can report lost items and upload details of found items.

The system allows users to search for missing belongings based on item name, category, location and date.

---

## 2. Core Features

- **Student Registration & Login:** Students register and sign in with their roll number and password; the Administrator signs in with a dedicated password.
- **Report Lost Item:** Students submit lost item details (`LST-1001`, status `OPEN`).
- **Report Found Item:** Students upload found item details plus the campus office where it was handed over (`Security Office`, `Department Office`, `Library Desk`). New found items get ID `FND-1001` and status `PENDING` until verified by the Administrator.
- **Search & Filter:** Live keyword search by item name plus filters by category, campus location, date, and type (`LOST` / `FOUND`).
- **Item Details & Claim Request:** Students inspect full item details and submit proof of ownership (`CLM-1001`) for `VERIFIED` found items (preventing duplicate claims or self-claims).
- **Student Dashboard & My Claims:** Live summary counts and claim status tracking showing where to collect approved items.
- **Administrator Verification & Claims Management:** Admin dashboard counters, verify/reject `PENDING` found items, approve/reject `PENDING` claims (approving sets item to `CLAIMED` and rejects competing pending claims), and search across all items.
- **Server-Side Input Validation:** Clear error messages for empty fields, non-10-digit phone numbers, invalid or future dates, short proof text, duplicate claims, and invalid login credentials.

---

## 3. Technology Stack

- **Backend:** Pure Java SE (JDK 17+) using the JDK's built-in `com.sun.net.httpserver.HttpServer` (no frameworks, no Maven/Gradle, no external libraries, no database).
- **Frontend:** Plain HTML5, CSS3, and Vanilla JavaScript (`fetch()` with JSON) served from `web/`.
- **Storage:** CSV text files in `data/` (`users.txt`, `items.txt`, `claims.txt`) loaded at startup and saved asynchronously on a background thread.
- **Execution:** Runs locally on `http://localhost:8080`.

---

## 4. Folder Structure

```text
College-Lost-and-Found-Portal/
├── src/com/lostfound/
│   ├── Main.java
│   ├── exception/
│   │   ├── DuplicateClaimException.java
│   │   ├── InvalidInputException.java
│   │   └── ItemNotFoundException.java
│   ├── model/
│   │   ├── Admin.java
│   │   ├── ClaimRequest.java
│   │   ├── FoundItem.java
│   │   ├── Item.java
│   │   ├── LostItem.java
│   │   ├── Matchable.java
│   │   ├── Person.java
│   │   └── Student.java
│   ├── service/
│   │   ├── AuthService.java
│   │   ├── ClaimService.java
│   │   └── ItemService.java
│   ├── util/
│   │   ├── FileManager.java
│   │   ├── JsonUtil.java
│   │   ├── SeedData.java
│   │   └── Validator.java
│   └── web/
│       ├── AdminHandler.java
│       ├── ApiServer.java
│       ├── AuthHandler.java
│       ├── BaseHandler.java
│       ├── ClaimHandler.java
│       ├── ItemHandler.java
│       └── StaticFileHandler.java
├── web/
│   ├── index.html
│   ├── student.html
│   ├── admin.html
│   ├── css/style.css
│   └── js/
│       ├── admin.js
│       ├── auth.js
│       ├── common.js
│       └── student.js
├── data/
│   ├── users.txt
│   ├── items.txt
│   └── claims.txt
├── docs/
│   ├── class-diagram.md
│   ├── package-diagram.md
│   ├── user-manual.md
│   └── screenshots/
├── build.bat / build.sh
├── run.bat / run.sh
├── README.md
└── .gitignore
```

---

## 5. How to Build and Run

### Windows
```bat
build.bat
run.bat
```
Or directly after building:
```bat
java -jar LostFoundPortal.jar
```

### Linux / macOS
```bash
chmod +x build.sh run.sh
./build.sh
./run.sh
```

Then open your browser to: **http://localhost:8080**

---

## 6. Sample Logins

| Role | ID / Roll Number | Password |
| :--- | :--- | :--- |
| **Student** | `22IT101` | `pass123` |
| **Student** | `22IT102` | `pass123` |
| **Student** | `22CS201` | `pass123` |
| **Administrator** | *(Admin Login tab)* | `admin123` |

---

## 7. OOP Concepts Mapping

| OOP Concept | Where It Is Implemented |
| :--- | :--- |
| **Inheritance** | `Student` and `Admin` extend `Person`; `LostItem` and `FoundItem` extend `Item`; route handlers extend `BaseHandler`. |
| **Abstraction & Interface** | Abstract classes `Person`, `Item`, and `BaseHandler`; interface `Matchable` (`matches(String keyword)`) implemented by `Item`. |
| **Polymorphism (Overriding)** | `getRole()` in `Student`/`Admin`; `getItemType()`, `isPublic()`, and `getSummary()` in `LostItem`/`FoundItem`. |
| **Polymorphism (Overloading)** | Two `search(...)` methods in `ItemService`: `search(String keyword)` and `search(String keyword, String category, String location, String date, String type)`. |
| **Exception Handling** | Custom checked exceptions `InvalidInputException`, `ItemNotFoundException`, `DuplicateClaimException`; `try / catch / finally` in `FileManager`; HTTP handlers convert exceptions to JSON error responses. |
| **Threading & Synchronization** | Single-thread `ExecutorService` in `FileManager` saves CSV files in the background; `synchronized` methods in `ClaimService` (`submitClaim`, `processClaim`) prevent conflicting claims. |
| **File Handling** | `FileManager` uses `BufferedReader` and `BufferedWriter` with `try / catch / finally` to read and write `data/users.txt`, `data/items.txt`, and `data/claims.txt`. |
| **Collections** | `ArrayList<Item>`, `HashMap<String, Item>` in `ItemService`; `ArrayList<ClaimRequest>` in `ClaimService`; `HashMap<String, Student>` in `AuthService`. |
| **Event Handling** | Backend: one `HttpHandler` class per route (`AuthHandler`, `ItemHandler`, `ClaimHandler`, `AdminHandler`). Frontend: `addEventListener` for `submit`, `click`, `change`, and live search `input` events. |

---

## 8. Documentation & Diagrams

- [Class Diagram (Mermaid)](docs/class-diagram.md)
- [Package & Layer Diagram (Mermaid)](docs/package-diagram.md)
- [User Manual (Student & Administrator)](docs/user-manual.md)
- [Screenshots](docs/screenshots/)
