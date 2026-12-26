package campusevent;

import java.util.Queue;
import java.util.Map;
import java.util.HashMap;
import java.util.ArrayDeque;
public class RegistrationManager {
    public Registration register(Student student, Event event) {
        if (student == null || event == null)
            throw new IllegalArgumentException("Student and event are required.");
        if (event.hasStudent(student.getId()))
            throw new IllegalArgumentException("This student is already registered for this event.");
        if (event.getAvailableSeats() <= 0)
            throw new IllegalArgumentException("This event is full.");

        Registration registration = new Registration(student, event);
        event.addRegistration(registration);
        return registration;
    }

    private final Map<String, Queue<Student>> waitlists = new HashMap<>();

    /** Returns true if registered, false if placed on the waitlist. */
    public boolean registerOrWaitlist(Student student, Event event) {
        if (event.hasStudent(student.getId()) || event.hasAvailableSeats()) {
            register(student, event);
            return true;
        }
        Queue<Student> queue = waitlists.computeIfAbsent(event.getEventId(), k -> new ArrayDeque<>());
        if (queue.stream().anyMatch(s -> s.getId().equalsIgnoreCase(student.getId())))
            throw new IllegalArgumentException("This student is already on the waitlist.");
        queue.add(student);
        return false;
    }

    /** Cancels a registration, then promotes the next student on the waitlist. */
    public boolean cancel(String studentId, Event event) {
        if (!event.removeRegistration(studentId)) return false;
        Queue<Student> queue = waitlists.get(event.getEventId());
        if (queue != null && !queue.isEmpty()) register(queue.poll(), event);
        return true;
    }
}
