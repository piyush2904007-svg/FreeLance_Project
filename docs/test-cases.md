# Comprehensive Test Cases & Validation Matrix

This document records the automated JUnit 5 test suite validating business rules, authorization boundaries, status transitions, and data integrity.

| Test ID | Test Name | Scenario / Input | Expected Result | Status |
|---|---|---|---|---|
| **TC-SEC-01** | `testSuccessfulClientRegistration` | Valid username, email, full name, role `CLIENT`, password | User saved in SQLite; BCrypt hash prefix `$2a$` generated; ID > 0 | Passed |
| **TC-SEC-02** | `testInvalidEmailRegistration` | Email formatted as `invalid-email` | Throws `ValidationException`: "Invalid email format" | Passed |
| **TC-SEC-03** | `testShortPasswordRegistration` | Password with length 3 (`123`) | Throws `ValidationException`: "Password must be at least 6 characters" | Passed |
| **TC-SEC-04** | `testDuplicateUsernameRegistration` | Register user with already existing username | Throws `ValidationException`: "Username is already taken" | Passed |
| **TC-SEC-05** | `testSuccessfulAuthentication` | Correct username and matching plain password | Returns matching `User` domain model | Passed |
| **TC-SEC-06** | `testFailedAuthenticationWrongPassword`| Incorrect password provided during login | Throws `AuthenticationException`: "Invalid username or password" | Passed |
| **TC-SEC-07** | `testBlockedUserLoginRejection` | Admin sets `is_blocked = 1` for client; client logs in | Throws `AuthorizationException`: "Account is suspended" | Passed |
| **TC-SEC-08** | `testAdminSelfBlockRejection` | Admin attempts to block their own account | Throws `ValidationException`: "Cannot block own account" | Passed |
| **TC-SEC-09** | `testUserPolymorphism` | Subclass instantiation of Client, Freelancer, Admin | Subclasses return distinct dashboard summaries and permissions | Passed |
| **TC-PRJ-01** | `testProjectCreation` | Client posts project with valid title, budget ($1500), deadline (+30d) | Project created with status `OPEN`; skills parsed correctly | Passed |
| **TC-PRJ-02** | `testFreelancerCannotCreateProject` | Freelancer attempts to call `createProject` | Throws `AuthorizationException`: "Only Clients can post projects" | Passed |
| **TC-PRJ-03** | `testPastDeadlineRejection` | Project created with deadline in the past (-1d) | Throws `ValidationException`: "Deadline cannot be in the past" | Passed |
| **TC-PRJ-04** | `testValidStatusLifecycle` | Transition `OPEN` -> `IN_PROGRESS` -> `SUBMITTED` -> `COMPLETED` | State transitions successfully persist to database | Passed |
| **TC-PRJ-05** | `testInvalidStatusTransitions` | Illegal jump `OPEN` -> `COMPLETED` or `COMPLETED` -> `OPEN` | Throws `InvalidStatusTransitionException` | Passed |
| **TC-PRJ-06** | `testProjectSearchAndFiltering` | Filter by keyword (`api`), category (`Design`), budget ($500-$1500) | Only matching projects returned by Java stream filters | Passed |
| **TC-PRJ-07** | `testAdminProjectModeration` | Admin deletes inappropriate project vs unauthorized freelancer | Admin deletion succeeds; Freelancer deletion throws `AuthorizationException` | Passed |
| **TC-BID-01** | `testProposalSubmission` | Freelancer submits bid ($1800, 14 days, cover letter) | Proposal created with status `PENDING` | Passed |
| **TC-BID-02** | `testClientCannotSubmitProposal` | Client attempts to bid on project | Throws `AuthorizationException`: "Only Freelancers can submit proposals" | Passed |
| **TC-BID-03** | `testDuplicateProposalPrevention` | Freelancer submits second proposal on same project | Throws `ValidationException`: "Already submitted a proposal" | Passed |
| **TC-BID-04** | `testAcceptProposalWorkflow` | Client accepts proposal #1 among multiple bids | Proposal #1 `ACCEPTED`, others `REJECTED`, project moves to `IN_PROGRESS`, freelancer hired | Passed |
| **TC-ESC-01** | `testMilestoneEscrowWorkflow` | Milestone created ($500), client funds escrow, client releases | Status moves: `PENDING` -> `FUNDED` -> `RELEASED` | Passed |
| **TC-ESC-02** | `testCannotReleaseUnfundedMilestone` | Client attempts to release milestone in `PENDING` status | Throws `ValidationException`: "Cannot release unfunded milestone" | Passed |
| **TC-REV-01** | `testCannotReviewIncompleteProject` | Client attempts review while project is `IN_PROGRESS` | Throws `ValidationException`: "Only reviewed after COMPLETED" | Passed |
| **TC-REV-02** | `testSubmitReviewAndAverageRating` | 5-star review submitted on completed project | Rating saved; Freelancer average rating dynamically recalculates to 5.0 | Passed |
| **TC-REV-03** | `testRatingBoundaryValidation` | Ratings of 0 and 6 submitted | Throws `ValidationException`: "Rating must be an integer between 1 and 5" | Passed |
| **TC-SKL-01** | `testSkillMatchingCalculations` | Match overlap between required skills [Java, SQLite, Docker, AWS] and profile | Correct overlap percentage calculated (50.0%, 100.0%, 0.0%) | Passed |
| **TC-STA-01** | `testPlatformStatistics` | Calculate aggregated platform metrics and SDG-8 impact score | Platform statistics map generated with correct user/project counts | Passed |
