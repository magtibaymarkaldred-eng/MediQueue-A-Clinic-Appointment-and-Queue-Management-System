<div align="center">

# MediQueue

### Clinic Appointment & Queue Management System

*"Making Clinic Visits Easier, One Queue at a Time."*

![Java](https://img.shields.io/badge/Java-17%2B-orange?logo=openjdk&logoColor=white)
![Interface](https://img.shields.io/badge/Interface-Web-blue)
![Storage](https://img.shields.io/badge/Storage-Text%20Files-lightgrey)

**ReneVibe**

![MediQueue Login](docs/screenshots/login-patient.png)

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
| 7 | **Data Storage** | Saves patient, appointment, queue, and account information using text files. |

## Screenshots

### Login
Account access for patients and clinic staff.

![Login](docs/screenshots/login-patient.png)

### Dashboard
Main system overview and navigation.

![Dashboard](docs/screenshots/admin-dashboard.png)

### Appointment Management
View, confirm, and cancel appointments.

![Appointment Management](docs/screenshots/admin-appointments.png)

### Queue Management
Managing waiting patients and consultations.

![Queue Management](docs/screenshots/admin-queue.png)

### Appointment Cancellation
Patients can review their bookings and cancel from My Appointments.

![Appointment Cancellation](docs/screenshots/patient-my-appointments.png)

## OOP Principles Applied

### 1. Encapsulation
- Keeps related data and methods organized inside classes.
- Uses classes such as `Appt`, `Pat`, `Account`, and `Sched` to manage information.
- Controls access to data through appropriate access modifiers.

### 2. Inheritance
- Allows a class to inherit properties and methods from another class.
- The project uses inheritance in its Java Swing desktop interface.
- Example: `RoundButton extends JButton`, while `RoundedPanel extends JPanel`.

### 3. Polymorphism
- Allows different classes to use methods in different ways.
- The desktop interface uses method overriding for customized components and behaviors.

### 4. Abstraction
- Separates important operations from their implementation details.
- `MediQueueService` handles clinic operations separately from the web interface.
- Users can perform actions without needing to understand the internal processing.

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
│   ├── PROJECT-OVERVIEW.md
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
| `src` | Contains the Java source code. |
| `web` | Contains the website design, layout, and scripts. |
| `dist` | Contains the ready-to-run application files. |
| `docs` | Contains project information, test accounts, and screenshots. |
| `backup` | Stores backup data. |
| `archive` | Contains the previous version of the project. |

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
