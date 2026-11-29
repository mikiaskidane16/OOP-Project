import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Registration {
    private String registrationId;
    private Student student;
    private Event event;
    private boolean checkedIn;
    private String checkInTime;

    public Registration(String registrationId, Student student, Event event) {
        this.registrationId = registrationId;
        this.student = student;
        this.event = event;
        this.checkedIn = false;
        this.checkInTime = "Pending";
    }

    public String getRegistrationId() { return registrationId; }
    public Student getStudent() { return student; }
    public Event getEvent() { return event; }
    public boolean isCheckedIn() { return checkedIn; }
    public String getCheckInTime() { return checkInTime; }

    public void markCheckedIn() {
        this.checkedIn = true;
        this.checkInTime = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
    }

    @Override
    public String toString() {
        String status = checkedIn ? "CHECKED IN (" + checkInTime + ")" : "REGISTERED (Not Checked In)";
        return String.format("%-8s | %-22s | %-18s | %s",
                registrationId, student.getName(), student.getUserId(), status);
    }
}