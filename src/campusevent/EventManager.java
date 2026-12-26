package campusevent;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class EventManager {
    private final ArrayList<Event> events = new ArrayList<>();

    public void createEvent(Event event) {
        if (event == null) throw new IllegalArgumentException("Event is required.");
        if (findEventById(event.getEventId()) != null)
            throw new IllegalArgumentException("An event with that ID already exists.");
        events.add(event);
    }

    public Event findEventById(String eventId) {
        for (Event event : events) {
            if (event.getEventId().equalsIgnoreCase(eventId)) return event;
        }
        return null;
    }

    public List<Event> getAllEvents() { return Collections.unmodifiableList(events); }

    public boolean deleteEvent(String eventId) {
        Event event = findEventById(eventId);
        return event != null && events.remove(event);
    }
}
