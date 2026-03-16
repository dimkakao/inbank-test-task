# Loan Decision Engine

![Java](https://img.shields.io/badge/Java-21-orange.svg)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.0.3-brightgreen.svg)
![Docker](https://img.shields.io/badge/Docker-Supported-blue.svg)

A loan decision engine built with **Spring Boot 4.0.3** for the backend and **HTML/CSS/JavaScript** for the frontend.  
The application evaluates loan applications using a credit scoring algorithm and returns either an approved loan offer or a rejection.

---


## Tech Stack

### Backend
- **Framework**: Spring Boot 4.0.3
- **Java Version**: 21
- **Build Tool**: Maven

### Key Dependencies
- `spring-boot-starter-webmvc` — REST API development
- `spring-boot-starter-validation` — request validation
- `lombok` — reduces boilerplate code

### Frontend
- **HTML**
- **CSS**
- **JavaScript**

The frontend is served as **static resources** by the Spring Boot application.

---

## Demo

### User Interface

Below are examples of the application's web interface in various scenarios:

**1. Home Page (Application Form)** 

![Application Form](src/main/resources/static/docs/ui-main.png)

*Description: The base interface where the user enters their personal code, requested loan amount, and loan period.*

---
**2. Successful Approval (Approved)**

![Approved Loan](src/main/resources/static/docs/ui-approved.png)  

![Approved Loan](src/main/resources/static/docs/ui-approved-2.png)  

![Approved Loan](src/main/resources/static/docs/ui-approved-3.png) 

*Description: A positive calculation results for a client with a sufficient credit modifier.*

**3. Rejection**

![Rejection](src/main/resources/static/docs/ui-rejected.png)

*Description: The result for a client with existing debt*

---

**4. Validation Errors** 

![Validation Errors](src/main/resources/static/docs/ui-validation.png)

*Description: The form displays validation errors when the input does not meet the required criteria.*

---

## Project Structure
```
inbank-test-task/
├── src/
│   ├── main/
│   │   ├── java/org/example/testtask/
│   │   │   ├── controller/
│   │   │   │   └── LoanController.java
│   │   │   ├── dto/
│   │   │   │   └── LoanRequest.java
│   │   │   ├── enumerations/
│   │   │   │   ├── CreditSegment.java
│   │   │   │   └── DecisionStatus.java
│   │   │   ├── exception/
│   │   │   │   └── GlobalExceptionHandler.java
│   │   │   ├── model/
│   │   │   │   ├── decision/
│   │   │   │   │   ├── Decision.java
│   │   │   │   │   ├── NegativeDecision.java
│   │   │   │   │   └── PositiveDecision.java
│   │   │   │   └── CreditProfile.java
│   │   │   ├── repository/
│   │   │   │   └── CreditProfileRepository.java
│   │   │   ├── service/
│   │   │   │   └── DecisionService.java
│   │   │   ├── util/
│   │   │   │   └── BigDecimalUtil.java
│   │   │   └── TestTaskApplication.java
│   │   └── resources/
│   │       ├── static/
│   │       │   ├── css/
│   │       │   ├── js/
│   │       │   └── index.html
│   │       ├── templates/
│   │       └── application.properties
│   └── test/
│       └── java/org/example/testtask/
│           ├── service/
│           │   └── DecisionServiceTest.java
│           └── TestTaskApplicationTests.java
└── pom.xml
```

---

## Frontend Access

The frontend is served directly by Spring Boot as static resources. Once the application is running, it can be accessed at:

```
http://localhost:8080/index.html
```

No separate frontend build step is required.

---

## Prerequisites

Before you begin, ensure you have met the following requirements:
* **Java 21** installed (for running locally)
* **Maven 3.8+** installed (for building the project)
* **Docker** installed (if you prefer running via containers)

## How to Run

### Option A — Pull and run from Docker Hub

1. Pull the Docker image:
   ```bash
   docker pull dimkakao/inbank-test-task
   ```

2. Run the container:
   ```bash
   docker run -p 8080:8080 dimkakao/inbank-test-task
   ```

3. Open `http://localhost:8080/index.html` in your browser.

---

### Option B — Clone and run locally

1. Clone the repository:
   ```bash
   git clone https://github.com/dimkakao/inbank-test-task.git
   cd inbank-test-task
   ```

2. Build and run the application:
   ```bash
   cd inbank-test-task
   mvn spring-boot:run
   ```
   
3. Open `http://localhost:8080/index.html` in your browser.
---

## Running Tests

To run the unit and integration tests, use the following Maven command:

```bash
mvn test
```

---

## API Endpoint

### `POST /api/loans`

**Request Body:**
```json
{
  "personalCode": "49002010976",
  "loanAmount": 3200,
  "loanPeriod": 32
}
```

**Response (approved):**
```json
{
  "status": "APPROVED",
  "loanAmount": 3200,
  "loanPeriod": 32
}
```

**Response (rejected):**
```json
{
  "status": "REJECTED",
  "reason": "No suitable loan amount found within allowed constraints."
}
```

**Example with `curl`:**

```bash
curl -X POST http://localhost:8080/api/loans \
  -H "Content-Type: application/json" \
  -d '{
    "personalCode": "49002010987",
    "loanAmount": 4000,
    "loanPeriod": 24
  }'
```
---

## Decision Algorithm

The engine uses a credit scoring formula to evaluate loan applications:

```
credit_score = (credit_modifier / loan_amount) * loan_period
```

- **Approved**: `credit_score >= 1`
- **Rejected**: `credit_score < 1` (tries to find the maximum approvable amount or adjusts the loan period)

### Constraints

| Parameter    | Min     | Max      |
|--------------|---------|----------|
| Loan amount  | 2000 €  | 10000 €  |
| Loan period  | 12 months | 60 months |

### Mocked Personal Codes

| Personal Code  | Segment             | Credit Modifier |
|----------------|---------------------|-----------------|
| 49002010965    | Debt                | —               |
| 49002010976    | Segment 1           | 100             |
| 49002010987    | Segment 2           | 300             |
| 49002010998    | Segment 3           | 1000            |

---

## Notes

- Input validation is handled via Bean Validation.
- The project is self-contained and does not require a database.
- For production, consider adding Swagger documentation, CI pipelines, and additional tests.
```