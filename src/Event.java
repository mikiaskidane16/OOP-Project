public class Event {
    private String eventId;
    private String title;
    private String date;
    private String location;
    private int maxCapacity;
    private int registeredCount;

    public Event(String eventId, String title, String date, String location, int maxCapacity) {
        this.eventId = eventId;
        this.title = title;
        this.date = date;
        this.location = location;
        this.maxCapacity = maxCapacity;
        this.registeredCount = 0;
    }

    public String getEventId() { return eventId; }
    public String getTitle() { return title; }
    public String getDate() { return date; }
    public String getLocation() { return location; }
    public int getMaxCapacity() { return maxCapacity; }
    public int getRegisteredCount() { return registeredCount; }

    public int getAvailableSeats() {
        return maxCapacity - registeredCount;
    }

    public boolean hasAvailableSeats() {
        return registeredCount < maxCapacity;
    }

    public void incrementRegistration() {
        if (hasAvailableSeats()) {
            registeredCount++;
        }
    }

    @Override
    public String toString() {
        return String.format("%-8s | %-30s | %-12s | %-18s | Seats: %d/%d",
                eventId, title, date, location, registeredCount, maxCapacity);
    }
}