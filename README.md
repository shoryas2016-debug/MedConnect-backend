# MedConnect — Hospital Management System

MedConnect is a console-based Java hospital management system backed by MySQL. It manages patients, doctors, appointments, CSV import/export, and condition-based doctor recommendations.

## Features

- **Patient Management:** Register, view, search, update, delete, sort by name, and import/export via `patients.csv`.
- **Doctor Directory & Recommendations:** View all doctors, search by specialization, sort by consultation fee, and recommend available specialists based on a patient's recorded condition (ranked by lowest fee, with General Physician/lowest-fee fallback).
- **Appointment Scheduling:** Book appointments (with slot-conflict checking), cancel, reschedule, view appointment history per patient, and generate appointment summary reports.
- **MySQL Persistence:** Loads patients, doctors, and appointments directly from the `medconnect` database on startup, refreshes before operations, and persists creates, updates, deletions, cancellations, and reschedules back to MySQL. Falls back to in-memory collection mode if MySQL is unavailable.

## Project Structure

```text
medconnect_java/
├── lib/
│   └── mysql-connector-j-26.10.0.jar    # MySQL JDBC driver
├── out/                                 # Compiled .class files
├── src/
│   └── medconnect/
│       ├── Main.java                    # Console UI & menu orchestration
│       ├── db/
│       │   ├── DatabaseManager.java     # JDBC connection, schema setup & SQL CRUD
│       │   └── DatabaseSeeder.java      # Standalone main class to seed sample data
│       ├── manager/
│       │   ├── AppointmentManager.java  # Scheduling, conflict checks & reports
│       │   ├── DoctorManager.java       # Doctor lookup, sorting & recommendations
│       │   └── PatientManager.java      # Patient CRUD & CSV import/export
│       └── model/
│           ├── Appointment.java
│           ├── Doctor.java
│           └── Patient.java
└── README.md
```

## Prerequisites

- **JDK** (verified with JDK 26)
- **MySQL Server** running on `localhost:3306`
- **MySQL Connector/J** (`lib/mysql-connector-j-26.10.0.jar`, already included)

## Database Setup & Configuration

On startup, `DatabaseManager` automatically creates the `medconnect` database (via `createDatabaseIfNotExist=true`) and creates the `patients`, `doctors`, and `appointments` tables if they do not exist.

Default connection settings in `src/medconnect/db/DatabaseManager.java`:

- **URL:** `jdbc:mysql://localhost:3306/medconnect?createDatabaseIfNotExist=true`
- **User:** `root`
- **Password:** `dbms`

You can override these at runtime using environment variables:

- `MEDCONNECT_DB_URL`
- `MEDCONNECT_DB_USER`
- `MEDCONNECT_DB_PASSWORD`

### Database Schema

```sql
CREATE TABLE IF NOT EXISTS patients (
    patient_id INT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    age INT NOT NULL,
    gender VARCHAR(20),
    phone VARCHAR(10) UNIQUE,
    disease VARCHAR(100)
);

CREATE TABLE IF NOT EXISTS doctors (
    doctor_id INT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    specialization VARCHAR(100),
    consultation_fee DOUBLE,
    available BOOLEAN
);

CREATE TABLE IF NOT EXISTS appointments (
    appointment_id INT PRIMARY KEY,
    patient_id INT,
    doctor_id INT,
    appointment_date DATE,
    appointment_time TIME,
    status VARCHAR(20),
    FOREIGN KEY (patient_id) REFERENCES patients(patient_id),
    FOREIGN KEY (doctor_id) REFERENCES doctors(doctor_id)
);
```

## Build & Run

### PowerShell

```powershell
$sources = Get-ChildItem -Path src -Recurse -Filter *.java | ForEach-Object { $_.FullName }
javac -cp "lib\mysql-connector-j-26.10.0.jar" -d out $sources
java -cp "out;lib\mysql-connector-j-26.10.0.jar" medconnect.Main
```

### Command Prompt (CMD)

```bat
javac -cp "lib\mysql-connector-j-26.10.0.jar" -d out src\medconnect\model\*.java src\medconnect\manager\*.java src\medconnect\db\*.java src\medconnect\Main.java
java -cp "out;lib\mysql-connector-j-26.10.0.jar" medconnect.Main
```

### Seed Sample Data (Optional)

Populate `patients`, `doctors`, and `appointments` with sample records (skips IDs/phones already in the database):

```powershell
java -cp "out;lib\mysql-connector-j-26.10.0.jar" medconnect.db.DatabaseSeeder
```

## Menu Options

1. Register Patient
2. View All Patients
3. Search Patient
4. Update Patient
5. Delete Patient
6. View All Doctors
7. Search Doctor by Specialization
8. Book Appointment
9. View Appointments
10. Cancel Appointment
11. Reschedule Appointment
12. Patient Appointment History
13. Appointment Report
14. Sort Patients
15. Sort Doctors by Fee
16. Export Patients to CSV (`patients.csv`)
17. Import Patients from CSV (`patients.csv`)
18. View Database Patients
19. View Database Doctors
20. View Database Appointments
21. Recommend Doctor for Patient
22. Exit

## Input & Validation Notes

- **Patient age:** `1` to `120`
- **Patient gender:** `Male`, `Female`, or `Other`
- **Patient phone:** exactly 10 digits (`[0-9]{10}`)
- **Appointment date:** `YYYY-MM-DD` (must not be in the past when booking/rescheduling)
- **Appointment time:** `HH:MM` (24-hour format)

## Recommended Next Improvements

1. **Externalize Configuration:** Move database credentials from `DatabaseManager.java` into an ignored `config.properties` file (or require environment variables) instead of keeping defaults in source code.
2. **Add Doctor Management Menu Options:** Expose `DoctorManager` + `DatabaseManager` operations (add doctor, update fee, toggle availability) in `Main` so doctors can be managed from the CLI without raw SQL.
3. **Adopt a Build Tool (Maven or Gradle):** Replace the manual `lib/` JAR and `javac` command with `pom.xml` or `build.gradle` for dependency management and automated builds.
4. **Add Unit & Integration Tests:** Add JUnit 5 tests for `Patient`/`Doctor`/`Appointment` validations, `DoctorManager.recommendDoctors`, and `AppointmentManager` slot-conflict checks.
5. **Handle Foreign Keys & Connection Resilience:** Support cascading or blocking cleanly when deleting patients with existing appointments, and add a connection-health check/reconnect or connection pool (e.g., HikariCP).
