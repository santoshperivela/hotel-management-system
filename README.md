# Hotel Management System

A Java desktop application for managing hotel operations through role-based owner and staff dashboards. The project uses Java 17, JavaFX, and Maven, with an MVC-oriented separation between controllers, UI, models, and services.

## Features

- Owner and staff login with role-based dashboards
- Room and customer management
- Room booking and checkout workflows
- Revenue and completed-booking tracking
- Activity and system logging
- Local persistence for rooms, bookings, users, and operational records
- JavaFX desktop interface

## Tech stack

- Java 17+
- JavaFX 21
- Maven
- Object-oriented design and MVC-oriented organization
- Java serialization for local persistence

## Requirements

- JDK 17 or later
- Maven 3.8+
- A desktop environment supported by JavaFX

## Configure initial login accounts

The application does not ship with public default passwords. Configure the owner password in your environment before the first launch:

**Windows PowerShell**

```powershell
$env:HOTEL_OWNER_USERNAME = "owner"
$env:HOTEL_OWNER_PASSWORD = "use-a-strong-unique-password"
```

**macOS / Linux**

```bash
export HOTEL_OWNER_USERNAME="owner"
export HOTEL_OWNER_PASSWORD="use-a-strong-unique-password"
```

Optionally configure an initial staff account using `HOTEL_STAFF_USERNAME` and `HOTEL_STAFF_PASSWORD`. The owner account is required for initial access. Do not commit real passwords or `.env` files.

> Configure these variables before the first launch. The application persists user records locally after data is saved; changing environment variables later may not replace already-saved accounts.

## Run

From the project root:

```bash
mvn clean javafx:run
```

To compile without launching the desktop UI:

```bash
mvn clean package
```

## Project structure

```text
src/main/java/com/hotel/app/
├── controllers/  # Application workflows and event handling
├── fx/           # JavaFX-facing model adapters
├── models/       # Domain models
├── services/     # Booking, room, user, revenue, and data services
├── ui/           # JavaFX screens and reusable components
├── utils/        # Validation and UI utilities
├── Launcher.java
└── MainApp.java
```

## Local data and security note

Runtime data and logs are written locally by the application and are excluded from version control. The current application uses Java object serialization and its existing user model stores passwords as ordinary strings. This project is intended as an academic/demo application, not a production authentication system. Do not use real customer information or real account passwords. A production deployment should replace this authentication and storage design with salted password hashing, access controls, and a safer database-backed persistence layer.

## Known limitations

- Data is stored locally on the machine running the application; this is not a multi-user networked service.
- Java serialization is used for persistence and should be replaced before production use.
- A graphical desktop environment is needed to test the JavaFX screens end-to-end.

## Author

Santosh Perivela
