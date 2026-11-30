<div align="center">

# MediQueue

### Clinic Appointment & Queue Management System

*"Making Clinic Visits Easier, One Queue at a Time."*

![Java](https://img.shields.io/badge/Java-17%2B-orange?logo=openjdk&logoColor=white)
![Interface](https://img.shields.io/badge/Interface-Web-blue)
![Storage](https://img.shields.io/badge/Storage-SQLite%20support-blue)

**ReneVibe**

![MediQueue Login](screenshots/login-patient.png)

</div>

---

## Project Overview

MediQueue is a Java-based clinic appointment and queue management system that helps patients book appointments and monitor their queue status. It also allows clinic staff to manage appointments, patient records, doctor schedules, and patient queues in one system.

## Features

| # | Feature | Description |
|---|---------|-------------|
| 1 | **User Login and Registration** | Allows patients and clinic staff to access their respective accounts. |
| 2 | **Appointment Booking** | Patients can choose a doctor, date, and available time slot. |
| 3 | **Appointment Management** | Allows users to view, confirm, and cancel appointments. |
| 4 | **Queue Management** | Clinic staff can call the next patient and update consultation status. |
| 5 | **Patient Management** | Staff can add, edit, and delete patient records. |
| 6 | **Doctor Schedule Management** | Staff can manage doctor availability and schedules. |
| 7 | **Data Storage** | Includes SQLite database support through `Database.java`, with tables for accounts, patients, appointments, queues, and doctor schedules. |

## Screenshots

### Login
Account access for patients and clinic staff.

![Login](screenshots/login-patient.png)

### Dashboard
Main system overview and navigation.

![Dashboard](screenshots/admin-dashboard.png)

### Appointment Management
View, confirm, and cancel appointments.

![Appointment Management](screenshots/admin-appointments.png)

### Queue Management
Managing waiting patients and consultations.

![Queue Management](screenshots/admin-queue.png)

### Appointment Cancellation
Patients can review their bookings and cancel from My Appointments.

![Appointment Cancellation](screenshots/patient-my-appointments.png)

## Data Storage

MediQueue includes an SQLite storage implementation in `src/Database.java`. The database is created as `mediqueue.db` in the application working directory.

### Database Tables

| Table | Purpose |
|---|---|
| `accounts` | Stores patient and administrator account details. |
| `patients` | Stores patient records and contact information. |
| `appointments` | Stores appointment details, including doctor, date, time, and status. |
| `queue` | Stores patients waiting for consultation and their queue status. |
| `schedules` | Stores doctor schedules, available slots, and availability. |
| `meta` | Stores sequence values used by the application. |

The SQLite implementation also includes a one-time import routine for existing `mediqueue-users.txt` and `mediqueue-data.txt` records.

## OOP Principles Applied

| **OOP Concept** | **How it was demonstrated** |
| --- | --- |
| **Encapsulation** | Each record (`Doctor`, `Appt`, `Pat`, `Sched`, `Account`) keeps its own data in one class. `Account` and `Doctor` use `final` fields, so they can't be changed after creation. `MediQueueService` hides its helper methods as `private`, and `clean()` checks input before it is saved. |
| **Inheritance** | The Swing interface extends existing classes and adds its own features. `MediQueue` extends `JFrame`, `RoundButton` extends `JButton`, and `RoundedPanel` extends `JPanel`. `UserError` extends `RuntimeException`. |
| **Polymorphism** | Custom components override `paintComponent()`, so a button, a badge and a toast each draw themselves differently through the same method. `UserError` also has two constructors, one with only a message and one with a status code. |
| **Abstraction** | `MediQueueService` holds clinic operations such as `book()`, `cancel()` and `callNext()`. The project also includes `Database.java`, which encapsulates SQLite connection, table creation, data loading, saving, and legacy-file import operations. The SQLite methods still need to be connected to the active application storage flow. |

## Project Structure

```
MediQueue-Web/
│
├── src/
│   ├── MediQueue.java
│   ├── MediQueueData.java
│   ├── MediQueueService.java
│   ├── MediQueueWeb.java
│   └── Json.java
│
├── web/
│   ├── index.html
│   ├── app.css
│   ├── app.js
│   └── favicon.svg
│
├── dist/
│   ├── MediQueueWeb.jar
│   └── MediQueue.jar
│
├── docs/
│   ├── README.md
│   ├── test-accounts.txt
│   └── screenshots/
│
├── backup/
├── archive/
├── build.bat
├── build.sh
├── run.bat
└── run.sh
```
| Folder | Description |
|--------|-------------|
| `src` | Contains the Java source code, including the SQLite database implementation. |
| `web` | Contains the website design, layout, and scripts. |
| `dist` | Contains the ready-to-run application files. |
| `docs` | Contains project information, test accounts, and screenshots. |
| `backup` | Stores backup data. |
| `archive` | Contains the previous version of the project. |

## UML Class Diagram

```mermaid
%% Generated by https://gitdiagram.com/magtibaymarkaldred-eng/mediqueue-a-clinic-appointment-and-queue-management-system
flowchart TD

subgraph group_web_client["Browser interface"]
  node_page["Web page<br/>[index.html]"]
  node_styles["Page styling<br/>[app.css]"]
  node_browser_ui["Browser interactions<br/>[app.js]"]
end

subgraph group_web_backend["Web backend"]
  node_web_server["HTTP server and API<br/>[MediQueueWeb.java]"]
  node_json_writer["JSON encoding<br/>[Json.java]"]
end

subgraph group_clinic_domain["Clinic operations"]
  node_accounts["Sign-in and accounts"]
  node_appointments["Appointments"]
  node_queue["Queue operations"]
  node_patient_records["Patient records"]
  node_doctor_schedules["Doctor schedules"]
end

subgraph group_desktop["Desktop interface and storage"]
  node_clinic_data["Clinic data and persistence<br/>[MediQueueData.java]"]
  node_clinic_file[("Clinic data file<br/>[mediqueue-data.txt]")]
  node_account_file[("Account file")]
  node_desktop_app["Swing application<br/>[MediQueue.java]"]
end

node_patient(("Patient or staff"))

node_patient -->|"opens"| node_page
node_page -->|"loads from"| node_web_server
node_styles -->|"served by"| node_web_server
node_browser_ui -->|"requests API"| node_web_server
node_web_server -->|"returns JSON"| node_browser_ui
node_web_server -->|"routes actions"| node_accounts
node_web_server -->|"routes actions"| node_appointments
node_web_server -->|"routes actions"| node_queue
node_web_server -->|"routes actions"| node_patient_records
node_web_server -->|"routes actions"| node_doctor_schedules
node_web_server -->|"encodes replies"| node_json_writer
node_accounts -->|"updates records"| node_clinic_data
node_appointments -->|"saves changes"| node_clinic_data
node_queue -->|"saves changes"| node_clinic_data
node_patient_records -->|"saves changes"| node_clinic_data
node_doctor_schedules -->|"saves changes"| node_clinic_data
node_clinic_data -->|"reads and writes"| node_clinic_file
node_clinic_data -->|"reads and writes"| node_account_file
node_desktop_app -->|"shares data"| node_clinic_data

click node_page "https://github.com/magtibaymarkaldred-eng/mediqueue-a-clinic-appointment-and-queue-management-system/blob/main/web/index.html"
click node_styles "https://github.com/magtibaymarkaldred-eng/mediqueue-a-clinic-appointment-and-queue-management-system/blob/main/web/app.css"
click node_browser_ui "https://github.com/magtibaymarkaldred-eng/mediqueue-a-clinic-appointment-and-queue-management-system/blob/main/web/app.js"
click node_web_server "https://github.com/magtibaymarkaldred-eng/mediqueue-a-clinic-appointment-and-queue-management-system/blob/main/src/MediQueueWeb.java"
click node_json_writer "https://github.com/magtibaymarkaldred-eng/mediqueue-a-clinic-appointment-and-queue-management-system/blob/main/src/Json.java"
click node_accounts "https://github.com/magtibaymarkaldred-eng/mediqueue-a-clinic-appointment-and-queue-management-system/blob/main/src/MediQueueService.java"
click node_appointments "https://github.com/magtibaymarkaldred-eng/mediqueue-a-clinic-appointment-and-queue-management-system/blob/main/src/MediQueueService.java"
click node_queue "https://github.com/magtibaymarkaldred-eng/mediqueue-a-clinic-appointment-and-queue-management-system/blob/main/src/MediQueueService.java"
click node_patient_records "https://github.com/magtibaymarkaldred-eng/mediqueue-a-clinic-appointment-and-queue-management-system/blob/main/src/MediQueueService.java"
click node_doctor_schedules "https://github.com/magtibaymarkaldred-eng/mediqueue-a-clinic-appointment-and-queue-management-system/blob/main/src/MediQueueService.java"
click node_clinic_data "https://github.com/magtibaymarkaldred-eng/mediqueue-a-clinic-appointment-and-queue-management-system/blob/main/src/MediQueueData.java"
click node_clinic_file "https://github.com/magtibaymarkaldred-eng/mediqueue-a-clinic-appointment-and-queue-management-system/blob/main/file/mediqueue-data.txt"
click node_account_file "https://github.com/magtibaymarkaldred-eng/mediqueue-a-clinic-appointment-and-queue-management-system/blob/main/file/mediqueue-users.txt"
click node_desktop_app "https://github.com/magtibaymarkaldred-eng/mediqueue-a-clinic-appointment-and-queue-management-system/blob/main/src/MediQueue.java"

classDef toneNeutral fill:#f8fafc,stroke:#334155,stroke-width:1.5px,color:#0f172a
classDef toneBlue fill:#dbeafe,stroke:#2563eb,stroke-width:1.5px,color:#172554
classDef toneAmber fill:#fef3c7,stroke:#d97706,stroke-width:1.5px,color:#78350f
classDef toneMint fill:#dcfce7,stroke:#16a34a,stroke-width:1.5px,color:#14532d
classDef toneRose fill:#ffe4e6,stroke:#e11d48,stroke-width:1.5px,color:#881337
classDef toneIndigo fill:#e0e7ff,stroke:#4f46e5,stroke-width:1.5px,color:#312e81
classDef toneTeal fill:#ccfbf1,stroke:#0f766e,stroke-width:1.5px,color:#134e4a
class node_page,node_styles,node_browser_ui toneBlue
class node_web_server,node_json_writer toneAmber
class node_accounts,node_appointments,node_queue,node_patient_records,node_doctor_schedules toneMint
class node_clinic_data,node_clinic_file,node_account_file,node_desktop_app,node_sqlite,node_db toneRose
class node_patient toneIndigo
```

## How to Run

### Requirements
- JDK 17 or newer
- Web browser
- Visual Studio Code or any terminal

### Steps
1. Download and extract the MediQueue project folder.
2. Open the project folder in Visual Studio Code.
3. Open the terminal.
4. Run the following command:
   ```bash
   java -jar dist/MediQueueWeb.jar
   ```
5. Open your browser.
6. Enter this address: <http://localhost:8080>
7. Log in using a patient or admin account.

### Sample Login Accounts

| Role | Username | Password |
|------|----------|----------|
| Admin | `aldred` | `aldred06` |
| Patient | `tiffany` | `tiffany012` |
| Patient | `aj` | `aj32` |
| Patient | `stephen` | `glovo456` |

## Team

**ReneVibe**

| Team Member | Responsibility |
|-------------|----------------|
| Tiffany A. Dela Rama | Backend and Database Developer |
| Stephen Andre A. Glovo | System Designer and Tester |
| Jhon Aldrin M. Magboo | Frontend Developer |
| Mark Aldred G. Magtibay | Backend Developer |

## Acknowledgment

We would like to express our gratitude to our instructor for the guidance and knowledge shared throughout this project. We also thank our team members for their cooperation, effort, and contributions in developing MediQueue.

This project helped us improve our programming skills and understand how Object-Oriented Programming principles are applied in developing a functional application.

---

<div align="center">

**MediQueue – Clinic Appointment & Queue Management System**

</div>
