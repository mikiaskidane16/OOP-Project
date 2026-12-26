package campusevent;

import java.time.LocalDateTime;

public class Registration {
    private final Student student;
    private final Event event;
    private final LocalDateTime registeredAt;
    private boolean attended;

    public Registration(Student student, Event event) {
        if (student == null || event == null) throw new IllegalArgumentException("Student and event are required.");
        this.student = student;
        this.event = event;
        this.registeredAt = LocalDateTime.now();
        this.attended = false;
    }

    public Student getStudent() { return student; }
    public Event getEvent() { return event; }
    public LocalDateTime getRegisteredAt() { return registeredAt; }
    public boolean hasAttended() { return attended; }
    public void checkIn() { attended = true; }
}
