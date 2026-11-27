# Project File Tree & Component Directory

```
freelance-marketplace/
├── pom.xml                                       # Maven build configuration, plugins, dependencies (Javalin, SQLite, jBCrypt, JUnit 5)
├── README.md                                     # Main project guide: setup, build, run, test instructions, and demo logins
├── FILE_TREE.md                                  # Directory layout and explanation of every source file
│
├── docs/                                         # Project Engineering & Academic Viva Documentation
│   ├── class-diagram.md                          # Mermaid class diagram illustrating OOP relationships
│   ├── er-diagram.md                             # Mermaid ER diagram of SQLite schema
│   ├── oop-concepts-map.md                       # Comprehensive matrix of 16 OOP concepts to classes/methods
│   ├── test-cases.md                             # Specification of 27 automated JUnit 5 test cases
│   └── api.md                                    # Complete REST API endpoint reference
│
├── src/
│   ├── main/
│   │   ├── java/com/marketplace/
│   │   │   ├── app/                              # Application Launchers
│   │   │   │   ├── Main.java                     # Main entrypoint: starts Javalin HTTP server or CLI mode
│   │   │   │   └── CliRunner.java                # Interactive console UI mode for viva evaluation
│   │   │   │
│   │   │   ├── model/                            # OOP Domain Models & Enums
│   │   │   │   ├── Role.java                     # Enum for user roles: CLIENT, FREELANCER, ADMIN
│   │   │   │   ├── User.java                     # Abstract base class demonstrating abstraction and encapsulation
│   │   │   │   ├── Client.java                   # Concrete subclass extending User with client permissions
│   │   │   │   ├── Freelancer.java               # Concrete subclass extending User; implements Rateable
│   │   │   │   ├── Admin.java                    # Concrete subclass extending User with system permissions
│   │   │   │   ├── Project.java                  # Project entity; implements Searchable interface
│   │   │   │   ├── ProjectStatus.java            # Enum with state machine transition rules
│   │   │   │   ├── Proposal.java                 # Entity representing bids submitted by freelancers
│   │   │   │   ├── ProposalStatus.java           # Enum for proposal states: PENDING, ACCEPTED, REJECTED
│   │   │   │   ├── Milestone.java                # Entity for escrow milestones
│   │   │   │   ├── MilestoneStatus.java          # Enum for milestone states: PENDING, FUNDED, RELEASED
│   │   │   │   ├── Review.java                   # Two-way rating & review entity
│   │   │   │   ├── Message.java                  # Direct chat message entity between project partners
│   │   │   │   ├── Notification.java             # In-app user notification entity
│   │   │   │   ├── Searchable.java               # Interface for multi-criteria project search
│   │   │   │   ├── Rateable.java                 # Interface for rating calculations
│   │   │   │   └── Notifiable.java               # Interface for receiving user notifications
│   │   │   │
│   │   │   ├── repository/                       # Generic JDBC DAOs (PreparedStatements)
│   │   │   │   ├── Repository.java               # Generic repository interface (Generics in Java)
│   │   │   │   ├── UserRepository.java           # JDBC DAO for users
│   │   │   │   ├── ProjectRepository.java        # JDBC DAO for projects
│   │   │   │   ├── ProposalRepository.java       # JDBC DAO for proposals
│   │   │   │   ├── MilestoneRepository.java      # JDBC DAO for escrow milestones
│   │   │   │   ├── ReviewRepository.java         # JDBC DAO for ratings and reviews
│   │   │   │   ├── MessageRepository.java        # JDBC DAO for direct messages
│   │   │   │   └── NotificationRepository.java   # JDBC DAO for notifications
│   │   │   │
│   │   │   ├── service/                          # Business Logic Layer
│   │   │   │   ├── UserService.java              # BCrypt auth, registration, profile updates, blocking
│   │   │   │   ├── ProjectService.java           # Project lifecycle, search, filtering, and status transitions
│   │   │   │   ├── ProposalService.java          # Bid submission, proposal evaluation, and hiring
│   │   │   │   ├── EscrowService.java            # Simulated escrow ledger (fund, release milestones)
│   │   │   │   ├── ReviewService.java            # Two-way reviews and average rating computation
│   │   │   │   ├── CommunicationService.java     # Messaging and notification dispatch
│   │   │   │   └── StatisticsService.java        # Platform metrics & SDG-8 impact calculations
│   │   │   │
│   │   │   ├── security/                         # Session & Authentication
│   │   │   │   └── SessionManager.java           # In-memory thread-safe token manager & route guards
│   │   │   │
│   │   │   ├── web/                              # Javalin REST Controllers & Router
│   │   │   │   ├── Router.java                   # HTTP routing table, static file serving, exception handling
│   │   │   │   ├── AuthController.java           # Authentication REST endpoints
│   │   │   │   ├── UserController.java           # Profile and user management endpoints
│   │   │   │   ├── ProjectController.java        # Project CRUD, status, and search endpoints
│   │   │   │   ├── ProposalController.java       # Proposal and bidding endpoints
│   │   │   │   ├── EscrowController.java         # Escrow milestone funding/release endpoints
│   │   │   │   ├── ReviewController.java         # Ratings and reviews endpoints
│   │   │   │   ├── CommunicationController.java  # Chat and notification endpoints
│   │   │   │   └── StatsController.java          # Metrics and SDG-8 analytics endpoint
│   │   │   │
│   │   │   ├── exception/                        # Custom Exception Hierarchy
│   │   │   │   ├── MarketplaceException.java     # Base unchecked runtime exception
│   │   │   │   ├── AuthenticationException.java  # 401 Unauthorized errors
│   │   │   │   ├── AuthorizationException.java   # 403 Forbidden errors
│   │   │   │   ├── ValidationException.java      # 400 Bad Request input validation errors
│   │   │   │   ├── ResourceNotFoundException.java# 404 Entity not found errors
│   │   │   │   └── InvalidStatusTransitionException.java # 409 State transition conflict errors
│   │   │   │
│   │   │   └── util/                             # Utilities & Seeders
│   │   │       ├── DatabaseManager.java          # SQLite JDBC connection manager & schema initializer
│   │   │       ├── ValidationUtil.java           # Input format, email regex, and value validators
│   │   │       ├── SkillMatchUtil.java           # Jaccard/overlap skill matching algorithm
│   │   │       └── DataSeeder.java               # Automated initial sample data loader
│   │   │
│   │   └── resources/
│   │       └── public/                           # Single-Page Web Frontend (Vanilla HTML5/CSS3/ES6)
│   │           ├── index.html                    # Responsive frontend layout with modals & dashboards
│   │           ├── css/
│   │           │   └── style.css                 # Modern CSS styles, status tags, cards, and bar charts
│   │           └── js/
│   │               └── app.js                    # Vanilla JS REST client, auth state, and dynamic rendering
│   │
│   └── test/
│       └── java/com/marketplace/
│           ├── BaseTest.java                     # Base test setup with isolated temporary SQLite database
│           ├── UserAndSecurityTest.java          # Tests for auth, BCrypt, validation, and polymorphism (9 tests)
│           ├── ProjectLifecycleTest.java         # Tests for status transitions, search, and permissions (7 tests)
│           ├── ProposalAndEscrowTest.java        # Tests for bids, acceptance, hiring, and milestones (6 tests)
│           └── ReviewAndSkillsTest.java          # Tests for two-way ratings, reviews, and skill-matching (5 tests)
```
