# Object-Oriented Programming (OOP) Concepts Mapping

This document provides an explicit academic mapping of syllabus OOP concepts to their exact locations within the project codebase.

| OOP Concept | Project File(s) / Class | Specific Method / Demonstration Detail |
|---|---|---|
| **Classes & Objects** | `com.marketplace.model.*` (`User`, `Project`, `Proposal`, `Milestone`, `Review`, `Message`) | Stateful representations of marketplace domain entities instantiated during execution. |
| **Encapsulation** | `User.java`, `Project.java`, `Proposal.java` | All fields are `private` with explicit validated accessors/mutators (`getId()`, `setTitle()`, `transitionTo()`). |
| **Abstraction** | `User.java` (abstract class), `Searchable.java`, `Rateable.java`, `Notifiable.java` | `User` defines abstract contracts `getDashboardSummary()` and `getPermissions()` leaving implementation to specialized roles. |
| **Inheritance** | `Client.java`, `Freelancer.java`, `Admin.java` extends `User.java` | Subclasses inherit identity, credentials, timestamps, and account status from base `User`. |
| **Polymorphism (Dynamic Method Dispatch)** | `Client.java`, `Freelancer.java`, `Admin.java` | Overriding `getDashboardSummary()` and `getPermissions()`. Calling `user.getDashboardSummary()` executes subclass-specific behavior at runtime. |
| **Interfaces** | `Searchable.java`, `Rateable.java`, `Notifiable.java`, `Repository.java` | Multiple interface implementation (`Freelancer` implements `Rateable`, `Project` implements `Searchable`). |
| **Constructors & Overloading** | `User.java`, `Client.java`, `Freelancer.java`, `Project.java` | Multiple overloaded constructors: default, basic details, and full database hydration constructor (`super(...)` chaining). |
| **Method Overriding (`@Override`)** | `Client.java`, `Freelancer.java`, `Admin.java` | Overriding `getDashboardSummary()`, `getPermissions()`, `toString()`, `equals()`, and `hashCode()`. |
| **Collections Framework** | `Project.java`, `Freelancer.java`, `ProjectService.java`, `StatisticsService.java` | Heavy usage of `List<String>`, `ArrayList`, `Map<String, Object>`, `Set<String>`, `HashSet`, and `Collections.unmodifiableList()`. |
| **Generics** | `Repository<T, ID>` | Generic Data Access Object pattern: `T` (Entity Type) and `ID` (Identifier Type) implemented by `UserRepository`, `ProjectRepository`, etc. |
| **Java Streams & Lambdas** | `ProjectService.java`, `SkillMatchUtil.java`, `StatisticsService.java` | `.stream().filter(...).sorted(...).collect(Collectors.toList())` for in-memory filtering and ranking projects by skill-match score. |
| **Custom Exceptions Hierarchy** | `com.marketplace.exception.*` | `MarketplaceException` (base) extended by `AuthenticationException`, `AuthorizationException`, `ValidationException`, `ResourceNotFoundException`, and `InvalidStatusTransitionException`. |
| **Enums with Behavior** | `Role.java`, `ProjectStatus.java`, `ProposalStatus.java`, `MilestoneStatus.java` | `ProjectStatus` embeds state-machine validation logic inside `canTransitionTo(ProjectStatus next)`. |
| **Packages & Modularity** | `com.marketplace.*` | Structured architecture separated into `model`, `repository`, `service`, `web`, `security`, `exception`, `util`, and `app`. |
| **JDBC API & PreparedStatement** | `DatabaseManager.java`, `UserRepository.java`, `ProjectRepository.java` | `Connection`, `DriverManager`, `PreparedStatement` with parameterized queries `?` preventing SQL injection, transaction handling, and `ResultSet` mapping. |
| **Singleton Design Pattern** | `DatabaseManager.java` | `getInstance()` ensures a single database connection coordinator throughout the JVM lifecycle. |
