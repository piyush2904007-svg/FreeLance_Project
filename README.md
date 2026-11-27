# Freelance Project Marketplace Platform

> **BTech CSE Group Project**  
> **Course:** Object Oriented Techniques Using JAVA  
> **Theme:** UN Sustainable Development Goal 8 (SDG-8) — *Decent Work and Economic Growth*

A complete, self-contained, and lightweight Freelance Marketplace built strictly with free and local technologies: **Java 17**, **Maven**, **SQLite via JDBC**, **Javalin**, **JUnit 5**, and a **vanilla HTML/CSS/JS frontend**.

---

## 🌟 Key Features

1. **Role-Based Authentication & Authorization:**
   - Three distinct roles: **Client**, **Freelancer**, and **Admin**.
   - Secure password hashing using **jBCrypt** (`$2a$`).
   - Session-token authentication and role-guarded endpoints.
2. **Project Posting & Lifecycle Management:**
   - Clients create, edit, and manage projects (Budget, Category, Required Skills, Deadline).
   - Enforced finite-state machine: `OPEN` &rarr; `IN_PROGRESS` &rarr; `SUBMITTED` &rarr; `COMPLETED` (or `CANCELLED`).
3. **Proposals & Smart Bidding:**
   - Freelancers search and filter projects by keyword, category, and budget.
   - **Skill-Match Scoring Engine** ranks projects based on overlap between required skills and freelancer capabilities.
   - Clients review proposals, accept winning bids, and immediately hire freelancers.
4. **Simulated Escrow Ledger & Milestones:**
   - Clients create escrow milestones, fund them into escrow, and release payments upon satisfactory delivery.
5. **Two-Way Reviews & Ratings:**
   - After project completion, both parties rate and review each other; updates the freelancer's live average star rating.
6. **In-App Messaging & Notifications:**
   - Direct project chat between client and hired freelancer.
   - In-app notification alerts for new bids, acceptance, and payment release.
7. **System Administration & Moderation:**
   - Admins can suspend/unblock users, remove fraudulent postings, and view platform metrics.
8. **Interactive Dual-Mode Interface:**
   - **Web UI:** Modern, responsive single-page application served directly from Javalin at `http://localhost:8080`.
   - **CLI Mode (`--cli`):** Terminal-based workflow designed for offline evaluations and viva presentations.

---

## 🏗️ Object-Oriented Programming (OOP) Demonstration

The platform was architected to cleanly illustrate core OOP techniques taught in university curricula:
- **Abstraction:** Abstract class `User` with abstract methods `getDashboardSummary()` and `getPermissions()`. Interfaces `Searchable`, `Rateable`, `Notifiable`, and `Repository<T, ID>`.
- **Inheritance:** Concrete subclasses `Client`, `Freelancer`, and `Admin` extending base `User`.
- **Polymorphism:** Dynamic method dispatch on subclass permissions and dashboard summaries.
- **Encapsulation:** Private domain fields with validation rules in setters and constructors.
- **Generics:** Generic repository pattern `Repository<T, ID>` implemented across all JDBC DAOs.
- **Collections & Streams:** Java Streams, lambdas, and Collections API for search ranking and metrics.
- **Custom Exception Hierarchy:** `MarketplaceException` extended by `AuthenticationException`, `AuthorizationException`, `ValidationException`, `ResourceNotFoundException`, and `InvalidStatusTransitionException`.
- **Robust JDBC:** SQL injection prevention using `PreparedStatement` on all database operations.

*For detailed code-to-concept mapping, see [`docs/oop-concepts-map.md`](docs/oop-concepts-map.md).*

---

## 🚀 Getting Started

### Prerequisites
- **Java Development Kit (JDK 17 or higher)**
- **Apache Maven 3.8+**

### 1. Build and Run Tests
Run the automated test suite of 27 unit and integration tests:
```bash
cd freelance-marketplace
mvn clean test
```

### 2. Package into Fat JAR
Build the standalone executable JAR containing all dependencies:
```bash
mvn clean package
```
The resulting fat JAR will be generated at `target/marketplace.jar`.

### 3. Start the Web Platform
Run the fat JAR:
```bash
java -jar target/marketplace.jar
```
Or run directly with Maven:
```bash
mvn exec:java
```
Once started, open your web browser at:  
👉 **`http://localhost:8080`**

### 4. Run Interactive CLI Mode (Viva Demo)
For viva demonstrations without a browser, run:
```bash
java -jar target/marketplace.jar --cli
```

---

## 👥 Demo Accounts (Pre-Seeded)

When the application starts for the first time, demo accounts, projects, proposals, milestones, and chat messages are automatically seeded:

| Role | Username | Password | Purpose |
|---|---|---|---|
| **Client** | `client_tech` | `Client123!` | Post projects, hire freelancers, fund/release escrow |
| **Freelancer** | `dev_arjun` | `DevPass123!` | Java specialist with 80%+ skill match, submit bids, deliver work |
| **Freelancer** | `dev_priya` | `DevPass123!` | Mobile engineer working on active Agri-Market contract |
| **Administrator** | `admin` | `Admin123!` | System moderation, user blocking/unblocking, platform analytics |

*Note: One-click demo login buttons are also available directly on the top navbar of the web interface.*

---

## 📚 Project Documentation

- [`docs/class-diagram.md`](docs/class-diagram.md): Mermaid class hierarchy and interface diagram.
- [`docs/er-diagram.md`](docs/er-diagram.md): Mermaid relational database schema.
- [`docs/oop-concepts-map.md`](docs/oop-concepts-map.md): Comprehensive OOP concept-to-code mapping.
- [`docs/test-cases.md`](docs/test-cases.md): 27 automated test cases and verification results.
- [`docs/api.md`](docs/api.md): REST API specification.
- [`FILE_TREE.md`](FILE_TREE.md): Complete component directory.

---

## ⚠️ Known Limitations & Scope Notes

- **Simulated Escrow:** The escrow mechanism maintains an internal accounting ledger inside SQLite (`MilestoneStatus.FUNDED` and `RELEASED`). It does not integrate with banking networks or external payment gateways (e.g., Stripe/Razorpay) to remain 100% free, offline, and self-contained.
- **Session Tokens:** Authentication uses cryptographically random session tokens maintained in memory with SQLite credential validation. In a multi-server production environment, this would be replaced with distributed JWTs or Redis session stores.
- **Real-Time WebSockets:** Messaging and notifications are fetched via REST polling rather than persistent WebSockets to keep network resource consumption minimal and local firewall-friendly.
