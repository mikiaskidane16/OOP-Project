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
    public final ArrayList<String[]> transactions = new ArrayList<>(); // date, student, event, type, amount

    /** Takes a free seat, paying the ticket price (simulated). */
    public void register(Event e, User u) throws IOException {
        String id = u.getId();
        if (e.registrations.containsKey(id) && !Event.PENDING.equals(e.registrations.get(id)))
            throw new IllegalArgumentException("Already registered.");
        if (!e.registrations.containsKey(id) && e.isFull())
            throw new IllegalArgumentException("This event is full.");
        pay(e, id, "Ticket", e.price);
        e.registrations.put(id, LocalDate.now().toString());
        e.waitlist.remove(id);
        notify(id, "You registered for " + e.title);
        save();
    }
    public void joinWaitlist(Event e, User u) throws IOException {
        if (e.registrations.containsKey(u.getId()) || e.waitlist.contains(u.getId()))
            throw new IllegalArgumentException("You are already registered or waiting.");
        e.waitlist.add(u.getId());
        notify(u.getId(), "You joined the waitlist for " + e.title);
        save();
    }
    /** Pays ticket + priority fee and takes the seat of the latest non-priority student. */
    public void payPriority(Event e, User u) throws IOException {
        String id = u.getId();
        if (e.price == 0 || !e.isFull() || e.registrations.containsKey(id))
            throw new IllegalArgumentException("Priority is only for full paid events.");
        String displaced = null;
        for (String other : e.registrations.keySet())
            if (!e.priority.contains(other)) displaced = other;
        if (displaced == null) throw new IllegalArgumentException("All seats already have priority.");
        if (!Event.PENDING.equals(e.registrations.remove(displaced)))
            pay(e, displaced, "Refund", -e.price);
        e.waitlist.remove(id);
        e.waitlist.add(0, displaced);
        notify(displaced, "A priority payment moved you to the waitlist of " + e.title + ". Any ticket paid was refunded.");
        pay(e, id, "Ticket", e.price);
        pay(e, id, "Priority fee", e.priorityFee);
        e.registrations.put(id, LocalDate.now().toString());
        e.priority.add(id);
        save();
    }
    /** Leaves the event or waitlist; a paid ticket is refunded, the priority fee is not. */
    public void cancel(Event e, String id) throws IOException {
        e.waitlist.remove(id);
        e.priority.remove(id);
        String status = e.registrations.remove(id);
        if (status != null && !Event.PENDING.equals(status)) pay(e, id, "Refund", -e.price);
        promote(e);
        save();
    }
    /** Gives empty seats to the waitlist. Paid events hold the seat until payment. */
    private void promote(Event e) {
        while (!e.isFull() && !e.waitlist.isEmpty()) {
            String next = e.waitlist.remove(0);
            e.registrations.put(next, e.price == 0 ? LocalDate.now().toString() : Event.PENDING);
            notify(next, e.price == 0 ? "A seat opened: you are registered for " + e.title
                    : "A seat opened for " + e.title + ". Press Register to pay and confirm.");
        }
    }
    private void pay(Event e, String id, String type, int amount) {
        if (amount != 0)
            transactions.add(new String[]{LocalDate.now().toString(), id, e.title, type, "" + amount});
    }
    private void notify(String id, String message) {
        notices.add(id + "\u0001" + message);
    }
    /** Validates the prices before anything is saved; 'e' is null for a new event. */
    public void checkPrice(Event e, String price, String fee) {
        int p, f;
        try {
            p = Integer.parseInt(price);
            f = Integer.parseInt(fee);
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Price and priority fee must be whole numbers.");
        }
        if (p < 0 || f < 0 || (p > 0 && f == 0))
            throw new IllegalArgumentException("A paid event needs a price and a priority fee above 0.");
        if (e != null && p != e.price && !e.registrations.isEmpty())
            throw new IllegalArgumentException("Price cannot change after students register.");
    }
    public void setPrice(Event e, String price, String fee) throws IOException {
        checkPrice(e, price, fee);
        int p = Integer.parseInt(price), f = Integer.parseInt(fee);
        e.price = p;
        e.priorityFee = p == 0 ? 0 : f;
        promote(e);
        save();
    }
    public void checkEmail(String email) {
        if (!email.matches("[^@ ]+@[^@ ]+\\.[^@ ]+")) throw new IllegalArgumentException("Enter a valid email.");
    }
    public void deleteEvent(Event e) throws IOException {
        for (var r : e.registrations.entrySet())
            if (!Event.PENDING.equals(r.getValue())) pay(e, r.getKey(), "Refund", -e.price);
        events.remove(e);
        notices.add("Cancelled event: " + e.title);
        save();
    }
    public void deleteStudent(User u) throws IOException {
        users.remove(u);
        for (Event e : events) cancel(e, u.getId());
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
                    e.time, e.description,
                    "" + e.price, "" + e.priorityFee));
            for (String w : e.waitlist) lines.add("W\t" + e.id + "\t" + w);
            for (String w : e.priority) lines.add("P\t" + e.id + "\t" + w);
            for (var r : e.registrations.entrySet())
                lines.add(String.join("\t", "R", e.id, r.getKey(), r.getValue()));
        }
        for (String n : notices) lines.add("N\t" + n);
        for (String[] t : transactions) lines.add("T\t" + String.join("\t", t));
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
                if (p.length > 11) {
                    e.price = Integer.parseInt(p[10]);
                    e.priorityFee = Integer.parseInt(p[11]);
                }
                events.add(e);
            } else if (p[0].equals("W")) {
                findEvent(p[1]).waitlist.add(p[2]);
            } else if (p[0].equals("P")) {
                findEvent(p[1]).priority.add(p[2]);
            } else if (p[0].equals("T")) {
                transactions.add(new String[]{p[1], p[2], p[3], p[4], p[5]});
            } else if (p[0].equals("N")) {
                notices.add(p[1]);
            } else {
                findEvent(p[1]).registrations.put(p[2], p[3]);
            }
        }
    }
}
