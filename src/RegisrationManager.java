package campusevent;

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
}
