import java.util.Scanner;

public class CampusEventUI {
    private AttendanceAndReportManager manager;
    private Scanner scanner;

    public CampusEventUI() {
        this.manager = new AttendanceAndReportManager();
        this.scanner = new Scanner(System.in);
        seedSampleData();
    }

    private void seedSampleData() {
        Event e1 = new Event("EVT-101", "AI & Robotics Workshop", "2026-12-05", "SIT Auditorium", 50);
        Event e2 = new Event("EVT-102", "SIT Math Club Olympiad", "2026-12-10", "Main Hall B", 40);
        Event e3 = new Event("EVT-103", "Open Source & Git Bootcamp", "2026-12-15", "CS Lab 3", 30);

        manager.addEvent(e1);
        manager.addEvent(e2);
        manager.addEvent(e3);

        Student s1 = new Student("SIT-ST-2029-00069", "Guta Teshome", "guta@sit.edu.et", "IT & AI Eng");
        Student s2 = new Student("SIT-ST-2029-00100", "Elohe Fekadu", "elohe@sit.edu.et", "IT & AI Eng");
        Student s3 = new Student("SIT-ST-2029-00113", "Keab Engidawork", "keab@sit.edu.et", "Software Eng");
        Student s4 = new Student("SIT-ST-2029-00219", "Mahilet Degarege", "mahilet@sit.edu.et", "IT & AI Eng");
        Student s5 = new Student("SIT-ST-2029-00115", "Mikias Kidane", "mikias@sit.edu.et", "Computer Science");

        manager.registerStudent(s1, "EVT-101");
        manager.registerStudent(s2, "EVT-101");
        manager.registerStudent(s3, "EVT-101");
        manager.registerStudent(s4, "EVT-102");
        manager.registerStudent(s5, "EVT-102");
        manager.registerStudent(s1, "EVT-103");

        manager.checkInAttendee("EVT-101", "SIT-ST-2029-00069");
        manager.checkInAttendee("EVT-101", "SIT-ST-2029-00100");
        manager.checkInAttendee("EVT-102", "SIT-ST-2029-00219");
    }

    public void start() {
        boolean running = true;
        while (running) {
            printMainMenu();
            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1":
                    displayEvents();
                    break;
                case "2":
                    handleStudentRegistration();
                    break;
                case "3":
                    handleAttendeeCheckIn();
                    break;
                case "4":
                    handleViewRoster();
                    break;
                case "5":
                    manager.generateSummaryReport();
                    break;
                case "0":
                    System.out.println("\nExiting CampusEvent System. Goodbye!");
                    running = false;
                    break;
                default:
                    System.out.println("\n[!] Invalid option. Please enter a number from 0 to 5.\n");
            }
        }
    }

    private void printMainMenu() {
        System.out.println("=========================================================");
        System.out.println("   CAMPUSEVENT MANAGEMENT SYSTEM - MAIN MENU (SIT)");
        System.out.println("=========================================================");
        System.out.println("  1. Browse Upcoming Campus Events");
        System.out.println("  2. Register Student for an Event");
        System.out.println("  3. Attendee Check-In (Event Day Tracking)");
        System.out.println("  4. View Event Participant Roster");
        System.out.println("  5. Generate Attendance & Engagement Summary Report");
        System.out.println("  0. Exit");
        System.out.println("---------------------------------------------------------");
        System.out.print("Select an option: ");
    }

    private void displayEvents() {
        System.out.println("\n=======================================================================================");
        System.out.println("                                UPCOMING CAMPUS EVENTS");
        System.out.println("=======================================================================================");
        for (Event e : manager.getAllEvents()) {
            System.out.println(e);
        }
        System.out.println("=======================================================================================\n");
    }

    private void handleStudentRegistration() {
        System.out.print("\nEnter Event ID (e.g., EVT-101): ");
        String eventId = scanner.nextLine().trim();
        System.out.print("Enter Student ID (e.g., SIT-ST-2029-00115): ");
        String studentId = scanner.nextLine().trim();
        System.out.print("Enter Full Name: ");
        String name = scanner.nextLine().trim();
        System.out.print("Enter Email: ");
        String email = scanner.nextLine().trim();
        System.out.print("Enter Department: ");
        String dept = scanner.nextLine().trim();

        Student student = new Student(studentId, name, email, dept);
        System.out.println("\n>> " + manager.registerStudent(student, eventId) + "\n");
    }

    private void handleAttendeeCheckIn() {
        System.out.print("\nEnter Event ID for Check-In (e.g., EVT-101): ");
        String eventId = scanner.nextLine().trim();
        System.out.print("Enter Student ID to Check In (e.g., SIT-ST-2029-00113): ");
        String studentId = scanner.nextLine().trim();

        System.out.println("\n>> " + manager.checkInAttendee(eventId, studentId) + "\n");
    }

    private void handleViewRoster() {
        System.out.print("\nEnter Event ID to View Roster (e.g., EVT-101): ");
        String eventId = scanner.nextLine().trim();
        manager.printEventRoster(eventId);
    }

    public static void main(String[] args) {
        new CampusEventUI().start();
    }
}