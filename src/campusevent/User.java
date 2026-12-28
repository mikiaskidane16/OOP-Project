package campusevent;

public abstract class User {
    private final String id;
    private String name;
    private String email;

    public User(String id, String name, String email) {
        if (id == null || id.isBlank()) throw new IllegalArgumentException("User ID is required.");
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Name is required.");
        this.id = id;
        this.name = name;
        this.email = email == null ? "" : email;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }

    public void setName(String name) {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Name is required.");
        this.name = name;
    }

    public void setEmail(String email) { this.email = email == null ? "" : email; }

    public static boolean isValidEmail(String email) {
        return email != null && email.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+");
    }

    @Override
    public String toString() { return id + " | " + name + " (" + email + ")"; }
}
