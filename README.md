# Hotel Management System

A desktop-based hotel management application built with **Java 17**, **JavaFX**, and **Maven**.

## Features

- Owner and staff login
- Room directory and room-status management
- Customer management
- Room booking and checkout
- Revenue and occupancy analytics
- Activity logging and local data persistence

## Tech Stack

- Java 17
- JavaFX
- Maven

## Prerequisites

- JDK 17
- Apache Maven 3.9+
- Windows, macOS, or Linux

## Run Locally

1. Clone this repository.
2. Open a terminal in the project root (the directory containing `pom.xml`).
3. Set the owner password as an environment variable. In PowerShell:

   ```powershell
   $env:HOTEL_OWNER_PASSWORD = Read-Host "Enter owner password"
   ```

4. Run the application:

   ```powershell
   mvn clean javafx:run
   ```

## Project Structure

```text
src/
  main/
    java/com/hotel/app/
      controllers/
      fx/
      models/
      services/
      ui/
      utils/
    resources/fxml/
pom.xml
.env.example
.gitignore
README.md
```

## Verification

The project compiled with JDK 17 and Maven 3.10.3. The JavaFX login window and owner dashboard were also launched locally.

## Security and Project Notes

- Do not commit real passwords, API keys, personal data, or runtime data files.
- Configure credentials through environment variables.
- This is an academic portfolio project and is not represented as a production-ready hotel system.
