# Hotel Management System

A desktop-based Hotel Management System built with Java 17 and JavaFX.

## Features

- Role-based owner and staff authentication
- Room directory and room status management
- Customer management
- Room booking and checkout workflows
- Revenue and occupancy analytics
- Activity logging and local data persistence

## Tech Stack

- Java 17
- JavaFX
- Maven

## Run Locally

1. Install JDK 17 and Apache Maven.
2. Download and extract the source bundle attached in this repository: `hotel-management-system-source.zip`.
3. Open the extracted project directory containing `pom.xml`.
4. Configure the owner password in PowerShell:

   ```powershell
   $env:HOTEL_OWNER_PASSWORD = Read-Host "Enter owner password"
   ```

5. Start the application:

   ```powershell
   mvn clean javafx:run
   ```

## Verification

The project compiled successfully with JDK 17 and Maven 3.10.3, and the JavaFX login window and owner dashboard were launched during local verification.

## Notes

- Runtime data and generated build output are excluded from the source bundle.
- Set credentials through environment variables. Do not commit real passwords or local data files.
- This is an academic portfolio project, not a production hotel booking system.
