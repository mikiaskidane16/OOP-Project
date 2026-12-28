package campusevent;

public class Organizer extends User {
    public Organizer(String id, String name, String email) {
        super(id, name, email);
    }

    public String getRole() { return "Organizer"; }
}
