package service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import model.*;

/** Holds all data, applies the rules and saves to a text file. */
public class DataStore {
    public final ArrayList<User> users = new ArrayList<>();
    public final ArrayList<Event> events = new ArrayList<>();
    public final ArrayList<String> notices = new ArrayList<>();
    private final Path file;

    public DataStore(String fileName) throws IOException {
        file = Path.of(fileName);
        if (Files.exists(file)) {
            load();
        } else {
            users.add(new Admin("admin", "System Admin", "admin123"));
            users.add(new Organizer("org", "Selam Tadesse", "org123"));
            users.add(new Student("student", "Abebe Kebede", "stu123"));
            events.add(new Event("E1", "AI & Tech Seminar", "Technology", "2027-01-15",
                    "Main Auditorium", 50, "org"));
            save();
        }
    }

    public User findUser(String id) {
        for (User u : users) if (u.getId().equalsIgnoreCase(id)) return u;
        return null;
    }
    public User login(String id, String password) {
        User u = findUser(id);
        if (u == null || !u.getPassword().equals(password))
            throw new IllegalArgumentException("Wrong ID or password.");
        return u;
    }
    public void addStudent(String id, String name, String email, String department, String year,
                           String password) throws IOException {
        require(id, name, email, department, year, password);
        checkEmail(email);
        if (findUser(id) != null) throw new IllegalArgumentException("That ID is already taken.");
        User u = new Student(id, name, password);
        u.email = email;
        u.department = department;
        u.year = year;
        users.add(u);
        save();
    }
    public Event findEvent(String id) {
        for (Event e : events) if (e.id.equalsIgnoreCase(id)) return e;
        return null;
    }
    /** Creates a new event, or updates it when 'old' is given. */
    public void saveEvent(Event old, String title, String category, String date, String location,
                          String capacity, String time, String description, User owner) throws IOException {
        require(title, date, location, capacity, time, description);
        int seats;
        try {
            LocalDate.parse(date);
            java.time.LocalTime.parse(time);
            seats = Integer.parseInt(capacity);
        } catch (RuntimeException ex) {
            throw new IllegalArgumentException("Use a date like 2027-02-01, a time like 14:00 and a whole number.");
        }
        if (seats < 1 || (old != null && seats < old.registrations.size()))
            throw new IllegalArgumentException("Capacity is too small.");
        if (old == null) {
            int n = 1;
            while (findEvent("E" + n) != null) n++;
            old = new Event("E" + n, title, category, date, location, seats, owner.getId());
            events.add(old);
            notices.add("New event: " + title + " on " + date);
        } else {
            old.title = title;
            old.category = category;
            old.date = date;
            old.location = location;
            old.capacity = seats;
            notices.add("Updated event: " + title);
        }
        old.time = time;
        old.description = description;
        save();
    }
    public void register(Event e, User u) throws IOException {
        if (e.registrations.containsKey(u.getId())) throw new IllegalArgumentException("Already registered.");
        if (e.registrations.size() >= e.capacity) throw new IllegalArgumentException("This event is full.");
        e.registrations.put(u.getId(), LocalDate.now().toString());
        notices.add(u.getId() + "\u0001" + "You registered for " + e.title);
        save();
    }
    public void checkEmail(String email) {
        if (!email.matches("[^@ ]+@[^@ ]+\\.[^@ ]+")) throw new IllegalArgumentException("Enter a valid email.");
    }
    public void deleteEvent(Event e) throws IOException {
        events.remove(e);
        notices.add("Cancelled event: " + e.title);
        save();
    }
    public void deleteStudent(User u) throws IOException {
        users.remove(u);
        for (Event e : events) e.registrations.remove(u.getId());
        notices.removeIf(n -> n.startsWith(u.getId() + "\u0001"));
        save();
    }
    public void require(String... values) {
        for (String v : values)
            if (v.isBlank() || v.contains("\t") || v.contains("\n"))
                throw new IllegalArgumentException("Please fill in every field.");
    }
    public void save() throws IOException {
        List<String> lines = new ArrayList<>();
        for (User u : users)
            lines.add(String.join("\t", "U", u.getRole(), u.getId(), u.getName(), u.getPassword(),
                    u.email, u.department, u.year));
        for (Event e : events) {
            lines.add(String.join("\t", "E", e.id, e.title, e.category, e.date, e.location,
                    String.valueOf(e.capacity), e.organizerId,
                    e.time, e.description));
            for (var r : e.registrations.entrySet())
                lines.add(String.join("\t", "R", e.id, r.getKey(), r.getValue()));
        }
        for (String n : notices) lines.add("N\t" + n);
        Files.write(file, lines);
    }
    private void load() throws IOException {
        for (String line : Files.readAllLines(file)) {
            String[] p = line.split("\t", -1);
            if (p[0].equals("U")) {
                User u;
                if (p[1].equals("Admin")) u = new Admin(p[2], p[3], p[4]);
                else if (p[1].equals("Organizer")) u = new Organizer(p[2], p[3], p[4]);
                else u = new Student(p[2], p[3], p[4]);
                u.email = p[5];
                u.department = p[6];
                u.year = p[7];
                users.add(u);
            } else if (p[0].equals("E")) {
                Event e = new Event(p[1], p[2], p[3], p[4], p[5], Integer.parseInt(p[6]), p[7]);
                e.time = p[8];
                e.description = p[9];
                events.add(e);
            } else if (p[0].equals("N")) {
                notices.add(p[1]);
            } else {
                findEvent(p[1]).registrations.put(p[2], p[3]);
            }
        }
    }
}
