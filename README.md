# CampusEventPro 

Pages: login, registration, dashboard, browse, details, my registrations, manage events, attendees, students, reports, notifications, profile.
OOP: User is abstract; Student, Organizer and Admin extend it and override getRole.
IntelliJ: open this folder, mark src as Sources Root, run main.App.

Run from this folder:

    javac -d out src/model/*.java src/service/*.java src/view/*.java src/main/*.java
    java -cp out main.App

Demo logins: admin/admin123, org/org123, student/stu123
Passwords are stored as plain text (classroom demo only).

## Suggested split for five people
1. model: User, Student, Organizer, Admin, Event
2. service: DataStore (rules and file saving), main: App
3. view: LoginFrame, Ui
4. MainFrame: dashboard, browse, details, registration, notifications, profile
5. MainFrame: manage events, attendees, students, registrations, reports

## Payments and waitlist (instructor comment)
- Events are free or paid; paying is a simulated step (no real money) recorded under Transactions.
- A full event has a waitlist. On paid events, ticket + priority fee takes the seat of the latest non-priority student, who is refunded and moved to the front of the waitlist.
- A cancelled seat goes to the first waiting student; paid events require payment to confirm.
- Cancelling refunds the ticket, not the priority fee.
