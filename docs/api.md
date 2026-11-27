# REST API Reference

The platform exposes lightweight REST endpoints built on Javalin with session token authorization and role-based access control.

### Authentication Headers
For authenticated endpoints, include either:
- Cookie: `session_token=<token>` (set automatically by web UI)
- Header: `Authorization: Bearer <token>` or `X-Session-Token: <token>`

---

## 1. Authentication (`/api/auth`)

| Method | Endpoint | Description | Role Required | Request Body |
|---|---|---|---|---|
| `POST` | `/api/auth/register` | Register new Client or Freelancer | Public | `{ username, password, role, fullName, email }` |
| `POST` | `/api/auth/login` | Authenticate with username and password | Public | `{ username, password }` |
| `POST` | `/api/auth/logout` | Invalidate current session token | Any Authenticated | None |
| `GET` | `/api/auth/me` | Fetch active profile, summary, & permissions | Any Authenticated | None |

---

## 2. User Profiles & Administration (`/api/users`)

| Method | Endpoint | Description | Role Required | Request Body |
|---|---|---|---|---|
| `GET` | `/api/users` | List all users on platform | `ADMIN` | None |
| `GET` | `/api/users/{id}` | Get user profile by ID | Any Authenticated | None |
| `PUT` | `/api/users/profile` | Update profile (bio, rate, skills) | Any Authenticated | `{ fullName, email, bio, hourlyRate, skills, portfolioUrl }` |
| `POST` | `/api/users/{id}/block` | Suspend user account | `ADMIN` | None |
| `POST` | `/api/users/{id}/unblock` | Reinstate suspended user account | `ADMIN` | None |

---

## 3. Projects (`/api/projects`)

| Method | Endpoint | Description | Role Required | Query / Request Body |
|---|---|---|---|---|
| `GET` | `/api/projects` | Search & filter projects with skill match | Public / Any | Query: `q`, `category`, `minBudget`, `maxBudget`, `status` |
| `GET` | `/api/projects/{id}` | Get project details by ID | Public / Any | None |
| `POST` | `/api/projects` | Post a new project | `CLIENT` | `{ title, description, category, skills, budget, deadline }` |
| `PUT` | `/api/projects/{id}` | Edit an open project | `CLIENT` (Owner) / `ADMIN` | `{ title, description, category, skills, budget, deadline }` |
| `DELETE` | `/api/projects/{id}` | Delete a project | `CLIENT` (Owner) / `ADMIN` | None |
| `POST` | `/api/projects/{id}/status` | Transition project status lifecycle | Owner / Hired / `ADMIN` | `{ status: "IN_PROGRESS" \| "SUBMITTED" \| "COMPLETED" \| "CANCELLED" }` |
| `GET` | `/api/my-projects` | Get current user's projects | Any Authenticated | None |

---

## 4. Proposals & Bidding (`/api/proposals`)

| Method | Endpoint | Description | Role Required | Request Body |
|---|---|---|---|---|
| `POST` | `/api/projects/{id}/proposals` | Submit proposal on an OPEN project | `FREELANCER` | `{ bidAmount, deliveryDays, coverLetter }` |
| `GET` | `/api/projects/{id}/proposals` | View proposals received for project | `CLIENT` (Owner) / `ADMIN` | None |
| `POST` | `/api/proposals/{id}/accept` | Accept bid, hire freelancer, start project | `CLIENT` (Owner) | None |
| `POST` | `/api/proposals/{id}/reject` | Reject bid | `CLIENT` (Owner) | None |
| `GET` | `/api/my-proposals` | View all proposals submitted by me | `FREELANCER` | None |

---

## 5. Simulated Escrow & Milestones (`/api/milestones`)

| Method | Endpoint | Description | Role Required | Request Body |
|---|---|---|---|---|
| `POST` | `/api/projects/{id}/milestones` | Create project milestone | `CLIENT` (Owner) | `{ title, description, amount }` |
| `GET` | `/api/projects/{id}/milestones` | List milestones for project | Public / Any | None |
| `POST` | `/api/milestones/{id}/fund` | Lock milestone funds into Escrow | `CLIENT` (Owner) | None |
| `POST` | `/api/milestones/{id}/release` | Disburse escrow funds to freelancer | `CLIENT` (Owner) | None |

---

## 6. Two-Way Reviews & Ratings (`/api/reviews`)

| Method | Endpoint | Description | Role Required | Request Body |
|---|---|---|---|---|
| `POST` | `/api/projects/{id}/reviews` | Submit rating & feedback on COMPLETED project | Project Participants | `{ rating: 1-5, comment }` |
| `GET` | `/api/projects/{id}/reviews` | Get all reviews for a project | Public / Any | None |
| `GET` | `/api/users/{id}/reviews` | Get reviews received by a user | Public / Any | None |

---

## 7. Direct Messages & Notifications

| Method | Endpoint | Description | Role Required | Request Body |
|---|---|---|---|---|
| `POST` | `/api/projects/{id}/messages` | Send in-app message | Project Client or Hired Freelancer | `{ content }` |
| `GET` | `/api/projects/{id}/messages` | Get project chat thread | Project Participants / `ADMIN` | None |
| `GET` | `/api/notifications` | Get user notifications | Any Authenticated | None |
| `POST` | `/api/notifications/{id}/read` | Mark notification as read | Recipient | None |

---

## 8. Platform Statistics (`/api/stats`)

| Method | Endpoint | Description | Role Required |
|---|---|---|---|
| `GET` | `/api/stats` | Aggregated platform metrics and SDG-8 impact score | Public / Any |
