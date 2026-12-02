# Class Diagram — COLLEGE LOST AND FOUND PORTAL

This Mermaid class diagram reflects the actual Java classes, fields, methods, and OOP relationships implemented in `src/com/lostfound/`.

```mermaid
classDiagram
    direction TB

    class Matchable {
        <<interface>>
        +matches(String keyword) boolean
    }

    class Person {
        <<abstract>>
        -String id
        -String name
        -String password
        +Person(String id, String name, String password)
        +getId() String
        +getName() String
        +getPassword() String
        +getRole()* String
    }

    class Student {
        -String department
        +Student(String rollNumber, String name, String department, String password)
        +getRollNumber() String
        +getDepartment() String
        +getRole() String
    }

    class Admin {
        +Admin(String id, String name, String password)
        +getRole() String
    }

    class Item {
        <<abstract>>
        -String itemId
        -String itemName
        -String category
        -String location
        -String date
        -String description
        -String contactNumber
        -String reportedBy
        -String status
        +getItemId() String
        +getItemName() String
        +getCategory() String
        +getLocation() String
        +getDate() String
        +getDescription() String
        +getContactNumber() String
        +getReportedBy() String
        +getStatus() String
        +setStatus(String status) void
        +getItemType()* String
        +isPublic()* boolean
        +getSummary() String
        +matches(String keyword) boolean
    }

    class LostItem {
        +LostItem(...)
        +getItemType() String
        +isPublic() boolean
        +getSummary() String
    }

    class FoundItem {
        -String handedOverAt
        +FoundItem(..., String handedOverAt)
        +getHandedOverAt() String
        +getItemType() String
        +isPublic() boolean
        +getSummary() String
    }

    class ClaimRequest {
        -String claimId
        -String itemId
        -String studentRollNumber
        -String proofDescription
        -String requestDate
        -String status
        +getClaimId() String
        +getItemId() String
        +getStudentRollNumber() String
        +getProofDescription() String
        +getRequestDate() String
        +getStatus() String
        +setStatus(String status) void
    }

    class InvalidInputException {
        <<exception>>
        +InvalidInputException(String message)
    }

    class ItemNotFoundException {
        <<exception>>
        +ItemNotFoundException(String message)
    }

    class DuplicateClaimException {
        <<exception>>
        +DuplicateClaimException(String message)
    }

    class AuthService {
        -FileManager fileManager
        -HashMap~String, Student~ students
        -HashMap~String, Person~ sessions
        -Admin admin
        +registerStudent(String, String, String, String) Student
        +loginStudent(String, String) String
        +loginAdmin(String) String
        +getPersonByToken(String) Person
        +getStudentByRoll(String) Student
        +logout(String) void
    }

    class ItemService {
        -FileManager fileManager
        -ArrayList~Item~ itemList
        -HashMap~String, Item~ itemMap
        +reportLostItem(...) LostItem
        +reportFoundItem(...) FoundItem
        +getItemById(String) Item
        +search(String keyword) List~Item~
        +search(String keyword, String category, String location, String date, String type) List~Item~
        +searchAll(String, String, String, String, String) List~Item~
        +getItemsByReporter(String) List~Item~
        +getPendingFoundItems() List~FoundItem~
        +verifyFoundItem(String, boolean) FoundItem
        +markItemClaimed(String) void
    }

    class ClaimService {
        -FileManager fileManager
        -ItemService itemService
        -ArrayList~ClaimRequest~ claims
        +submitClaim(String, String, String) ClaimRequest
        +processClaim(String, boolean) ClaimRequest
        +hasStudentClaimedItem(String, String) boolean
        +getClaimsByStudent(String) List~ClaimRequest~
        +getAllClaimsNewestFirst() List~ClaimRequest~
    }

    class FileManager {
        -File dataDir
        -File usersFile
        -File itemsFile
        -File claimsFile
        -ExecutorService saveExecutor
        +hasExistingData() boolean
        +loadUsers() List~Student~
        +loadItems() List~Item~
        +loadClaims() List~ClaimRequest~
        +saveUsersAsync(List~Student~) void
        +saveItemsAsync(List~Item~) void
        +saveClaimsAsync(List~ClaimRequest~) void
        +shutdown() void
    }

    class Validator {
        +requireNonEmpty(String, String)$ String
        +validateRollNumber(String)$ String
        +validatePassword(String)$ String
        +validatePhone(String)$ String
        +validateDate(String)$ String
        +validateProof(String)$ String
    }

    class JsonUtil {
        +escape(String)$ String
        +quote(String)$ String
        +errorJson(String)$ String
        +messageJson(String)$ String
        +arrayJson(List~String~)$ String
        +parseObject(String)$ Map~String, String~
    }

    class SeedData {
        +createInitialDataIfEmpty(FileManager)$ void
    }

    class BaseHandler {
        <<abstract>>
        #AuthService authService
        #readRequestBody(HttpExchange) String
        #sendJson(HttpExchange, int, String) void
        #sendError(HttpExchange, int, String) void
        #getAuthenticatedUser(HttpExchange) Person
    }

    class AuthHandler {
        +handle(HttpExchange) void
    }

    class ItemHandler {
        -ItemService itemService
        -ClaimService claimService
        +handle(HttpExchange) void
    }

    class ClaimHandler {
        -ClaimService claimService
        -ItemService itemService
        +handle(HttpExchange) void
    }

    class AdminHandler {
        -ItemService itemService
        -ClaimService claimService
        +handle(HttpExchange) void
    }

    class StaticFileHandler {
        -File webRoot
        +handle(HttpExchange) void
    }

    class ApiServer {
        -int port
        -HttpServer server
        +start() void
        +stop() void
    }

    class Main {
        -int PORT$
        +main(String[] args)$ void
    }

    Person <|-- Student : extends
    Person <|-- Admin : extends
    Matchable <|.. Item : implements
    Item <|-- LostItem : extends
    Item <|-- FoundItem : extends

    BaseHandler <|-- AuthHandler : extends
    BaseHandler <|-- ItemHandler : extends
    BaseHandler <|-- ClaimHandler : extends
    BaseHandler <|-- AdminHandler : extends

    AuthService o-- Student : manages
    AuthService *-- Admin : holds
    AuthService --> FileManager : persists via
    AuthService ..> Validator : validates with
    AuthService ..> InvalidInputException : throws

    ItemService o-- Item : manages
    ItemService --> FileManager : persists via
    ItemService ..> Validator : validates with
    ItemService ..> InvalidInputException : throws
    ItemService ..> ItemNotFoundException : throws

    ClaimService o-- ClaimRequest : manages
    ClaimService --> ItemService : queries & updates
    ClaimService --> FileManager : persists via
    ClaimService ..> Validator : validates with
    ClaimService ..> InvalidInputException : throws
    ClaimService ..> ItemNotFoundException : throws
    ClaimService ..> DuplicateClaimException : throws

    SeedData ..> FileManager : seeds
    ApiServer *-- AuthHandler
    ApiServer *-- ItemHandler
    ApiServer *-- ClaimHandler
    ApiServer *-- AdminHandler
    ApiServer *-- StaticFileHandler
    Main ..> FileManager : creates
    Main ..> SeedData : runs
    Main ..> AuthService : creates
    Main ..> ItemService : creates
    Main ..> ClaimService : creates
    Main ..> ApiServer : starts
```
