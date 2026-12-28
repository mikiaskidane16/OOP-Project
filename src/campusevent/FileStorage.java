package campusevent;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** Saves events and registrations to a tab-separated file. Waitlists are not saved. */
public class FileStorage {
    private final Path file;

    public FileStorage(String fileName) { file = Path.of(fileName); }

    public void save(List<Event> events) throws IOException {
        List<String> lines = new ArrayList<>();
        for (Event e : events) {
            lines.add(row("E", e.getEventId(), e.getTitle(), e.getDate(), e.getLocation(),
                    String.valueOf(e.getMaxCapacity())));
            for (Registration r : e.getRegistrations()) {
                Student s = r.getStudent();
                lines.add(row("R", e.getEventId(), s.getId(), s.getName(), s.getEmail(),
                        String.valueOf(r.hasAttended())));
            }
        }
        Files.write(file, lines);
    }

    public void load(EventManager manager) throws IOException {
        if (!Files.exists(file)) return;
        for (String line : Files.readAllLines(file)) {
            String[] p = line.split("\t", -1);
            if (p[0].equals("E")) {
                manager.createEvent(new Event(p[1], p[2], p[3], p[4], Integer.parseInt(p[5])));
            } else {
                Event e = manager.findEventById(p[1]);
                Registration r = new Registration(new Student(p[2], p[3], p[4]), e);
                if (Boolean.parseBoolean(p[5])) r.checkIn();
                e.addRegistration(r);
            }
        }
    }

    private String row(String... fields) {
        for (int i = 0; i < fields.length; i++) fields[i] = fields[i].replace('\t', ' ');
        return String.join("\t", fields);
    }
}
