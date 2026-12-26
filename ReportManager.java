package campusevent;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class ReportManager {
    public String summary(List<Event> events) {
        StringBuilder out = new StringBuilder("=== Event Summary ===\n");
        for (Event e : events) {
            long attended = e.getRegistrations().stream().filter(Registration::hasAttended).count();
            int total = e.getRegisteredCount();
            double rate = total == 0 ? 0 : 100.0 * attended / total;
            out.append(String.format("%s | %s | registered %d/%d | attended %d (%.0f%%)%n",
                    e.getEventId(), e.getTitle(), total, e.getMaxCapacity(), attended, rate));
        }
        return out.toString();
    }

    public void export(List<Event> events, String fileName) throws IOException {
        Files.writeString(Path.of(fileName), summary(events));
    }
}
