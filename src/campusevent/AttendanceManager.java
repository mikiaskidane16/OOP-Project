package campusevent;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AttendanceManager {
    private final Map<String, List<Student>> attendanceRecords;

    public AttendanceManager() {
        this.attendanceRecords = new HashMap<>();
    }

    public boolean markAttendance(Event event, Student student) {
        if (event == null || student == null) {
            throw new IllegalArgumentException("Event and Student cannot be null.");
        }
        if (!event.hasAvailableSeats()) {
            return false;
        }

        String eventId = event.getEventId();
        attendanceRecords.putIfAbsent(eventId, new ArrayList<>());
        List<Student> attendees = attendanceRecords.get(eventId);

        for (Student s : attendees) {
            if (s.getId().equals(student.getId())) {
                return false;
            }
        }

        attendees.add(student);
        event.incrementRegistration();
        return true;
    }

    public boolean removeAttendance(Event event, String studentId) {
        if (event == null || studentId == null) {
            return false;
        }
        List<Student> attendees = attendanceRecords.get(event.getEventId());
        if (attendees == null) {
            return false;
        }
        return attendees.removeIf(s -> s.getId().equals(studentId));
    }

    public boolean isStudentPresent(Event event, String studentId) {
        if (event == null || studentId == null) {
            return false;
        }
        List<Student> attendees = attendanceRecords.get(event.getEventId());
        if (attendees == null) {
            return false;
        }
        for (Student s : attendees) {
            if (s.getId().equals(studentId)) {
                return true;
            }
        }
        return false;
    }

    public List<Student> getAttendees(Event event) {
        if (event == null) {
            return new ArrayList<>();
        }
        return new ArrayList<>(attendanceRecords.getOrDefault(event.getEventId(), new ArrayList<>()));
    }

    public int getAttendanceCount(Event event) {
        if (event == null) {
            return 0;
        }
        return attendanceRecords.getOrDefault(event.getEventId(), new ArrayList<>()).size();
    }

    public void printAttendanceReport(Event event) {
        if (event == null) {
            System.out.println("Invalid event.");
            return;
        }
        List<Student> attendees = getAttendees(event);
        System.out.println("=== Attendance Report for Event: " + event.getTitle() + " (" + event.getEventId() + ") ===");
        if (attendees.isEmpty()) {
            System.out.println("No students recorded yet.");
        } else {
            for (Student s : attendees) {
                System.out.println("- " + s.getId() + " | " + s.getName() + " (" + s.getEmail() + ")");
            }
        }
        System.out.println("Total Present: " + attendees.size() + " | Registered Seats: "
                + event.getRegisteredCount() + "/" + event.getMaxCapacity());
    }

    /** Checks in a student who registered through RegistrationManager. */
    public boolean checkIn(Event event, String studentId) {
        Registration r = event.findRegistration(studentId);
        if (r == null || r.hasAttended()) return false;
        r.checkIn();
        return true;
    }
}
