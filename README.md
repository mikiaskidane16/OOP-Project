# Campus Event Management System (OOP Project)

A Java application with a graphical (Swing) and a console interface, for managing campus events, registrations, attendance and reports.

## Features
- Graphical window with an events table and title search
- Create, list (sorted by date) and search events by title
- Register students, with duplicate prevention
- Waitlist for full events, with automatic promotion after a cancellation
- Check in registered students
- Attendance summary report, exported to `report.txt`
- Events and registrations saved to `events.tsv`

## Classes
| Class | Purpose |
|---|---|
| `User`, `Student`, `Organizer` | People in the system |
| `Event`, `EventManager` | Event details, search and sorting |
| `Registration`, `RegistrationManager` | Sign-ups, cancellations and waitlist |
| `AttendanceManager` | Check-ins |
| `ReportManager` | Summary reports |
| `FileStorage` | Saving and loading |
| `Main` | Demo and console menu |
| `CampusGUI` | Graphical window |

## Team Members & Responsibilities
- **Keab:** User hierarchy (`User`, `Student`, `Organizer`) & documentation
- **Mikiyas:** Event model (`Event`), data storage (`FileStorage`) & repository management
- **Ellohe:** Attendance tracking (`AttendanceManager`) & application flow (`Main`)
- **Guta:** Event & reporting managers (`EventManager`, `ReportManager`)
- **Mahilet:** Registration system (`Registration`, `RegistrationManager`)

## How to Compile & Run
```bash
javac -d out src/campusevent/*.java
java -cp out campusevent.CampusGUI   # window
java -cp out campusevent.Main        # console menu
```

The window saves after each action. In the console menu, choose `0` to save and exit.

## Current Limitations
- The waitlist is not saved between runs.
