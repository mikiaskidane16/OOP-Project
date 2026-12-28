package campusevent;

import java.io.IOException;
import java.time.LocalDate;
import java.util.Scanner;

public class Main {
    private static final Scanner in = new Scanner(System.in);
    private static final EventManager events = new EventManager();
    private static final RegistrationManager registrations = new RegistrationManager();
    private static final AttendanceManager attendance = new AttendanceManager();
    private static final ReportManager reports = new ReportManager();
    private static final FileStorage storage = new FileStorage("events.tsv");

    public static void main(String[] args) throws IOException {
        runDemo();
        storage.load(events);
        if (events.getAllEvents().isEmpty())
            events.createEvent(new Event("EVT-01", "AI & Tech Seminar", "2027-01-15", "Main Auditorium", 50));

        while (true) {
            System.out.println("\n1 List  2 Create  3 Register  4 Cancel  5 Check in  6 Search  7 Report  0 Save & exit");
            String choice = ask("Choice");
            if (choice.equals("0")) break;
            try {
                switch (choice) {
                    case "1" -> events.sortedByDate().forEach(System.out::println);
                    case "2" -> create();
                    case "3" -> register();
                    case "4" -> System.out.println(
                            registrations.cancel(ask("Student ID"), pickEvent()) ? "Cancelled." : "Not found.");
                    case "5" -> System.out.println(
                            attendance.checkIn(pickEvent(), ask("Student ID")) ? "Checked in."
                                    : "Not registered, or already checked in.");
                    case "6" -> events.search(ask("Keyword")).forEach(System.out::println);
                    case "7" -> {
                        System.out.print(reports.summary(events.getAllEvents()));
                        reports.export(events.getAllEvents(), "report.txt");
                    }
                    default -> System.out.println("Unknown choice.");
                }
            } catch (RuntimeException e) {
                System.out.println("Error: " + e.getMessage());
            }
            storage.save(events.getAllEvents());
        }
        storage.save(events.getAllEvents());
    }

    private static String ask(String label) {
        System.out.print(label + ": ");
        return in.hasNextLine() ? in.nextLine().trim() : "0";
    }

    private static Event pickEvent() {
        Event e = events.findEventById(ask("Event ID"));
        if (e == null) throw new IllegalArgumentException("No event with that ID.");
        return e;
    }

    private static void create() {
        String id = ask("Event ID");
        String title = ask("Title");
        String date = LocalDate.parse(ask("Date (YYYY-MM-DD)")).toString();
        String place = ask("Location");
        int capacity = Integer.parseInt(ask("Capacity"));
        if (id.isBlank() || title.isBlank() || capacity < 1)
            throw new IllegalArgumentException("ID, title and a positive capacity are required.");
        events.createEvent(new Event(id, title, date, place, capacity));
        System.out.println("Event created.");
    }

    private static void register() {
        Event e = pickEvent();
        Student s = new Student(ask("Student ID"), ask("Name"), ask("Email"));
        System.out.println(registrations.registerOrWaitlist(s, e) ? "Registered." : "Event full: added to waitlist.");
    }

    private static void runDemo() {
        Organizer organizer = new Organizer("ORG-01", "Selam Tadesse", "selam@campus.edu");
        Student s1 = new Student("STU-101", "Abebe Kebede", "abebe@campus.edu");
        Student s2 = new Student("STU-102", "Hana Bekele", "hana@campus.edu");

        Event techTalk = new Event("EVT-01", "AI & Tech Seminar", "2026-12-05", "Main Auditorium", 50);

        AttendanceManager attendanceManager = new AttendanceManager();
        attendanceManager.markAttendance(techTalk, s1);
        attendanceManager.markAttendance(techTalk, s2);
        attendanceManager.markAttendance(techTalk, s1);

        System.out.println(organizer.getName() + " (" + organizer.getId() + ") hosting event:");
        System.out.println(techTalk);
        attendanceManager.printAttendanceReport(techTalk);
    }
}
