# Smart City Emergency Response System (SCERS)

## Project Overview

SCERS is a Java-based emergency response management system designed to support the coordination of emergency incidents, ambulance dispatch, hospital capacity management, and patient transfers.

The system demonstrates object-oriented programming, layered software architecture, exception handling, collection management, and CSV-based data persistence.

## Main Features

- Emergency incident registration and management.
- Incident status validation and lifecycle management.
- Ambulance availability and dispatch management.
- Ambulance team assignment and coordination.
- Hospital capacity and medical specialty management.
- Patient transfer recording and validation.
- Duplicate resource prevention.
- CSV-based data persistence.
- Java Swing graphical user interface.
- Dashboard displaying key system statistics.

## Architecture

The application follows a layered architecture:

### Model Layer
Contains the main domain entities and enumerations, including:
- Person
- Reporter
- EmergencyOperator
- EmergencyIncident
- Ambulance
- AmbulanceTeam
- Hospital
- Location
- PatientTransfer

### Service Layer
Contains the business logic:
- EmergencyManagementService
- AmbulanceDispatchService
- HospitalAttendanceService
- PatientTransferService
- SCERSPersistenceService

### Repository Layer
Responsible for CSV-based data storage, loading, and searching.

### Exception Layer
Contains custom checked exceptions for handling business and persistence errors.

### UI Layer
Contains the Java Swing graphical interface, including:
- Dashboard
- Incident Management
- Ambulance Management
- Hospital Management
- Patient Transfers

## Technologies

- Java 23
- Maven
- Java Swing
- CSV File Persistence
- Git and GitHub

## Project Structure

```text
SCERS/
├── data/
├── src/
│   └── main/
│       └── java/
│           └── com/
│               └── smartrescue/
│                   ├── model/
│                   ├── service/
│                   ├── repository/
│                   ├── exception/
│                   ├── ui/
│                   ├── Main.java
│                   ├── WorkflowDemo.java
│                   ├── PersistenceCheckDemo.java
│                   ├── DuplicateResourceCheckDemo.java
│                   └── ResolveIncidentCheckDemo.java
├── pom.xml
└── README.md
```

## Business Rules

1. Every emergency incident must have a unique identifier.
2. An incident must be verified before an ambulance can be assigned.
3. Only available ambulances can be assigned.
4. Incident status transitions must follow the defined lifecycle.
5. Patient transfers must respect incident patient counts and hospital capacity.
6. An incident cannot be resolved before all required patient transfers are completed.
7. An ambulance becomes available again when its incident is closed.
8. Duplicate ambulance and hospital resources are rejected.

## Running the Application

Make sure Java 23 and Maven are installed.

Compile the project:

```bash
mvn clean compile
```

Run the application:

```bash
java -cp target/classes com.smartrescue.Main
```

## Running Tests and Demonstrations

Run Maven tests:

```bash
mvn clean test
```

Run the workflow demonstration:

```bash
java -cp target/classes com.smartrescue.WorkflowDemo
```

Run the persistence demonstration:

```bash
java -cp target/classes com.smartrescue.PersistenceCheckDemo
```

Run duplicate resource tests:

```bash
java -cp target/classes com.smartrescue.DuplicateResourceCheckDemo
```

Run incident resolution tests:

```bash
java -cp target/classes com.smartrescue.ResolveIncidentCheckDemo
```

## Data Persistence

The system uses CSV files to store and retrieve incidents, ambulances, hospitals, and patient transfers.

The repository layer handles reading, writing, and searching records.

## Project Scope

This project focuses on emergency incident management and response coordination. It does not implement real-world emergency dispatch integration or external hospital systems.

## Author

Youssef Mohamed Mahmoud

University of Hertfordshire – Computer Science