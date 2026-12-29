package model;

public class Organizer extends User {
    public Organizer(String id, String name, String password) { super(id, name, password); }
    @Override public String getRole() { return "Organizer"; }
    @Override public boolean canManageEvents() { return true; }
}
