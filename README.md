# City Hospital — Hospital Management System (OPD)

A clean, beginner-friendly full-stack **OPD (Outpatient Department) Management System** built with **Java, Spring Boot, Spring Data JPA, SQLite, and Angular**.

---

## 1. Tech Stack

- **Backend:** Java 21+ (compiled on JDK 22), Spring Boot 3.4.3, Spring Web, Spring Data JPA, Jakarta Bean Validation
- **Database:** SQLite (`opd_database.db`) with `sqlite-jdbc` and `hibernate-community-dialects`
- **Frontend:** Angular 22 (Standard HTML, CSS, TypeScript — standalone components, `HttpClient`, template-driven forms)

---

## 2. Project Structure

```text
Equilym/
├── backend/
│   ├── pom.xml
│   └── src/main/
│       ├── java/com/opd/management/
│       │   ├── OpdManagementApplication.java
│       │   ├── config/
│       │   │   ├── CorsConfig.java              # Allows Angular dev server (localhost:4200)
│       │   │   ├── DataSeeder.java              # Seeds sample patients, appointments & consultation
│       │   │   └── GlobalExceptionHandler.java  # Clean JSON error responses
│       │   ├── controller/                      # REST endpoints (/api/patients, /api/appointments, etc.)
│       │   ├── dto/                             # Request & Doctor DTOs
│       │   ├── entity/                          # JPA entities: Patient, Appointment, Consultation
│       │   ├── repository/                      # Spring Data JPA repositories
│       │   └── service/                         # Business logic layer
│       └── resources/
│           └── application.properties           # SQLite datasource & Hibernate config
└── frontend/
    └── src/app/
        ├── models/opd.models.ts                 # TypeScript interfaces
        ├── services/opd-api.service.ts          # REST API client
        ├── pages/
        │   ├── patient-registration/            # Page 1: Register & search patients
        │   ├── appointment-booking/             # Page 2: Book & view today's appointments
        │   └── doctor-consultation/             # Page 3: Record vitals/notes & view history
        ├── app.ts / app.html / app.css          # Header + responsive sidebar navigation
        └── app.routes.ts                        # Routes for the 3 pages
```

---

## 3. Database Schema (SQLite)

The backend automatically creates and maintains three tables in `backend/opd_database.db`:

1. **`patients`**
   - `id` (Primary Key, Auto Increment)
   - `name`, `gender`, `age`, `phone`, `created_at`
2. **`appointments`**
   - `id` (Primary Key, Auto Increment)
   - `patient_id` (Foreign Key → `patients.id`)
   - `doctor_name`, `doctor_specialty`, `appointment_date`, `appointment_time`, `status` (`Booked` / `Completed`)
3. **`consultations`**
   - `id` (Primary Key, Auto Increment)
   - `appointment_id` (Foreign Key → `appointments.id`, Unique)
   - `patient_id` (Foreign Key → `patients.id`)
   - `blood_pressure`, `body_temperature`, `notes`, `consulted_at`

On first launch (when `patients` is empty), `DataSeeder` inserts 4 sample patients, 4 appointments for today (1 Completed, 3 Booked), and 1 completed consultation record. All subsequent changes persist permanently in `opd_database.db`.

---

## 4. How Code Flows (Interview Walkthrough)

1. **Angular Component** (e.g., `PatientRegistrationComponent`) collects validated user input and calls `OpdApiService`.
2. **`OpdApiService`** sends an HTTP request (`GET` / `POST`) to `http://localhost:8080/api/...`.
3. **Spring Boot `@RestController`** receives the JSON payload, validates fields with `@Valid`, and delegates to the **`@Service`** layer.
4. **`@Service`** applies business rules (for example, `ConsultationService` saves vitals/notes and updates the linked `Appointment` status from `Booked` to `Completed` inside a `@Transactional` method).
5. **Spring Data JPA `Repository`** translates method calls into SQL queries executed against **SQLite** via `SQLiteDialect` and `sqlite-jdbc`.

---

## 5. REST API Endpoints

| Method | Endpoint | Description |
| --- | --- | --- |
| `GET` | `/api/patients?search=` | List all patients or search by name/phone |
| `POST` | `/api/patients` | Register a new patient |
| `GET` | `/api/doctors` | Get the list of OPD doctors |
| `GET` | `/api/appointments?date=today` | List today's appointments (or omit `date` for all, or filter by `status`) |
| `POST` | `/api/appointments` | Book a new appointment (`status` starts as `Booked`) |
| `POST` | `/api/consultations` | Save vitals/notes and mark appointment `Completed` |
| `GET` | `/api/consultations` or `/api/consultations?patientId={id}` | Get all consultations or completed consultation history for a specific patient |

---

## 6. How to Run Locally

### Prerequisites
- Java JDK 21+ (with `JAVA_HOME` configured)
- Apache Maven 3.9+
- Node.js 20+ & NPM
- Angular CLI

### Start the Backend (Port 8080)
```powershell
cd backend
mvn spring-boot:run
```

### Start the Frontend (Port 4200)
```powershell
cd frontend
npm start
```

Open **`http://localhost:4200`** in your browser.
