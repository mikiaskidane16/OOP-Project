import java.util.*;

public class AttendanceAndReportManager {
    private Map<String, Event> eventMap;
    private List<Registration> allRegistrations;
    private Map<String, Set<String>> checkedInStudentsByEvent;

    public AttendanceAndReportManager() {
        this.eventMap = new LinkedHashMap<>();
        this.allRegistrations = new ArrayList<>();
        this.checkedInStudentsByEvent = new HashMap<>();
    }

    public void addEvent(Event event) {
        eventMap.put(event.getEventId().toUpperCase(), event);
        checkedInStudentsByEvent.putIfAbsent(event.getEventId().toUpperCase(), new HashSet<>());
    }

    public Collection<Event> getAllEvents() {
        return eventMap.values();
    }

    public Event getEvent(String eventId) {
        return eventMap.get(eventId.toUpperCase());
    }

    public String registerStudent(Student student, String eventId) {
        Event event = getEvent(eventId);
        if (event == null) {
            return "ERROR: Event ID '" + eventId + "' not found.";
        }
        if (!event.hasAvailableSeats()) {
            return "ERROR: Event '" + event.getTitle() + "' is at full capacity!";
        }
        for (Registration r : allRegistrations) {
            if (r.getEvent().getEventId().equalsIgnoreCase(eventId)
                    && r.getStudent().getUserId().equalsIgnoreCase(student.getUserId())) {
                return "ERROR: Student " + student.getName() + " is already registered for this event.";
            }
        }

        String regId = "REG-" + (100 + allRegistrations.size() + 1);
        Registration newReg = new Registration(regId, student, event);
        allRegistrations.add(newReg);
        event.incrementRegistration();
        return "SUCCESS: Registered " + student.getName() + " (" + student.getUserId() + ") -> ID: " + regId;
    }

    public String checkInAttendee(String eventId, String studentId) {
        String key = eventId.toUpperCase();
        Event event = eventMap.get(key);
        if (event == null) {
            return "ERROR: Event '" + eventId + "' does not exist.";
        }

        Set<String> checkedInSet = checkedInStudentsByEvent.get(key);
        if (checkedInSet.contains(studentId.toUpperCase())) {
            return "WARNING: Student " + studentId + " is ALREADY checked in for " + event.getTitle() + ".";
        }

        for (Registration reg : allRegistrations) {
            if (reg.getEvent().getEventId().equalsIgnoreCase(eventId)
                    && reg.getStudent().getUserId().equalsIgnoreCase(studentId)) {
                reg.markCheckedIn();
                checkedInSet.add(studentId.toUpperCase());
                return "CHECK-IN CONFIRMED: " + reg.getStudent().getName() + " (" + studentId + ") at " + reg.getCheckInTime();
            }
        }
        return "ERROR: No registration found for Student ID '" + studentId + "' in event '" + eventId + "'.";
    }

    public void printEventRoster(String eventId) {
        Event event = getEvent(eventId);
        if (event == null) {
            System.out.println("Event not found.");
            return;
        }
        System.out.println("\n==================================================================================");
        System.out.println(" PARTICIPANT ROSTER: " + event.getTitle() + " (" + event.getEventId() + ")");
        System.out.println(" Date: " + event.getDate() + " | Location: " + event.getLocation());
        System.out.println("==================================================================================");
        System.out.printf("%-8s | %-22s | %-18s | %s%n", "REG ID", "STUDENT NAME", "STUDENT ID", "ATTENDANCE STATUS");
        System.out.println("----------------------------------------------------------------------------------");

        boolean found = false;
        for (Registration reg : allRegistrations) {
            if (reg.getEvent().getEventId().equalsIgnoreCase(eventId)) {
                System.out.println(reg);
                found = true;
            }
        }
        if (!found) {
            System.out.println("No participants registered yet.");
        }
        System.out.println("==================================================================================\n");
    }

    public void generateSummaryReport() {
        System.out.println("\n=========================================================================================");
        System.out.println("                     CAMPUSEVENT ENGAGEMENT & ATTENDANCE SUMMARY REPORT");
        System.out.println("=========================================================================================");
        System.out.printf("%-8s | %-26s | %-8s | %-10s | %-10s | %s%n",
                "ID", "EVENT TITLE", "CAPACITY", "REGISTERED", "CHECKED-IN", "ATTENDANCE RATE");
        System.out.println("-----------------------------------------------------------------------------------------");

        int totalCap = 0, totalReg = 0, totalChecked = 0;

        for (Event e : eventMap.values()) {
            int regCount = e.getRegisteredCount();
            int checkedCount = checkedInStudentsByEvent.getOrDefault(e.getEventId().toUpperCase(), Collections.emptySet()).size();
            double rate = (regCount == 0) ? 0.0 : (checkedCount * 100.0) / regCount;

            totalCap += e.getMaxCapacity();
            totalReg += regCount;
            totalChecked += checkedCount;

            System.out.printf("%-8s | %-26s | %-8d | %-10d | %-10d | %.1f%%%n",
                    e.getEventId(), e.getTitle(), e.getMaxCapacity(), regCount, checkedCount, rate);
        }

        double overallRate = (totalReg == 0) ? 0.0 : (totalChecked * 100.0) / totalReg;
        System.out.println("-----------------------------------------------------------------------------------------");
        System.out.printf("TOTALS   | %-26s | %-8d | %-10d | %-10d | %.1f%%%n",
                eventMap.size() + " Active Events", totalCap, totalReg, totalChecked, overallRate);
        System.out.println("=========================================================================================\n");
    }
}