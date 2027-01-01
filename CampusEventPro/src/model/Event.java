package model;

import java.util.ArrayList;
import java.util.LinkedHashMap;

public class Event {
    public final String id;
    public String title, category, date, location, organizerId;
    public int capacity;
    public String description = "", time = "09:00";
    /** Student ID -> registration date. */
    public final LinkedHashMap<String, String> registrations = new LinkedHashMap<>();

    public Event(String id, String title, String category, String date, String location,
                 int capacity, String organizerId) {
        this.id = id;
        this.title = title;
        this.category = category;
        this.date = date;
        this.location = location;
        this.capacity = capacity;
        this.organizerId = organizerId;
    }
    /** Ticket price and extra priority fee in birr. Price 0 means free. */
    public int price, priorityFee;
    public final ArrayList<String> waitlist = new ArrayList<>();
    /** Students who paid the priority fee; they cannot be displaced. */
    public final ArrayList<String> priority = new ArrayList<>();
    public static final String PENDING = "PENDING";

    public boolean isFull() { return registrations.size() >= capacity; }
    public String seats() { return registrations.size() + "/" + capacity; }
}
