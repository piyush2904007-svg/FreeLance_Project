# Object-Oriented Architecture Class Diagram

This Mermaid diagram illustrates the class hierarchy, interfaces, and design patterns utilized across the **Freelance Project Marketplace Platform**.

```mermaid
classDiagram
    %% Interfaces
    class Searchable {
        <<interface>>
        +matchesKeyword(String keyword) boolean
        +matchesCategory(String category) boolean
        +matchesBudget(double min, double max) boolean
        +matchesSkills(List~String~ skills) boolean
    }

    class Rateable {
        <<interface>>
        +getAverageRating() double
        +getReviewCount() int
        +updateRating(double newRating) void
    }

    class Notifiable {
        <<interface>>
        +notifyUser(String message) void
    }

    class Repository~T, ID~ {
        <<interface>>
        +save(T entity) T
        +findById(ID id) Optional~T~
        +findAll() List~T~
        +update(T entity) boolean
        +deleteById(ID id) boolean
    }

    %% Base User & Subclasses
    class User {
        <<abstract>>
        -int id
        -String username
        -String passwordHash
        -Role role
        -String fullName
        -String email
        -String bio
        -boolean blocked
        -LocalDateTime createdAt
        +getDashboardSummary()* String
        +getPermissions()* List~String~
        +getId() int
        +getUsername() String
        +getPasswordHash() String
        +getRole() Role
        +getFullName() String
        +getEmail() String
        +isBlocked() boolean
    }

    class Client {
        -int postedProjectsCount
        +getDashboardSummary() String
        +getPermissions() List~String~
        +getPostedProjectsCount() int
    }

    class Freelancer {
        -double hourlyRate
        -List~String~ skills
        -String portfolioUrl
        -double averageRating
        -int reviewCount
        +getDashboardSummary() String
        +getPermissions() List~String~
        +getAverageRating() double
        +updateRating(double newRating) void
        +getSkills() List~String~
        +addSkill(String skill) void
    }

    class Admin {
        +getDashboardSummary() String
        +getPermissions() List~String~
    }

    User <|-- Client : Inheritance
    User <|-- Freelancer : Inheritance
    User <|-- Admin : Inheritance
    Rateable <|.. Freelancer : Implements

    %% Domain Entities
    class Project {
        -int id
        -int clientId
        -String clientName
        -String title
        -String description
        -String category
        -List~String~ skillsRequired
        -double budget
        -LocalDate deadline
        -ProjectStatus status
        -Integer hiredFreelancerId
        -String hiredFreelancerName
        -LocalDateTime createdAt
        +transitionTo(ProjectStatus next) void
        +matchesKeyword(String keyword) boolean
        +matchesCategory(String category) boolean
        +matchesBudget(double min, double max) boolean
        +matchesSkills(List~String~ skills) boolean
    }

    class Proposal {
        -int id
        -int projectId
        -int freelancerId
        -String coverLetter
        -double bidAmount
        -int deliveryDays
        -ProposalStatus status
        -LocalDateTime createdAt
    }

    class Milestone {
        -int id
        -int projectId
        -String title
        -String description
        -double amount
        -MilestoneStatus status
        -LocalDateTime createdAt
    }

    class Review {
        -int id
        -int projectId
        -int reviewerId
        -int revieweeId
        -int rating
        -String comment
        -LocalDateTime createdAt
    }

    class Message {
        -int id
        -int projectId
        -int senderId
        -int receiverId
        -String content
        -LocalDateTime createdAt
    }

    class Notification {
        -int id
        -int userId
        -String message
        -boolean read
        -LocalDateTime createdAt
    }

    Searchable <|.. Project : Implements
    Project "1" *-- "many" Proposal : Contains
    Project "1" *-- "many" Milestone : Contains
    Project "1" *-- "many" Review : Contains
    Project "1" *-- "many" Message : Contains

    %% Enums
    class Role {
        <<enumeration>>
        CLIENT
        FREELANCER
        ADMIN
    }

    class ProjectStatus {
        <<enumeration>>
        OPEN
        IN_PROGRESS
        SUBMITTED
        COMPLETED
        CANCELLED
        +canTransitionTo(ProjectStatus next) boolean
    }

    class ProposalStatus {
        <<enumeration>>
        PENDING
        ACCEPTED
        REJECTED
    }

    class MilestoneStatus {
        <<enumeration>>
        PENDING
        FUNDED
        RELEASED
    }

    %% Repositories
    class UserRepository {
        +findByUsername(String u) Optional~User~
        +findByEmail(String e) Optional~User~
        +updateBlockedStatus(int uid, boolean b) boolean
    }

    class ProjectRepository {
        +findByClientId(int cid) List~Project~
        +findByHiredFreelancerId(int fid) List~Project~
        +updateStatus(int pid, ProjectStatus s, Integer fid) boolean
    }

    Repository <|.. UserRepository : Implements
    Repository <|.. ProjectRepository : Implements
```
