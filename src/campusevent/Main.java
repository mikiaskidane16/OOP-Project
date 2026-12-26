package campusevent;

public class Main {
    public static void main(String[] args) {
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