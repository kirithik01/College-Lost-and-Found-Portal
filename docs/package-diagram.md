# Package & Layer Diagram — COLLEGE LOST AND FOUND PORTAL

This diagram illustrates the layered package architecture of the **COLLEGE LOST AND FOUND PORTAL** (`Main` → `web` → `service` → `util` / `model` / `exception` → `data` files).

```mermaid
flowchart TD
    Browser["Web Browser (web/index.html, student.html, admin.html, js/*.js)"]
    Main["com.lostfound.Main (Application Entry Point)"]

    subgraph WebLayer["com.lostfound.web"]
        ApiServer["ApiServer (com.sun.net.httpserver.HttpServer)"]
        AuthHandler["AuthHandler (/api/auth/*)"]
        ItemHandler["ItemHandler (/api/items/*)"]
        ClaimHandler["ClaimHandler (/api/claims/*)"]
        AdminHandler["AdminHandler (/api/admin/*)"]
        StaticHandler["StaticFileHandler (/)"]
    end

    subgraph ServiceLayer["com.lostfound.service"]
        AuthService["AuthService"]
        ItemService["ItemService"]
        ClaimService["ClaimService"]
    end

    subgraph DomainAndSupport["Core Domain, Utilities & Exceptions"]
        Model["com.lostfound.model<br/>Person, Student, Admin, Matchable,<br/>Item, LostItem, FoundItem, ClaimRequest"]
        Util["com.lostfound.util<br/>FileManager, Validator, SeedData, JsonUtil"]
        Exception["com.lostfound.exception<br/>InvalidInputException,<br/>ItemNotFoundException, DuplicateClaimException"]
    end

    subgraph Storage["CSV File Storage (data/)"]
        UsersTxt["data/users.txt"]
        ItemsTxt["data/items.txt"]
        ClaimsTxt["data/claims.txt"]
    end

    Browser <-->|HTTP / JSON & Static Files| ApiServer
    Main --> ApiServer
    Main --> AuthService
    Main --> ItemService
    Main --> ClaimService
    Main --> Util

    ApiServer --> AuthHandler
    ApiServer --> ItemHandler
    ApiServer --> ClaimHandler
    ApiServer --> AdminHandler
    ApiServer --> StaticHandler

    AuthHandler --> AuthService
    ItemHandler --> ItemService
    ItemHandler --> ClaimService
    ClaimHandler --> ClaimService
    ClaimHandler --> ItemService
    AdminHandler --> ItemService
    AdminHandler --> ClaimService

    AuthService --> Model
    ItemService --> Model
    ClaimService --> Model

    AuthService --> Util
    ItemService --> Util
    ClaimService --> Util

    AuthService --> Exception
    ItemService --> Exception
    ClaimService --> Exception

    WebLayer --> Exception
    WebLayer --> Util

    Util -->|BufferedReader / BufferedWriter<br/>Background ExecutorService| UsersTxt
    Util -->|BufferedReader / BufferedWriter<br/>Background ExecutorService| ItemsTxt
    Util -->|BufferedReader / BufferedWriter<br/>Background ExecutorService| ClaimsTxt
```
