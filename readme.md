



\# 🧠 Backend Services – Detailed Explanation



The backend of this project follows a \*\*layered architecture\*\* commonly used in industry:



\* \*\*Controller Layer\*\* → Handles HTTP requests \& responses

\* \*\*Service Layer\*\* → Contains business logic

\* \*\*Repository Layer\*\* → Communicates with MongoDB

\* \*\*Security Layer\*\* → Authentication \& authorization

\* \*\*Common Layer\*\* → DTOs, exceptions, responses, enums



Each service has a \*\*clear responsibility\*\*, which improves maintainability, testability, and scalability.



---



\## 🔐 1. Authentication Service (`AuthService`)



\### Purpose



The `AuthService` is responsible for \*\*user authentication\*\*.

It validates login credentials and generates a \*\*JWT token\*\* used to secure all future requests.



\### Why this service is needed



In real banking systems:



\* Every request must be authenticated

\* Sessions should be stateless

\* Credentials should never be exposed after login



JWT-based authentication solves all these problems.



\### Responsibilities



\* Verify username exists

\* Validate password using BCrypt

\* Check whether the user account is active

\* Generate JWT token with role information

\* Return a login response containing token and user details



\### Key Logic



```java

User user = userRepository.findByUsername(...)

if (!user.isActive()) → reject

if (!passwordEncoder.matches(...)) → reject

jwtTokenProvider.generateToken(...)

```



\### Output



```json

{

&nbsp; "token": "jwt-token",

&nbsp; "username": "admin",

&nbsp; "role": "ADMIN"

}

```



\### Why this is industry standard



\* Stateless authentication

\* Secure password handling

\* Role embedded inside token

\* Scales well for microservices



---



\## 👤 2. User Service (`UserService`)



\### Purpose



The `UserService` manages \*\*bank employees\*\* (users and admins).



In this system:



\* Users are employees, not customers

\* Only admins can manage users

\* Users have a single role (USER or ADMIN)



---



\### 🧩 a) Create User



Admins can create users and assign roles.



Why this is important:



\* Prevents unauthorized access

\* Mimics real enterprise onboarding



Responsibilities:



\* Validate unique username \& email

\* Hash password

\* Assign role

\* Save user to database



---



\### 🧩 b) Get All Users



Admins can view all users.



Used for:



\* Admin dashboards

\* User management screens



Why we return DTOs:



\* Never expose password hashes

\* Control API response structure



---



\### 🧩 c) Get User by Username



Used internally and for profile fetching.



Behavior:



\* Fetch user by username

\* Throw `ResourceNotFoundException` if missing

\* Convert entity → response DTO



---



\### 🧩 d) Activate / Deactivate User



Admins can deactivate accounts instead of deleting them.



Why this matters:



\* Auditing

\* Compliance

\* Prevents data loss



Deactivated users:



\* Cannot log in

\* Still exist in database



---



\## 💼 3. Deal Service (`DealService`)



\### Purpose



The `DealService` is the \*\*core business service\*\* of the application.



It models how \*\*investment banks track deals\*\* from prospect to closure.



---



\## 🧩 a) Create Deal



When a bank employee starts discussions with a client, a deal is created.



Responsibilities:



\* Capture deal details

\* Assign creator

\* Set initial stage to `PROSPECT`

\* Persist deal in MongoDB



Why PROSPECT?



\* Represents early stage discussions

\* Matches real banking workflow



---



\## 🧩 b) Get All Deals



Used for:



\* Dashboard

\* Kanban board

\* Pipeline overview



Returns:



\* Non-sensitive data for USERS

\* Full data for ADMINS (handled on frontend)



---



\## 🧩 c) Get Deal by ID



Used for:



\* Deal details page

\* Notes view

\* Admin actions



Throws exception if deal doesn’t exist, ensuring clean error handling.



---



\## 🧩 d) Update Deal Stage



Deals progress through stages like:



\* PROSPECT → UNDER\_EVALUATION → CLOSED



This allows:



\* Tracking deal maturity

\* Pipeline visualization

\* Business forecasting



Only stage changes are allowed here — no sensitive fields.



---



\## 🧩 e) Add Notes to Deal



Used for collaboration.



Why notes are important:



\* Track discussions

\* Record meetings

\* Maintain audit trail



Each note stores:



\* User who added it

\* Timestamp

\* Note content



---



\## 🧩 f) Update Deal Value (ADMIN ONLY)



Deal value is sensitive financial data.



Why ADMIN only?



\* Prevent misuse

\* Reflect real approval hierarchy



This is protected by:



```java

@PreAuthorize("hasRole('ADMIN')")

```



---



\## 🧩 g) Delete Deal (ADMIN ONLY)



Admins can delete deals if:



\* Deal is invalid

\* Client withdrew

\* Entered by mistake



Deletion is restricted to admins for safety.



---



\## ⚠️ 4. Global Exception Handling (`GlobalExceptionHandler`)



\### Purpose



Ensures \*\*consistent error responses\*\* across the application.



Why this matters:



\* Frontend can rely on predictable responses

\* Improves UX

\* Easier debugging



---



\### Exceptions handled



| Exception                      | HTTP Status | Meaning        |

| ------------------------------ | ----------- | -------------- |

| ResourceNotFoundException      | 404         | Data not found |

| ResourceAlreadyExistsException | 409         | Duplicate data |

| UnauthorizedActionException    | 403         | Access denied  |

| Validation errors              | 400         | Invalid input  |

| Generic Exception              | 500         | System error   |



---



\### Example Error Response



```json

{

&nbsp; "success": false,

&nbsp; "message": "Validation failed",

&nbsp; "errors": \["username is required"]

}

```



---



\## 🔐 5. Security Configuration



\### Purpose



Protect APIs using:



\* JWT authentication

\* Role-based authorization

\* Stateless sessions



---



\### Key Concepts Used



\* `SecurityFilterChain`

\* JWT filter before username/password filter

\* Role-based endpoint access

\* CORS configuration for frontend access



---



\### Why this design is correct



\* No server-side sessions

\* Scales horizontally

\* Secure for frontend-backend separation



---



\## 📦 6. Repository Layer (MongoDB)



\### Purpose



Handles persistence using \*\*Spring Data MongoDB\*\*.



Why MongoDB?



\* Flexible schema

\* Fits evolving deal structures

\* Easy Docker integration



Repositories:



\* `UserRepository`

\* `DealRepository`



They abstract all DB logic from services.



---



\## 🧪 7. Testing Strategy



\### Why tests matter



\* Prevent regressions

\* Increase confidence

\* Required for production-quality code



\### What is tested



\* Service logic

\* Controller endpoints

\* Exception handling

\* Security restrictions



Coverage goal:



> \*\*85%+ (achieved)\*\*





