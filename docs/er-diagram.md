# Entity-Relationship (ER) Diagram

This diagram visualizes the relational schema stored in the local SQLite database (`marketplace.db`).

```mermaid
erDiagram
    USERS ||--o{ PROJECTS : "posts (as client)"
    USERS ||--o{ PROJECTS : "hired on (as freelancer)"
    USERS ||--o{ PROPOSALS : "submits"
    PROJECTS ||--o{ PROPOSALS : "receives"
    PROJECTS ||--o{ MILESTONES : "contains"
    PROJECTS ||--o{ REVIEWS : "evaluated in"
    USERS ||--o{ REVIEWS : "writes (reviewer)"
    USERS ||--o{ REVIEWS : "receives (reviewee)"
    PROJECTS ||--o{ MESSAGES : "hosts chat for"
    USERS ||--o{ MESSAGES : "sends"
    USERS ||--o{ MESSAGES : "receives"
    USERS ||--o{ NOTIFICATIONS : "receives"

    USERS {
        INTEGER id PK
        TEXT username UK
        TEXT password_hash
        TEXT role
        TEXT full_name
        TEXT email UK
        TEXT bio
        TEXT skills
        REAL hourly_rate
        TEXT portfolio_url
        REAL average_rating
        INTEGER review_count
        INTEGER is_blocked
        TEXT created_at
    }

    PROJECTS {
        INTEGER id PK
        INTEGER client_id FK
        TEXT title
        TEXT description
        TEXT category
        TEXT skills_required
        REAL budget
        TEXT deadline
        TEXT status
        INTEGER hired_freelancer_id FK
        TEXT created_at
        TEXT updated_at
    }

    PROPOSALS {
        INTEGER id PK
        INTEGER project_id FK
        INTEGER freelancer_id FK
        TEXT cover_letter
        REAL bid_amount
        INTEGER delivery_days
        TEXT status
        TEXT created_at
    }

    MILESTONES {
        INTEGER id PK
        INTEGER project_id FK
        TEXT title
        TEXT description
        REAL amount
        TEXT status
        TEXT created_at
    }

    REVIEWS {
        INTEGER id PK
        INTEGER project_id FK
        INTEGER reviewer_id FK
        INTEGER reviewee_id FK
        INTEGER rating
        TEXT comment
        TEXT created_at
    }

    MESSAGES {
        INTEGER id PK
        INTEGER project_id FK
        INTEGER sender_id FK
        INTEGER receiver_id FK
        TEXT content
        TEXT created_at
    }

    NOTIFICATIONS {
        INTEGER id PK
        INTEGER user_id FK
        TEXT message
        INTEGER is_read
        TEXT created_at
    }
```
